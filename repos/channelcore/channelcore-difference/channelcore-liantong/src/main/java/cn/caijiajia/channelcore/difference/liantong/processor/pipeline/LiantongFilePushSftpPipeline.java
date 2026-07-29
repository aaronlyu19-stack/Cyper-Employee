package cn.caijiajia.channelcore.difference.liantong.processor.pipeline;

import cn.caijiajia.channelcore.difference.liantong.service.LiantongFilePushDataService;
import cn.caijiajia.channelcore.module.remoting.annotation.PipelineProcessor;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcess;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.TerminalProcessService;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

@PipelineProcessor(name = "LiantongFilePushSftpPipeline" , maxTimes = 5 , isAlarm=true )
public class LiantongFilePushSftpPipeline implements PipelineProcess {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private TerminalProcessService terminalProcessService;
    @Autowired
    private LiantongFilePushDataService liantongFilePushDataService;

	@Override
	public PipelineProcessResponse pipelineProcess(PipelineProcessRequest request) {
		logger.info("LiantongFilePushSftpPipeline doing...request={}",JSONObject.toJSON(request));
		JSONObject facts = JSONObject.parseObject(request.getFacts());
		String  batchNo = facts.getString("batchNo"),
				fileName = facts.getString("fileName"),
				fileType=facts.getString("fileType"),
				channel=facts.getString("channel");
		liantongFilePushDataService.filePushSftp(batchNo,fileName,fileType,channel);
		PipelineProcess nextProcess=terminalProcessService;
		return PipelineProcessResponse.builder()
                .nextProcess(nextProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .resultParam(request.getContextParam())
                .build();
	} ;

}
