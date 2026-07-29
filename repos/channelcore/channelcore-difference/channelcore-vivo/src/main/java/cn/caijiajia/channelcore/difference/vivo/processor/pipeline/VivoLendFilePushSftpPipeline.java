package cn.caijiajia.channelcore.difference.vivo.processor.pipeline;

import cn.caijiajia.channelcore.difference.vivo.service.VivoLendFileUploadService;
import cn.caijiajia.channelcore.module.remoting.annotation.PipelineProcessor;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcess;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.TerminalProcessService;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@PipelineProcessor(name = "VivoLendFilePushSftpPipeline" , maxTimes = 5 , isAlarm=true )
@Slf4j
public class VivoLendFilePushSftpPipeline implements PipelineProcess {
    @Autowired
    private TerminalProcessService terminalProcessService;
    @Autowired
    private VivoLendFileUploadService vivoLendFileUploadService;

    @Override
    public PipelineProcessResponse pipelineProcess(PipelineProcessRequest request) {
        JSONObject facts = JSONObject.parseObject(request.getFacts());
        String batchNo = facts.getString("batchNo"),
                fileName = facts.getString("fileName"),
                fileType=facts.getString("fileType"),
                channel=facts.getString("channel");
        log.info("VivoLendFilePushSftpPipeline process doing...batchNo={},fileName={},fileType={},channel={}",
                batchNo,fileName,fileType,channel);
        vivoLendFileUploadService.lendFilePushSftp(batchNo,fileName,fileType,channel);

        return PipelineProcessResponse.builder()
                .nextProcess(terminalProcessService)
                .processExecStatus(PipelineExecStatus.DONE)
                .resultParam(request.getContextParam())
                .build();
    }



}
