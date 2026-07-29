package cn.caijiajia.fundcore.job.credit.lightassets;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.configuration.ThreadPoolTaskExecutorConfig;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.InputItemReqResolverService;
import cn.caijiajia.fundcore.service.fundcore.limit.FundLimitRateService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.base.Splitter;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * 轻资产信用额度信息对比job
 *
 * @author huchen
 * @date 2025/03/21
 */
@JobInfo(jobName = "lightAssetCreditLimitInfoCompareWithFundJob")
@Slf4j
public class LightAssetCreditLimitInfoCompareWithFundJob extends FundcoreJobExecutor {

    @Autowired
    private S3Service s3Service;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private InputItemReqResolverService inputItemReqResolverService;
    @Autowired
    private FundLimitRateService fundLimitRateService;
    @Resource(name = ThreadPoolTaskExecutorConfig.SYNC_LIMIT_TASK_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    private static final Integer MAX_COUNT = 1000;
    private static final String PATH = "/synCreditLimit/temp/";
    private static final LinkedBlockingQueue<RetryTask> retryQueue = new LinkedBlockingQueue<>(2000);
    private ScheduledExecutorService scheduledExecutor;

    /**
     * init重试消费者
     *
     */
    @PostConstruct
    public void initRetryConsumer() {
        scheduledExecutor = Executors.newSingleThreadScheduledExecutor();
        scheduledExecutor.scheduleWithFixedDelay(this::processRetryQueue, 10, 30, TimeUnit.SECONDS);
    }

    /**
     * 全部关闭
     *
     */
    @PreDestroy
    public void shutdownAll() {
        // 1. 关闭业务线程池
        shutdownTaskExecutor();
        // 2. 关闭定时任务线程池
        shutdownScheduledExecutor();
        // 3. 清空重试队列
        retryQueue.clear();
        log.info("所有线程池已安全关闭");
    }

    @Override
    public void executeInternal(String externalData) {
        List<String> strings = Splitter.on(",").splitToList(externalData);
        String ossPath = "";
        if (CollectionUtils.isEmpty(strings) || strings.size() == 1) {
            ossPath = PATH + new SimpleDateFormat("yyyyMMdd").format(new DateTime().plusDays(-1).toDate());
        } else {
            ossPath = strings.get(0);
        }
        String name = strings.size() == 2 ? strings.get(1) : "";
        readOssFile(ossPath, name);
    }

    /**
     * 从资方同步可用额度
     *
     * @param countDownLatch
     * @param creditInfos
     */
    private void syncAvailableLimitFromFund(CountDownLatch countDownLatch, List<CreditInfo> creditInfos) {
        log.info("syncAvailableLimitFromFund currentThread:" +Thread.currentThread().getName()+ DbKeyThreadlocalStore.getBankThreadLocal());
        creditInfos.forEach(creditInfo -> {
            if (!fundLimitRateService.ifLimit(DbKeyThreadlocalStore.getBankThreadLocal(), BizSupportEnum.CREDITINFO_SYNC)) {
                CompletableFuture.runAsync(() -> {
                            try {
                                log.info("runAsync currentThread:" +Thread.currentThread().getName()+ DbKeyThreadlocalStore.getBankThreadLocal());
                                DbKeyThreadlocalStore.setBankThreadLocal(creditInfo.getChannel());
                                inputItemReqResolverService.queryFundCreditAcctInfo(creditInfo);
                            } finally {
                                countDownLatch.countDown();

                            }
                        }, threadPoolTaskExecutor)
                        .exceptionally(ex -> {
                            log.warn("批次处理失败", ex);
                            countDownLatch.countDown();
                            retryQueue.add(new RetryTask(creditInfo, 0));
                            return null;
                        });
            } else {
                countDownLatch.countDown();
                retryQueue.add(new RetryTask(creditInfo, 0));
            }
        });
    }

    /**
     * 读取oss文件
     *
     * @param ossPath oss路径
     * @return {@link List }<{@link String }>
     */
    private void readOssFile(String ossPath, String originBucketName) {
        String name = StringUtils.isNotBlank(originBucketName) ? originBucketName : bucketName;
        boolean isExist = s3Service.doesObjectExist(name, ossPath);
        log.info("读取文件是否存在，文件{}, {}", ossPath, isExist);
        if (isExist) {
            try (InputStream inputStream = s3Service.downloadFile(name, ossPath);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                String line;
                List<String> uidList = new ArrayList<>(MAX_COUNT);
                while ((line = reader.readLine()) != null) {
                    uidList.add(line);
                    if (uidList.size() >= MAX_COUNT) {
                        processBatch(uidList);
                        uidList.clear();
                    }
                }
                if (!uidList.isEmpty()) {
                    processBatch(uidList);
                }
            } catch (IOException e) {
                log.warn("lightAssetCreditLimitInfoCompareWithFundJob.通过桶下载解析文件异常");
            }
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class RetryTask {
        CreditInfo creditInfo;
        int retryCount;
    }

    private void processRetryQueue() {
        while (!retryQueue.isEmpty()) {
            RetryTask task = retryQueue.poll();
            // 最大重试次数
            if (task.retryCount >= 3) {
                log.warn("超过最大重试次数 uid:{}", task.creditInfo.getUid());
                continue;
            }
            try {
                if (!fundLimitRateService.ifLimit(task.creditInfo.getChannel(), BizSupportEnum.CREDITINFO_SYNC)) {
                    DbKeyThreadlocalStore.setBankThreadLocal(task.creditInfo.getChannel());
                    inputItemReqResolverService.queryFundCreditAcctInfo(task.creditInfo);
                } else {
                    task.retryCount++;
                    retryQueue.add(task);
                }
            } catch (Exception e) {
                task.retryCount++;
                retryQueue.add(task);
            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
            }
        }
    }

    private void processBatch(List<String> uidList) {
        List<CreditInfo> creditInfos = creditInfoService.querySuccessCreditInfoListByUid(uidList);
        // 每个批次一个Latch
        CountDownLatch batchLatch = new CountDownLatch(creditInfos.size());
        syncAvailableLimitFromFund(batchLatch, creditInfos);
        try {
            // 等待本批次所有任务完成（包括重试）
            boolean await = batchLatch.await(60, TimeUnit.SECONDS);// 设置超时防止死锁
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 关闭任务执行器
     *
     */
    public void shutdownTaskExecutor() {
        threadPoolTaskExecutor.shutdown();
        try {
            // 等待现有任务完成
            if (!threadPoolTaskExecutor.getThreadPoolExecutor().awaitTermination(60, TimeUnit.SECONDS)) {
                log.warn("强制关闭业务线程池");
                threadPoolTaskExecutor.setWaitForTasksToCompleteOnShutdown(false);
                threadPoolTaskExecutor.setAwaitTerminationSeconds(0);
                threadPoolTaskExecutor.shutdown();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 关闭计划执行器
     *
     */
    public void shutdownScheduledExecutor() {
        if (scheduledExecutor != null) {
            scheduledExecutor.shutdown();
            try {
                if (!scheduledExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                    // 强制关闭未完成任务
                    List<Runnable> droppedTasks = scheduledExecutor.shutdownNow();
                    log.warn("强制关闭调度线程池，丢弃任务数：{}", droppedTasks.size());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
