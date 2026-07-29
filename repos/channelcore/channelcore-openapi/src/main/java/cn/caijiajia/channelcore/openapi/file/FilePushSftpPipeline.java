package cn.caijiajia.channelcore.openapi.file;

import cn.caijiajia.channelcore.module.remoting.annotation.PipelineProcessor;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcess;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.TerminalProcessService;
import cn.caijiajia.channelcore.service.difference.file.IFilePushService;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 对账文件异步pipeline
 *
 * @author wangtaotao
 */
@Slf4j
@PipelineProcessor(name = "filePushSftpPipeline", maxTimes = 5, isAlarm = true)
public class FilePushSftpPipeline implements PipelineProcess {
    @Autowired
    private TerminalProcessService terminalProcessService;
    @Autowired
    private IFilePushService filePushService;

    @Override
    public PipelineProcessResponse pipelineProcess(PipelineProcessRequest request) {
        JSONObject facts = JSONObject.parseObject(request.getFacts());
        String batchNo = facts.getString("batchNo"),
                fileName = facts.getString("fileName"),
                fileType = facts.getString("fileType"),
                channel = facts.getString("channel");
        log.info("FilePushSftpPipeline process doing...batchNo={},fileName={},fileType={},channel={}",
                batchNo, fileName, fileType, channel);
        filePushService.filePushSftp(batchNo, channel, fileType);

        return PipelineProcessResponse.builder()
                .nextProcess(terminalProcessService)
                .processExecStatus(PipelineExecStatus.DONE)
                .resultParam(request.getContextParam())
                .build();
    }


}
