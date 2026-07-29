package cn.caijiajia.channelcore.difference.yzf.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.entity.mqdto.YzfLendResultPushNotifyBo;
import cn.caijiajia.channelcore.difference.yzf.entity.mqdto.YzfNotifOutDTO;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

@RabbitMqHandler(routeName = YzfSystemConstant.RouteName_Code, routeKey = "channelcore.queue.lendResult", describe = "【消息】借款结果消息")
public class YzfLendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse> {
	@Autowired
	private ICreditQueryService creditQueryServiceImpl;
	@Autowired
    private ILendBasicService lendBasicServiceImpl;
	///////
	private static final String CONTEXT_USERAPPLY_OBJ = "context_userApply_object";
    @Resource
    private CommonService commonService;
	@Autowired
	private ChannelcoreProductImpl channelcoreProductImpl;
    
	@Override
	public void verifyParameter(LendResultRabbitMqRequest request) throws BizException {
		String channel = HttpReqContextLocal.getChannel();
		UserApply userApply = creditQueryServiceImpl.getUserApply(request.getUid(), channel);
        if (null == userApply) {
        	logger.warn(">>>无效的uid,拒绝处理! uid:{}",new Object[] {request.getUid()});
            throw new BizException(new RuntimeException("无效的uid,拒绝处理!"));
        } ;
        LendStatusCode lendStatusCode = request.getLendStatus() ;
        if ( ! (null != lendStatusCode && (LendStatusCode.rejected == lendStatusCode || LendStatusCode.lendFailed == lendStatusCode
        		|| LendStatusCode.lent == lendStatusCode) )) {
        	logger.warn("警告! 消息非终态,忽略消息 .");
        	logger.info("消息体:{}",new Object[] {JSONObject.toJSONString(request)});
        	throw new BizException(new RuntimeException("消息非终态,忽略消息"));
        } ;
        HttpReqContextLocal.get().refreshArgument(CONTEXT_USERAPPLY_OBJ, userApply);
	} ;

	@Override
	public RabbitMqProcessResponse handle(LendResultRabbitMqRequest request) throws ServiceException {
		logger.info("翼支付接收借款结果消息 : {} ", new Object[] {JSONObject.toJSONString(request)});
		UserApply userApply = (UserApply)HttpReqContextLocal.getArgs()
				                       .get(CONTEXT_USERAPPLY_OBJ);
        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicServiceImpl.dealLendResult(request);
        if (lendOrder == null) {
			logger.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
			//用户在还呗借款调用额度推送逻辑
//			LoanAccrualRabbitMqRequest req = new LoanAccrualRabbitMqRequest();
//			req.setChannel(HttpReqContextLocal.getChannel());
//			req.setOrderNos(Arrays.asList(new String[]{request.getOrderNo()}));
//			req.setLimitChangeType(LimitChangeEnum.DOWN);
//			req.setUid(request.getUid());
//			logger.info("发送额度变更消息：{}", JSON.toJSONString(req));
//			channelcoreProductImpl.sendRouterEventExceedMsg(HttpReqContextLocal.getChannel(), "channelcore.queue.loanCalc", req);
			return RabbitMqProcessResponse.builder().build();
		}
        String granResult = LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus())?
        		"SUCCESS":(LendOrderStatusEnum.LEND_FAIL.name().equals(lendOrder.getLoanStatus())?"FAIL":"APPLYING");
        YzfLendResultPushNotifyBo push = YzfLendResultPushNotifyBo.builder()
        		.requestSeq(lendOrder.getSerial())
        		.applyNo(userApply.getSerial())
        		.grantResult(granResult)
        		.interestType("YEAR_RATE")
        		.build();
    	
        if (LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus())) {
			push.setInterestRate(request.getLendFeeRate().floatValue()/100+"");
        	push.setLendingAmount(String.valueOf(lendOrder.getAmount()/100));
        	push.setWithdrawAmount(String.valueOf(lendOrder.getAmount()/100));
        	push.setLendingFinishDate(DateUtil.convert2Str(request.getLendResultTime(), DateUtil.STANDARD_DATE_TIME_FORMAT));
        	//// 没有 担保费率  只有担保费用
        	/*push.setPolicyRateType("YEAR_RATE"); //保费类型
        	push.setInsuranceType("2"); // 保险类型*/        	
        } else {
        	push.setFailCode(request.getLendStatus().name());
        	push.setFailReason(request.getLendStatus().getCaption());
        } ;
        LendOrderExt lendOrderExt = lendBasicServiceImpl
        		.queryExtBySerialAndChannel(lendOrder.getSerial(),lendOrder.getChannel());
        push.setOuterOrderNo(lendOrder.getOrderNo());
		String assetBank= StringUtils.isBlank(lendOrderExt.getBank())?null:"HUANBEI_"+lendOrderExt.getBank();
        push.setFundCode(assetBank);
        push.setFundName(assetBank);
        //推送借款结果
        YzfNotifOutDTO outDto =commonService.egressPost(lendOrder.getChannel(), "lendResultNotify", push, YzfNotifOutDTO.class);
        if (!outDto.getSuccess()) {
            logger.warn("返回结果非成功! code:"+outDto.getErrorCode()+";mgs:"+outDto.getErrorMsg());
            throw new ServiceException(new RuntimeException(outDto.getErrorMsg()));
        } ;
        //翼支付不需要本渠道借款额度变更推送
//        if (LendOrderStatusEnum.isLendSuccess(lendOrder.getLoanStatus())) {
//            LoanAccrualRabbitMqRequest req = new LoanAccrualRabbitMqRequest();
//            req.setChannel(lendOrder.getChannel());
//            req.setOrderNos(Arrays.asList(new String[] {request.getOrderNo()}));
//            req.setLimitChangeType(LimitChangeEnum.DOWN);
//			req.setUid(lendOrder.getUid());
//			logger.info("发送额度变更消息：{}", JSON.toJSONString(req));
//            channelcoreProductImpl.sendRouterEventExceedMsg(lendOrder.getChannel(), "channelcore.queue.loanCalc", req);
//        } ;
		return convertToDto(null);
	} ;

	@Override
	public Object convertToDo(Request request) {
		return null;
	}

	@Override
	public RabbitMqProcessResponse convertToDto(Object value) {
		return RabbitMqProcessResponse.builder().build();
	}

}
