package cn.caijiajia.channelcore.service.common.file;

import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;

import java.util.Map;
import java.util.function.Consumer;

/**
 * <pre>
 * oss文件相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/9/15
 */
public interface IOssFileService {

    /**
     * 从OSS下载文件并处理
     *
     * @param bucketName
     * @param filePath
     * @param ossAccount
     * @param fieldList
     * @param ossFileDelimiter
     * @param consumer
     * @param schedulerExt
     */
    void readFile(String bucketName, String filePath, String ossAccount, String fieldList, String ossFileDelimiter, Consumer<Map<String, String>> consumer, SchedulerExt schedulerExt);
}
