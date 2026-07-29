package cn.caijiajia.user.channeluser.migration.service;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.user.channeluser.migration.config.MigrationJobConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/**
 * OSS文件迁移进度管理服务
 * <p>
 * 提供OSS文件的流式读取、断点续传和进度管理功能，主要用于大文件的数据迁移场景。
 * <p>
 * 核心功能：
 * <ul>
 *   <li>流式读取OSS文件，逐行处理，避免内存溢出</li>
 *   <li>通过Redis记录处理进度，支持断点续传</li>
 *   <li>标记文件完成状态，避免重复处理</li>
 *   <li>支持动态开关控制处理流程</li>
 *   <li>支持限制单次执行的最大处理行数</li>
 * </ul>
 *
 * @author : claude
 * @date : 2025/10/29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OssStreamReaderResumeService {
    /**
     * Redis key前缀
     */
    private static final String PROGRESS_KEY_PREFIX = "oss_stream_reader_resume:progress:";
    private static final String COMPLETED_KEY_PREFIX = "oss_stream_reader_resume:completed:";
    /**
     * Redis过期时间
     */
    private static final long PROGRESS_EXPIRE_SECONDS = 7 * 24 * 3600; // 7天
    private static final long COMPLETED_EXPIRE_SECONDS = 30 * 24 * 3600; // 30天

    @Autowired
    private OssService ossService;

    @Resource(name = "userRedisClient")
    private RedisClient redisClient;

    /**
     * 检查文件是否已完成
     *
     * @param fileName 文件名
     * @return true=已完成, false=未完成
     */
    public boolean isFileCompleted(String fileName) {
        String key = COMPLETED_KEY_PREFIX + fileName;
        return redisClient.get(key) != null;
    }

    /**
     * 标记文件完成
     *
     * @param fileName 文件名
     */
    public void markFileCompleted(String fileName) {
        String completedKey = COMPLETED_KEY_PREFIX + fileName;
        String progressKey = PROGRESS_KEY_PREFIX + fileName;

        // 设置完成标记
        redisClient.set(completedKey,
                String.valueOf(System.currentTimeMillis()));
        // 设置过期时间
        redisClient.getRedisOps().expire(completedKey,
                COMPLETED_EXPIRE_SECONDS,
                TimeUnit.SECONDS);
        // 删除进度记录
        redisClient.delete(progressKey);

        log.info("[迁移] 文件已标记为完成: fileName={}", fileName);
    }

    /**
     * 获取文件处理进度
     *
     * @param fileName 文件名
     * @return 已处理的行号, null表示未开始
     */
    public Long getFileProgress(String fileName) {
        String key = PROGRESS_KEY_PREFIX + fileName;
        String value = redisClient.get(key);
        return value != null ? Long.parseLong(value) : null;
    }

    /**
     * 更新文件处理进度
     *
     * @param fileName   文件名
     * @param lineNumber 行号
     */
    public void updateFileProgress(String fileName, long lineNumber) {
        String key = PROGRESS_KEY_PREFIX + fileName;
        redisClient.set(key,String.valueOf(lineNumber));
        redisClient.getRedisOps().expire(key,
                PROGRESS_EXPIRE_SECONDS,
                TimeUnit.SECONDS);
    }


    /**
     * 流式处理OSS文件的每一行
     * <p>
     * 核心处理流程：
     * <ol>
     *   <li>检查文件是否已完成，已完成则跳过</li>
     *   <li>从Redis获取上次处理进度，支持断点续传</li>
     *   <li>逐行读取文件，跳过已处理的行和空行</li>
     *   <li>定期更新处理进度到Redis</li>
     *   <li>达到最大处理行数或开关关闭时停止处理</li>
     *   <li>文件完整处理完成后标记为已完成</li>
     * </ol>
     *
     * @param config          迁移任务配置，包含bucket、maxLines等参数
     * @param fileName        OSS文件的key
     * @param lineProcessor   处理每一行的处理器(函数式接口)
     * @param switchProcessor 开关检查处理器(函数式接口)
     * @throws IOException 读取文件时发生IO异常
     * @return 处理的行数
     */
    public long processFileByLine(MigrationJobConfig config, String fileName, LineProcessor lineProcessor, SwitchProcessor switchProcessor) throws IOException {

        // 1. 检查文件是否已完成
        if (isFileCompleted(fileName)) {
            log.info("[迁移Job] 文件已处理完成,跳过: fileKey={}", fileName);
            return 0;
        }

        // 2. 获取文件进度
        Long processedLines = getFileProgress(fileName);
        if (processedLines != null) {
            log.info("[迁移Job] 从断点继续处理: fileKey={}, processedLines={}", fileName, processedLines);
        }

        log.info("[OSS流式读取] 开始处理文件: bucketName={}, fileKey={}, maxLines={}, processedLines={}",
                config.getBucketName(), fileName, config.getMaxLinesPerExecution(), processedLines);
        long lineNumber = 0;
        long processedCount = 0;
        boolean normalProcessingCompleted = true;
        try {
            AliyunVaultContext.setAccount(config.getAccount());
            try (InputStream fileStream = ossService.downloadFile(config.getBucketName(), fileName);
                 InputStreamReader inputStreamReader = new InputStreamReader(fileStream, StandardCharsets.UTF_8);
                 BufferedReader bufferedReader = new BufferedReader(inputStreamReader)) {

                String line;
                while ((line = bufferedReader.readLine()) != null) {
                    lineNumber++;
                    boolean switchOn = switchProcessor.isSwitchOn();
                    if (!switchOn) {
                        log.info("[OSS流式读取] 开关关闭了，直接退出: lineNumber={}", lineNumber);
                        normalProcessingCompleted = false;
                        break;
                    }

                    // 跳过已处理的行 (断点续传)
                    if (processedLines != null && lineNumber <= processedLines) {
                        log.debug("[OSS流式读取] 跳过已处理的行: lineNumber={}", lineNumber);
                        continue;
                    }

                    // 调用处理器处理每一行
                    lineProcessor.processLine(line);
                    processedCount++;

                    // 更新进度
                    updateFileProgress(fileName, lineNumber);

                    // 检查是否达到每次最大处理行数
                    if (config.getMaxLinesPerExecution() != null && processedCount >= config.getMaxLinesPerExecution()) {
                        log.info("[OSS流式读取] 达到最大处理行数,停止处理: fileKey={}, processedCount={}, maxLines={}",
                                fileName, processedCount, config.getMaxLinesPerExecution());
                        normalProcessingCompleted = false;
                        break;
                    }
                }

                // 检查是否读到文件末尾
                if (normalProcessingCompleted) {
                    // 调用文件完成回调
                    log.info("[OSS流式读取] 文件已读取完成,调用完成回调: fileKey={}", fileName);
                    markFileCompleted(fileName);
                }
            }

        } finally {
            AliyunVaultContext.removeAccount();
        }
        log.info("[OSS流式读取] 文件处理完成: fileKey={}, totalLines={}, processedLines={}",
                fileName, lineNumber, processedCount);
        return processedCount;
    }

    /**
     * 行处理器接口
     */
    @FunctionalInterface
    public interface LineProcessor {
        /**
         * 处理单行数据
         * @param line       行内容
         */
        void processLine(String line);
    }

    /**
     * 处理开关是否打开接口
     */
    @FunctionalInterface
    public interface SwitchProcessor {
        /**
         * 检查处理开关是否打开
         *
         * @return true=开关打开，继续处理; false=开关关闭，停止处理
         */
        boolean isSwitchOn();
    }


}
