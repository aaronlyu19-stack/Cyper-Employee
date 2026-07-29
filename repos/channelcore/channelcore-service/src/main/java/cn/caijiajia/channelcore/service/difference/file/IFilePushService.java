package cn.caijiajia.channelcore.service.difference.file;

import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcess;

/**
 * <pre>
 * 对账文件推送相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/7/21
 */
public interface IFilePushService {

    /**
     * 读取待处理对账文件
     *
     * @param batchNo         批次
     * @param channel         渠道
     * @param sync            是否同步
     * @param pipelineProcess 异步执行pipeline
     * @param fileType        文件类型
     */
    void readTradeBatchFile(String batchNo, String channel, String sync, PipelineProcess pipelineProcess, String fileType);

    /**
     * 推送对账文档到sftp
     *
     * @param batchNo  批次
     * @param channel  渠道
     * @param fileType 文件类型
     */
    void filePushSftp(String batchNo, String channel, String fileType);
}
