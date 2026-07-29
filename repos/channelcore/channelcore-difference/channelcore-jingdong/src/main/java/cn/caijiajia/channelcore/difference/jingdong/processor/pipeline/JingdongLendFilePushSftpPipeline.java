package cn.caijiajia.channelcore.difference.jingdong.processor.pipeline;

import cn.caijiajia.channelcore.difference.jingdong.service.JingdongLendFileUploadService;
import cn.caijiajia.channelcore.module.remoting.annotation.PipelineProcessor;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcess;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.TerminalProcessService;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@PipelineProcessor(name = "JingdongLendFilePushSftpPipeline" , maxTimes = 5 , isAlarm=true )
@Slf4j
public class JingdongLendFilePushSftpPipeline implements PipelineProcess {
    @Autowired
    private TerminalProcessService terminalProcessService;
    @Autowired
    private JingdongLendFileUploadService jingdongLendFileUploadService;

    @Override
    public PipelineProcessResponse pipelineProcess(PipelineProcessRequest request) {
        JSONObject facts = JSONObject.parseObject(request.getFacts());
        String batchNo = facts.getString("batchNo"),
                fileName = facts.getString("fileName"),
                fileType=facts.getString("fileType"),
                channel=facts.getString("channel");
        log.info("JingdongLendFilePushSftpPipeline process doing...batchNo={},fileName={},fileType={},channel={}",
                batchNo,fileName,fileType,channel);
        jingdongLendFileUploadService.lendFilePushSftp(batchNo,fileName,fileType,channel);

        return PipelineProcessResponse.builder()
                .nextProcess(terminalProcessService)
                .processExecStatus(PipelineExecStatus.DONE)
                .resultParam(request.getContextParam())
                .build();
    }



}
