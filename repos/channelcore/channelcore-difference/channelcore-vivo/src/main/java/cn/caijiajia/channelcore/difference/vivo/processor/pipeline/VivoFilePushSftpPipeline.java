package cn.caijiajia.channelcore.difference.vivo.processor.pipeline;

import cn.caijiajia.channelcore.difference.vivo.service.VivoFilePushDataReadService;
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

@PipelineProcessor(name = "VivoFilePushSftpPipeline" , maxTimes = 5 , isAlarm=true )
public class VivoFilePushSftpPipeline implements PipelineProcess {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private TerminalProcessService terminalProcessService;
    @Autowired
    private VivoFilePushDataReadService vivoFilePushDataReadService;
    @Autowired
	private VivoLendFilePushSftpPipeline vivoLendFilePushSftpPipeline;

    private static final String FILE_TYPE_LEND="借款文件";
    
    
	@Override
	public PipelineProcessResponse pipelineProcess(PipelineProcessRequest request) {
		JSONObject facts = JSONObject.parseObject(request.getFacts());
		String batchNo = facts.getString("batchNo"),fileName = facts.getString("fileName"),
				fileType=facts.getString("fileType"),
				channel=facts.getString("channel");
		vivoFilePushDataReadService.filePushSftp(batchNo,fileName,fileType,channel);
		PipelineProcess nextProcess=terminalProcessService;
//		if(FILE_TYPE_LEND.equals(fileType)){
//			// 借款协议回灌
//			nextProcess=vivoLendFilePushSftpPipeline;
//		}
		return PipelineProcessResponse.builder()
                .nextProcess(nextProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .resultParam(request.getContextParam())
                .build();
	} ;

}
