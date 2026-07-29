package cn.caijiajia.fundcore.job.credit.access;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 离线撞库job - 离线撞库表名单用户，调用资方撞库接口
 *
 * @author huanghonggui
 * @date 2025/09/15
 */
@JobInfo
@Slf4j
public class FundStandOfflineCreditAccessJob extends JobExecutor {

    @Autowired
    private OssService ossService;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private FundCoreService fundCoreService;

    @Autowired
    private Configs configs;

    private static final String OFFLINE_PREFIX = "offline_";

    /**
     * 离线撞库 job执行
     *
     * @param externalData job执行参数,内容：bank,ossPath
     * @return result
     */
    @Override
    public JobResult execute(String externalData) {
        try {
            String[] contentArr = externalData.split(",");
            //资方code
            String bank = contentArr[0];
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            //离线撞库名单的oss path
            String ossPath = contentArr[1];
            if (ossService.doesObjectExist(bucketName, ossPath)) {
                log.info("开始读取文件，执行撞库调用");
                readOssAndExecuteTask(bank, ossPath);
            }
        } catch (Exception e) {
            log.info("离线撞库异常", e);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 执行离线撞库任务
     *
     * @param bank    资方
     * @param ossPath 离线用户列表文件路径
     */
    private void readOssAndExecuteTask(String bank, String ossPath) {

        //处理任务线程池，固定线程数量处理
        ExecutorService executor = Executors.newFixedThreadPool(configs.getDealFileThreadNum());
        // 控制最大待处理任务数
        Semaphore semaphore = new Semaphore(30);
        AtomicInteger executeCount = new AtomicInteger(0);
        List<CompletableFuture<Void>> futures = new ArrayList<>();

        //读文件处理
        try (InputStream inputStream = ossService.downloadFile(bucketName, ossPath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                semaphore.acquire();
                log.info("获取到锁， 开始处理撞库，用户：{}", line);
                //文件内容：uid
                final String uid = line;
                //并发执行撞库调用
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    try {
                        DbKeyThreadlocalStore.setBankThreadLocal(bank);
                        String accessSerialNo = OFFLINE_PREFIX + UUID.randomUUID();
                        fundCoreService.queryCreditAccess(uid, bank, "", "", "", accessSerialNo);
                        executeCount.incrementAndGet();
                    } catch (Exception e) {
                        log.error("uid:{}执行撞库执行异常！", uid, e);
                    } finally {
                        DbKeyThreadlocalStore.clearBankThreadLocal();
                        semaphore.release();
                    }
                }, executor);
                futures.add(future);
            }
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            log.info("资方[{}]离线撞库任务执行完毕, 共撞库调用{}个用户", bank, executeCount);
        } catch (Exception e) {
            log.warn("撞库异常！", e);
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(1, TimeUnit.HOURS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }


}
