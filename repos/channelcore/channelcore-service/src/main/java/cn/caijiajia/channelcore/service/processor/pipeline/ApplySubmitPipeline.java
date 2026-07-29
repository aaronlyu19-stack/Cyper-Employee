package cn.caijiajia.channelcore.service.processor.pipeline;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.annotation.PipelineProcessor;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcess;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.TerminalProcessService;
import cn.caijiajia.channelcore.service.common.credit.ApplySubmitService;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import javax.annotation.Resource;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.CHANNELCORE;
import static cn.caijiajia.channelcore.constants.ChannelParamConstants.MSG_FROM_APP_API;


@PipelineProcessor(name = "ApplySubmitPipeline" , maxTimes = 5 , isAlarm=true )
public class ApplySubmitPipeline implements PipelineProcess {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private TerminalProcessService terminalProcessService;
    @Autowired
	private ApplySubmitService applySubmitService;
	@Autowired
	private ChannelcoreProductImpl channelcoreProductImpl;
	@Resource
	private UserApplyWrapMapper userApplyWrapMapper;
	@Resource(name = "threadPoolTaskExecutorForApply")
	private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    
	@Override
	public PipelineProcessResponse pipelineProcess(PipelineProcessRequest request) {
		JSONObject facts = JSONObject.parseObject(request.getFacts());
		String channel=(String) facts.get("channel");
		String lawId=(String) facts.get("lawId");
		String uid=(String) facts.get("uid");
		CreditApplyRequest applyRequest=JSONObject.parseObject(JSONObject.toJSONString(facts.get("creditApplyRequest")),CreditApplyRequest.class);
		logger.info("ApplySubmitPipeline doing...channel={},lawId={},uid={}",channel,lawId,uid);
		PipelineExecStatus pipelineExecStatus=PipelineExecStatus.DONE;
		UserApply userApply=userApplyWrapMapper.getUserApply(uid,channel);
		if(null!=userApply){
			logger.info("已存在授信.用户uid:{}在渠道:{}存在授信..",uid,channel);
		}else {
			// 最后一次重试 直接设置 done
			if(request.getHandledTimes()==request.getMaxTimes()-1){
				//最后一次执行,ua无记录,发送本次进件消息，供下游渠道按需消费处理
				userApply=userApplyWrapMapper.getUserApply(uid,channel);
				if(userApply==null){
					threadPoolTaskExecutor.execute(() -> {
						try {
							Thread.sleep(1000);
							CreditResultRabbitMqRequest creditResultRabbitMqRequest=new CreditResultRabbitMqRequest();
							creditResultRabbitMqRequest.setChannel(channel);
							creditResultRabbitMqRequest.setUid(uid);
							creditResultRabbitMqRequest.setLawId(lawId);
							creditResultRabbitMqRequest.setSerial(applyRequest.getApplyNo());
							creditResultRabbitMqRequest.setFromApp(MSG_FROM_APP_API);
							creditResultRabbitMqRequest.setSendSource(CHANNELCORE);
							logger.info("ApplySubmitPipeline 发送进件失败的用户消息... creditResultRabbitMqRequest={}",JSONObject.toJSONString(creditResultRabbitMqRequest));
							channelcoreProductImpl.sendRouterEventExceedMsg(channel,"channelcore.queue.auditResultMsg", creditResultRabbitMqRequest);
						} catch (InterruptedException e) {
							logger.error("ApplySubmitPipeline 发送进件失败的用户消息异常,channel={},uid={},lawId={},applyNo={}",channel,uid,applyRequest.getApplyNo(),e);
						}
					});
				}
			}else {
				Boolean hasSumbit=applySubmitService.applySubmit(channel,lawId,uid,applyRequest);
				pipelineExecStatus= hasSumbit?PipelineExecStatus.DONE : PipelineExecStatus.PAUSED;
			}
		}
		return PipelineProcessResponse.builder()
                .nextProcess(terminalProcessService)
                .processExecStatus(pipelineExecStatus)
                .resultParam(request.getContextParam())
                .build();
	}



}
