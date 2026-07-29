package cn.caijiajia.channelcore.service.processor.pipeline;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.CHANNELCORE;
import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import javax.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.RabbitMqProcessRequest;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.annotation.PipelineProcessor;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcess;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.TerminalProcessService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.SpringContextHelper;
import cn.caijiajia.channelcore.service.bo.credit.CreditRealNameMobileChanngeBO;
import cn.caijiajia.channelcore.service.bo.credit.CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditApplyServiceImplV1;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditBeforeRealNameAuthenServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.defaults.IUserApplyService;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.redis.client.impl.DefaultStringRedisTemplate;
import cn.hutool.core.util.StrUtil;

@PipelineProcessor(name = "ApplyAsyncSubmitPipeline" , maxTimes = 10 , isAlarm=true )
public class ApplyAsyncSubmitPipeline implements PipelineProcess {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private TerminalProcessService terminalProcessService;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;
	@Autowired
	private ChannelcoreProductImpl channelcoreProductImpl;
	@Autowired
	private UserApplyLogWrapMapper userApplyLogWrapMapper;
	@Autowired
	private CreditApplyServiceImplV1 creditApplyServiceImplV1;
	@Autowired
	private CreditBeforeRealNameAuthenServiceImpl creditBeforeRealNameAuthenServiceImpl;
	@Autowired
	private List<ICreditSubmitService> creditSubmitServiceList;
	@Autowired
	private UserApplyLogMapper userApplyLogMapper;
	@Autowired(required=false)
	@Qualifier("redisClientService")
	private RedisClient redisClientService;
	@Autowired
	private IUserApplyService userApplyService;
	@Autowired
	private FlowNodeUtils flowNodeUtils;

	private static final String REDIS_KEY_PREFIX="channelcore:credit_apply_resubmit_check:";

	/**
	 * 开始授信申请流程
	 * @param request
	 * @return PipelineProcessResponse
	 */
	@Override
	public PipelineProcessResponse pipelineProcess(PipelineProcessRequest request) {
		JSONObject facts = JSON.parseObject(request.getFacts());
		String channel = (String) facts.get("channel");
		String lawId = (String) facts.get("lawId");
		String uid = (String) facts.get("uid");
		String applyNo = (String) facts.get("applyNo");
		PipelineExecStatus pipelineExecStatus;
		UserApply ua = userApplyWrapMapper.getUserApply(uid,channel);
		if ( null != ua) {
			logger.info("已存在授信记录,在渠道:{} 用户uid:{}",channel,uid);
			final boolean assetAccountExpired = userApplyService.checkUserApplyAssetAccountExpired(ua);
			final boolean supportDenied = userApplyService.checkUserApplyDenied(ua);
			if (assetAccountExpired || supportDenied) {
				logger.warn("授信用户在渠道授信已过期或支持失败重复授信:{}存在授信uid:{}", channel, uid);
			} else {
				return PipelineProcessResponse.builder()
						.nextProcess(terminalProcessService)
						.processExecStatus(PipelineExecStatus
								.DONE)
						.resultParam(request.getContextParam())
						.build();
			}
		}
		// 创建上下文
		HttpReqContextLocal hrcl = HttpReqContextLocal.get();
		if (hrcl == null) HttpReqContextLocal.creation() ;
		HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME, channel);
		String errorMsg = null;
		CreditApplyRequest creditApplyRequest = null;
		// 是否灰度
        boolean isGray = configsUtil.commonInGray(CommonGraySwitch.ALREADY_REAL_NAME_MODIFY_MOBILE, channel, "NULL");
        // 新流程
        if (isGray) {
    		CreditRealNameMobileChanngeBO realName = this.newBuildCredirApply(creditApplyRequest,channel, lawId, uid);
    		creditApplyRequest = realName.getBuildCreditApplyRequest();
    		//重试
    		if (realName.getResult() == RealNameMbileChanngeResultEnum.AUDIT 
    				|| realName.getResult() == RealNameMbileChanngeResultEnum.UNKNOWN) {
    			boolean isRunMaxNum = isRunMaxNumIsDone(request, channel, uid);
    			if (isRunMaxNum) {
    				return credutSubmitFail(channel, lawId, uid, applyNo, creditApplyRequest, StrUtil.format("{},超过最大重试次数", realName.getMessage()),
    						() -> PipelineProcessResponse.builder()
    		                .nextProcess(terminalProcessService)
    		                .processExecStatus(PipelineExecStatus.DONE)
    		                .resultParam(request.getContextParam()).build());
    			} else {
    				return PipelineProcessResponse.builder() 
    		                .nextProcess(this)
    		                .processExecStatus(PipelineExecStatus.PAUSED)
    		                .resultParam(request.getContextParam()).build();
    			}
    		}
    		//失败中断提交AC
    		if (realName.getResult() == RealNameMbileChanngeResultEnum.FAIL) {
    			return credutSubmitFail(channel, lawId, uid, applyNo, creditApplyRequest, realName.getMessage(),()-> PipelineProcessResponse.builder()
		                .nextProcess(terminalProcessService)
		                .processExecStatus(PipelineExecStatus.DONE)
		                .resultParam(request.getContextParam())
		                .build());
    		}
        } else {
        	try {
        		creditApplyRequest = this.oldBuildCreditApply(channel, lawId, uid);
			} catch (Exception e) {
				errorMsg = e.getMessage();
			}
        }
		boolean isDone = isRunMaxNumIsDone(request, channel, uid);
		if (isDone) {
			return credutSubmitFail(channel, lawId, uid, applyNo, creditApplyRequest, StringUtils.defaultIfBlank(errorMsg,"超过最大重试次数"),
					() -> PipelineProcessResponse.builder()
	                .nextProcess(terminalProcessService)
	                .processExecStatus(PipelineExecStatus.DONE)
	                .resultParam(request.getContextParam())
	                .build());
		}
		boolean reult=false;
		if(creditApplyRequest!=null){
			try {
				reult = this.applySubmit (channel,lawId,uid,creditApplyRequest) ;
			} catch (TerminationException e) { ///// 终止异常 ，可以直接发送消息通知渠道
				ApplyResp resp = (ApplyResp)e.getResponse() ;
				reult = true ;
				return credutSubmitFail(channel, lawId, uid, applyNo, creditApplyRequest, resp.getReturnMessage(),() -> PipelineProcessResponse.builder()
		                .nextProcess(terminalProcessService)
		                .processExecStatus(PipelineExecStatus.DONE)
		                .resultParam(request.getContextParam())
		                .build());
			}
		}
		HttpReqContextLocal.clear();
		pipelineExecStatus = reult ? PipelineExecStatus.DONE : PipelineExecStatus.PAUSED;
		return PipelineProcessResponse.builder()
                .nextProcess(terminalProcessService)
                .processExecStatus(pipelineExecStatus)
                .resultParam(request.getContextParam())
                .build();
	}

	/**
	 * <strong>判断节点重试最大次数</strong>
	 * 
	 * @param request
	 * @param channel
	 * @param uid
	 * @return
	 */
	private boolean isRunMaxNumIsDone(PipelineProcessRequest request, String channel, String uid) {
		//////异步提交进件超过最大值是否Done
		JSONObject channelParam = configsUtil.getChannelParam(channel);
		String asyncSumbitApplyMaxIsDone = channelParam.getString("asyncSumbitApplyMaxIsDone");
		//////最大执行次数
		if (request.getHandledTimes() == (request.getMaxTimes() -1) && 
				StringUtils.isNotBlank(asyncSumbitApplyMaxIsDone) && asyncSumbitApplyMaxIsDone.equals("true")) {
			logger.info("进件处理达到最大次数.uid={}, channel={}",uid,channel);
			return true;
		}
		return false;
	}

	/**
	 * <strong> 授信提交失败处理 </strong>
	 * 注意：单独抽离出一个方法,有三处有调用
	 * @param channel
	 * @param lawId
	 * @param uid
	 * @param applyNo
	 * @param creditApplyRequest
	 * @param message
	 * @param exceptionSupplier
	 * @return
	 */
	private PipelineProcessResponse credutSubmitFail(String channel, String lawId, String uid, String applyNo,
			CreditApplyRequest creditApplyRequest, String message , Supplier<PipelineProcessResponse> exceptionSupplier) {
		JSONObject messageHeader = new JSONObject();
		userApplyLogMapper.upualogStatusAndMsgAndApplyInfoByChannelAndUidAndLawid(uid, channel,
				SubmitStatusEnum.SUBMIT_FAIL.name(),message,lawId,JSONObject.toJSONString(creditApplyRequest));
		messageHeader.put(RabbitMqProcessRequest.MSG_HED_INMSG_KEY, message);
		messageHeader.put(RabbitMqProcessRequest.MSG_HED_INCODE_KEY, "E_C_3");
		CreditResultRabbitMqRequest crrmqR = new CreditResultRabbitMqRequest();
		crrmqR.setChannel(channel);
		crrmqR.setUid(uid);
		crrmqR.setLawId(lawId);
		crrmqR.setSerial(applyNo);
		crrmqR.setSendSource(CHANNELCORE);
		channelcoreProductImpl.sendRouterEventExceedMsg(channel,"channelcore.queue.auditResultMsg",
				RabbitMqProcessRequest.builder()
						.bodyData(JSON.toJSONString(crrmqR)).messageHeader(messageHeader)
						.build());
		HttpReqContextLocal.clear();
		return exceptionSupplier.get();
	}

	public CreditRealNameMobileChanngeBO newBuildCredirApply(CreditApplyRequest creditApplyRequest, String channel,String lawId,String uid) {
		CreditRealNameMobileChanngeBO realName = creditBeforeRealNameAuthenServiceImpl.realNameMobileChannge(channel, lawId, uid, null);
		creditApplyRequest = realName.getBuildCreditApplyRequest();
		if (realName.getResult()==CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum.SUCCESS ||
				realName.getResult() == CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum.NO_NEED) {
			//无需实名手机号修改
			if (realName.getResult() == CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum.NO_NEED) {
				// 走老逻辑
				creditApplyRequest = this.oldBuildCreditApply(channel, lawId, uid);
			} else {
				creditSubmitServiceList.stream().filter(service -> service.getCreditChannel().equals(channel))
						.findFirst().orElseThrow( ()-> new BizException("授信提交未匹配实现类"))
						.beforeCreditSubmit(creditApplyRequest);
			}
		}
		return realName;
	}
	
	public CreditApplyRequest oldBuildCreditApply(String channel,String lawId,String uid) {
		ApplyAsyncSubmitPipeline applyAsyncSubmitPipeline = 
				(ApplyAsyncSubmitPipeline)SpringContextHelper.getBean("applyAsyncSubmitPipeline", ApplyAsyncSubmitPipeline.class);
		return applyAsyncSubmitPipeline.getCreditApplyRequest(channel,lawId,uid);
	}
	
	/**
	 * 组装request对象
	 * @param channel
	 * @param lawId
	 * @param uid
	 * @return CreditApplyRequest
	 */
	public CreditApplyRequest getCreditApplyRequest(String channel,String lawId,String uid){
		flowNodeUtils.uploadImgNode(channel);
		ICreditSubmitService iCreditSubmitService = null ;
		for (int i = 0 ; (creditSubmitServiceList != null
				&& i < creditSubmitServiceList.size()) ; i++) {
			if(channel.equals(creditSubmitServiceList.get(i).getCreditChannel())){
				iCreditSubmitService = creditSubmitServiceList.get(i);
				break;
			}
		}
		if(iCreditSubmitService == null){
			logger.error("授信提交未匹配实现类.channel={}",channel);
			throw new BizException("授信提交未匹配实现类");
		}
		UserApplyLog ualog = userApplyLogWrapMapper.getUserApplyLogByLawId(lawId);
		String applyinfo = ualog.getApplyInfo();
		CreditApplyRequest car = JSON.parseObject(applyinfo, CreditApplyRequest.class);
		if(Objects.nonNull(car)){
			car.setUid(uid);
			car.setChannel(channel);
		}
		logger.info("开始异步授信处理：{}",JSONObject.toJSON(car));
		// 授信提交前处理，如 ocr 资料
		iCreditSubmitService.beforeCreditSubmit(car);
		return car;
	}
	
	private boolean applySubmit (String channel,String lawId,String uid,CreditApplyRequest creditApplyRequest) {
		// 同一人不同渠道重复进件提交拦截判断
		String redisKey = REDIS_KEY_PREFIX + uid;
		DefaultStringRedisTemplate redisTemp = (DefaultStringRedisTemplate)redisClientService.getRedisOps();
		String redisVal=redisTemp.opsForValue().get(redisKey);
		if(StringUtils.isEmpty(redisVal)){
			// 缓存的有效时间,设置为此pipeline重试到最大次数所需时间较为合适
			redisTemp.opsForValue().set(redisKey,channel,10, TimeUnit.MINUTES);
		}else if(!channel.equals(redisVal)){
			ApplyResp resp=new ApplyResp();
			resp.setReturnMessage("同一人不同渠道重复进件提交未能许可");
			logger.warn("同一人不同渠道重复进件提交未能许可.uid={}.已进件提交渠道={}.再次提交渠道={}",uid,redisVal,channel);
			throw new TerminationException(resp);
		}
		//授信提交 + 归因
		ApplyResp applyResp = creditApplyServiceImplV1.creditApply(uid,lawId,channel,creditApplyRequest);
		logger.info("授信提交返回结果:uid={},lawId={},channel={},applyResp={}",uid,lawId,channel,JSON.toJSON(applyResp));
//		redisTemp.delete(redisKey);
		return applyResp != null;
	}
}
