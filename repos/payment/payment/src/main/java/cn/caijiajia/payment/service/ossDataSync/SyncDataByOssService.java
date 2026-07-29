package cn.caijiajia.payment.service.ossDataSync;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.payment.client.proxy.OssSyncServiceClient;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.PaymentContractSyncConfig;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.enums.SyncDataProcessorEnum;
import cn.caijiajia.payment.service.common.cache.IRedisCacheService;
import cn.caijiajia.payment.service.ossDataSync.process.SyncDataProcessor;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.concurrent.Semaphore;
import java.util.stream.Collectors;

/**
 * 通过 OSS 初始化数据服务
 *
 * @author Optimized by Gemini
 */
@Service
@Slf4j
public class SyncDataByOssService {

    // --- 依赖注入 ---
    @Autowired
    private OssSyncServiceClient ossServiceClient;
    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private IRedisCacheService redisCacheService;
    @Autowired
    private PaymentConfigs paymentConfigs;
    @Value("${spring.application.name}")
    private String appName;
    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    // --- 常量定义，提升可读性和可维护性 ---
    private static final String ALIYUN_ACCOUNT = "bigdata";
    private static final String CURSOR_END_MARK = "END";
    private static final String REDIS_KEY_TYPE_LOCK = "lock";
    private static final String REDIS_KEY_TYPE_CURSOR = "cursor";
    private static final String REDIS_KEY_SPLITTER = ":";

    /**
     * 主入口：从 OSS 同步数据。
     * 该方法会分页拉取 OSS 文件列表并处理。
     *
     * @param taskType 任务类型，用于获取对应的数据处理器
     */
    public void syncData(SyncDataProcessorEnum taskType) {
        log.info("Starting OSS data sync task, type: {}", taskType);
        PaymentContractSyncConfig config = paymentConfigs.getPaymentContractSyncConfig();
        String folderName = getFolderName(config.getFolderName());
        try {
            AliyunVaultContext.setAccount(ALIYUN_ACCOUNT);
            while (true) {
                if(!paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.PAYMENT_CONTRACT_SYNC_SWITCH)){
                    return;
                }
                List<OSSObjectSummary> ossObjectSummaries = listNextObjectBatch(config.getBucketName(), folderName, config.getPageSize());

                if (CollectionUtils.isEmpty(ossObjectSummaries)) {
                    log.info("syncData，文件处理完成 '{}'.", config.getFolderName());
                    break;
                }

                List<String> keysToProcess = ossObjectSummaries.stream()
                        .map(OSSObjectSummary::getKey)
                        .collect(Collectors.toList());
                log.info("syncData，获取到 {}个待处理文件， 具体files为: {}", keysToProcess.size(), keysToProcess);

                // 处理文件
                processKeys(taskType, keysToProcess, config);
            }
        } catch (Exception ex) {
            log.warn("An unexpected error occurred during OSS data sync for task type '{}'.", taskType, ex);
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }

    /**
     * 用于补偿或手动触发的同步任务。
     *
     * @param taskType 任务类型
     * @param keys     需要处理的文件 key 列表
     */
    public void syncDataForCompensation(SyncDataProcessorEnum taskType, List<String> keys) {
        if (CollectionUtils.isEmpty(keys)) {
            return;
        }
        log.info("syncDataForCompensation，进行补偿，补偿任务数：{} , 任务类型: {}.", keys.size(), taskType);
        PaymentContractSyncConfig config = paymentConfigs.getPaymentContractSyncConfig();
        try {
            AliyunVaultContext.setAccount(ALIYUN_ACCOUNT);
            processKeys(taskType, keys, config);
        } catch (Exception ex) {
            log.warn("An unexpected error occurred during compensation sync for task type '{}'.", taskType, ex);
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }

    /**
     * 核心处理逻辑：遍历并处理给定的文件 key 列表。
     *
     * @param taskType 任务类型
     * @param keys     文件 key 列表
     * @param config   配置
     */
    private void processKeys(SyncDataProcessorEnum taskType, List<String> keys, PaymentContractSyncConfig config) {
        Semaphore semaphore = new Semaphore(config.getThreadSize());

        for (String key : keys) {
            if(!paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.PAYMENT_CONTRACT_SYNC_SWITCH)){
                return;
            }
            try (InputStream fileStream = ossServiceClient.downloadFile(config.getBucketName(), key)) {
                readLinesAndProcess(fileStream, semaphore, taskType, config);
            } catch (Exception e) {
                log.warn("Failed to process file '{}'", key, e);
                continue; // 继续处理下一个文件
            }
            log.info("Finished processing file: {}", key);
        }
    }

    /**
     * 使用分布式锁分页获取 OSS 对象列表。
     *
     * @param bucketName 存储桶名称
     * @param folderName 文件夹名称
     * @param pageSize   每页大小
     * @return 文件对象摘要列表
     */
    public List<OSSObjectSummary> listNextObjectBatch(String bucketName, String folderName, Integer pageSize) {
        String lockKey = buildRedisKey(REDIS_KEY_TYPE_LOCK, bucketName, folderName);
        String cursorKey = buildRedisKey(REDIS_KEY_TYPE_CURSOR, bucketName, folderName);

        distributedLock.lock(lockKey);
        try {
            String cursor = redisCacheService.get(cursorKey).orElse(null);
            log.info("Current cursor for '{}' is: {}", cursorKey, cursor);

            if (CURSOR_END_MARK.equals(cursor)) {
                return Collections.emptyList();
            }

            ObjectListing objectListing = ossServiceClient.listObjects(bucketName, folderName, cursor, null, pageSize);
            List<OSSObjectSummary> summaries = objectListing.getObjectSummaries();

            if (CollectionUtils.isEmpty(summaries)) {
                // 如果是第一次查询就没有文件，不要设置 END 标记，以便后续轮询
                if (StringUtils.isNotBlank(cursor)) {
                    redisCacheService.set(cursorKey, CURSOR_END_MARK);
                }
                return Collections.emptyList();
            }

            String nextCursor = summaries.get(summaries.size() - 1).getKey();
            redisCacheService.set(cursorKey, nextCursor);
            log.info("Next cursor for '{}' is set to: {}", cursorKey, nextCursor);
            return summaries;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 按行读取文件流并进行处理。
     *
     * @param fileStream 文件输入流
     * @param semaphore  信号量用于并发控制
     * @param taskType   任务类型
     * @param config     配置
     */
    public void readLinesAndProcess(InputStream fileStream, Semaphore semaphore, SyncDataProcessorEnum taskType, PaymentContractSyncConfig config) {
        SyncDataProcessor<?> syncDataProcessor = SyncDataProcessor.INSTANCE_MAP.get(taskType);
        if (syncDataProcessor == null) {
            log.warn("No SyncDataProcessor found for task type: {}", taskType);
            return;
        }
        if (fileStream == null) {
            log.warn("InputStream is null, cannot process lines.");
            return;
        }

        List<Object> batchItems = new ArrayList<>(config.getBatchSize());
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(fileStream))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (StringUtils.isNotBlank(line)) {
                    Object convert = syncDataProcessor.convert(line);
                    if(convert == null){
                        continue;
                    }
                    batchItems.add(convert);
                    if (batchItems.size() >= config.getBatchSize()) {
                        submitBatch(new ArrayList<>(batchItems), syncDataProcessor, semaphore);
                        batchItems.clear();
                    }
                }
            }
            if (!batchItems.isEmpty()) {
                submitBatch(new ArrayList<>(batchItems), syncDataProcessor, semaphore);
                batchItems.clear();
            }
        } catch (Exception ex) {
            log.warn("Error reading lines from file stream for task type '{}'.", taskType, ex);
        }
    }

    /**
     * 提交批处理任务到线程池。
     *
     * @param dataList          数据列表
     * @param syncDataProcessor 数据处理器
     * @param semaphore         信号量
     */
    private void submitBatch(List<Object> dataList, SyncDataProcessor syncDataProcessor, Semaphore semaphore) {
        if (CollectionUtils.isEmpty(dataList)) {
            return;
        }

        try {
            semaphore.acquire();
            taskExecutor.execute(() -> {
                try {
                    syncDataProcessor.batchSave(dataList);
                } catch (Exception e) {
                    log.warn("Batch save failed for {} items. First item: {}", dataList.size(), dataList.get(0), e);
                } finally {
                    semaphore.release();
                }
            });
        } catch (TaskRejectedException e){
            log.warn("Task was rejected, releasing semaphore permit.", e);
            semaphore.release();
        } catch (Exception e) {
            log.warn("Failed to submit batch task to executor.", e);
        }
    }

    /**
     * 通用的 Redis key 构建器。
     */
    private String buildRedisKey(String type, String bucketName, String folderName) {
        return String.join(REDIS_KEY_SPLITTER, appName, type, bucketName, folderName);
    }

    /**
     * 获取文件夹名称
     * @param folderName 原始文件夹名
     * @return folderName
     */
    private String getFolderName(String folderName) {
        Date yesterDate = DateUtils.addDays(new Date(), -1);
        String todayYmd = DateUtil.dateToString(yesterDate, DateUtil.DATA_FORMAT_YMD);
        return folderName + "/ds=" + todayYmd;
    }
}