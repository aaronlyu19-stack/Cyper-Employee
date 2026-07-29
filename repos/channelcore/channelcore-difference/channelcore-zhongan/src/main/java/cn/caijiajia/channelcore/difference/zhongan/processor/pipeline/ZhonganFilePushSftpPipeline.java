package cn.caijiajia.channelcore.difference.zhongan.processor.pipeline;

import cn.caijiajia.channelcore.difference.zhongan.service.ZhonganFilePushDataService;
import cn.caijiajia.channelcore.module.remoting.annotation.PipelineProcessor;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcess;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.TerminalProcessService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;

@PipelineProcessor(name = "ZhonganFilePushSftpPipeline" , maxTimes = 5 , isAlarm=true )
public class ZhonganFilePushSftpPipeline implements PipelineProcess {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private TerminalProcessService terminalProcessService;
    @Autowired
    private ZhonganFilePushDataService zhonganFilePushDataService;

	@Override
	public PipelineProcessResponse pipelineProcess(PipelineProcessRequest request) {
		logger.info("ZhonganFilePushSftpPipeline doing...request={}",JSONObject.toJSON(request));
		JSONObject facts = JSONObject.parseObject(request.getFacts());
		String  batchNo = facts.getString("batchNo"),
				fileName = facts.getString("fileName"),
				fileType=facts.getString("fileType"),
				channel=facts.getString("channel");
		// 创建上下文
		HttpReqContextLocal hrcl = HttpReqContextLocal.get();
		if (hrcl == null) HttpReqContextLocal.creation() ;
		HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME, channel);
		zhonganFilePushDataService.filePushSftp(batchNo,fileName,fileType,channel);
		PipelineProcess nextProcess=terminalProcessService;
		return PipelineProcessResponse.builder()
                .nextProcess(nextProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .resultParam(request.getContextParam())
                .build();
	} ;

}
