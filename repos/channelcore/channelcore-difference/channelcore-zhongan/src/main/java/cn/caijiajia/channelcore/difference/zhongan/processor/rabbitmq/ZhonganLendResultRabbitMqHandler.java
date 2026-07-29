package cn.caijiajia.channelcore.difference.zhongan.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.entity.mqdto.ZhonganLendResultPushNotifyBo;
import cn.caijiajia.channelcore.difference.zhongan.entity.mqdto.ZhonganNotifOutDTO;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;


@RabbitMqHandler(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "channelcore.queue.lendResult", describe = "【消息】借款结果消息")
public class ZhonganLendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse> {
	@Autowired
	private ICreditQueryService creditQueryServiceImpl;
	@Autowired
    private ILendBasicService lendBasicServiceImpl;
	///////
	private static final String CONTEXT_USERAPPLY_OBJ = "context_userApply_object";
    @Resource
    private CommonService commonService;
	@Resource
	private ILendQueryService lendQueryService;
    
	@Override
	public void verifyParameter(LendResultRabbitMqRequest request) throws BizException {
		String channel = HttpReqContextLocal.getChannel();
		UserApply userApply = creditQueryServiceImpl.getUserApply(request.getUid(), channel);
        if (null == userApply) {
        	logger.warn(">>>无效的uid,拒绝处理! uid:{}",request.getUid());
            throw new BizException(new RuntimeException("无效的uid,拒绝处理!"));
        }
        LendStatusCode lendStatusCode = request.getLendStatus() ;
        if ( ! (null != lendStatusCode && (LendStatusCode.rejected == lendStatusCode || LendStatusCode.lendFailed == lendStatusCode
        		|| LendStatusCode.lent == lendStatusCode) )) {
        	logger.warn("警告! 消息非终态,忽略消息 .");
        	logger.info("消息体:{}",JSONObject.toJSON(request));
        	throw new BizException(new RuntimeException("消息非终态,忽略消息"));
        }
        HttpReqContextLocal.get().refreshArgument(CONTEXT_USERAPPLY_OBJ, userApply);
	}

	@Override
	public RabbitMqProcessResponse handle(LendResultRabbitMqRequest request) throws ServiceException {
		logger.info("众安接收借款结果消息 : {} ", JSONObject.toJSON(request));
//		UserApply userApply = (UserApply)HttpReqContextLocal.getArgs().get(CONTEXT_USERAPPLY_OBJ);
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
		ZhonganLendResultPushNotifyBo push = ZhonganLendResultPushNotifyBo.builder()
        		.productCode("HB")
				.thirdUserNo(lendOrder.getCuid())
        		.loanApplyNo(lendOrder.getSerial())
        		.status(this.getLoanStatus(lendOrder.getLoanStatus()))
        		.loanAmount(NumberUtil.divide(lendOrder.getAmount(),100))
				.loanDate(DateUtil.formatDate(lendOrder.getCreatedAt(),"yyyy-MM-dd HH:mm:ss"))
				.totalInstallmentNo(lendOrder.getStage())
				.repayWay("20")
				.withdrawCardNo(lendOrder.getBankCardNo())
        		.build();

		//借款成功
        if (LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus())) {
			//调用公共查询订单逻辑
			LendQueryReq lendQueryReq = new LendQueryReq();
			lendQueryReq.setUid(lendOrder.getUid());
			lendQueryReq.setOrderNo(lendOrder.getOrderNo());
			OrdersInfo ordersInfo = lendQueryService.lendQuery(lendQueryReq);
			push.setWithdrawAmount(NumberUtil.divide(lendOrder.getAmount(),100));
        	push.setWithdrawDate(DateUtil.formatDate(lendOrder.getLentTime(),"yyyy-MM-dd HH:mm:ss"));
        	push.setInterestRate(ordersInfo.getFeeRate());
			push.setInterestType("1");
        }

		if(LendOrderStatusEnum.SUBMIT_FAIL.name().equals(lendOrder.getLoanStatus())
				||LendOrderStatusEnum.LEND_FAIL.name().equals(lendOrder.getLoanStatus())){
			push.setResultCode(ChannelBusinessErrorEnum.LEND_FAIL.getCode());
			push.setResultMsg(lendOrder.getMessage());
		}
//       获取资方
//        LendOrderExt lendOrderExt = lendBasicServiceImpl
//        		.queryExtBySerialAndChannel(lendOrder.getSerial(),lendOrder.getChannel());
//		String assetBank= StringUtils.isBlank(lendOrderExt.getBank())?null:"HUANBEI_"+lendOrderExt.getBank();
//        push.setFundCode(assetBank);
//        push.setFundName(assetBank);
        //推送借款结果
		commonService.egressPost(lendOrder.getChannel(), "lendResultNotify", push, ZhonganNotifOutDTO.class);
        //不需要本渠道借款额度变更推送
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
	}

	private String getLoanStatus(String loanStatus){
		switch (loanStatus){
			case "LEND_SUCCESS":
				return "3";
			case "LEND_FAIL":
				return "2";
			case "PROCESSING":
				return "1";
			case "CREATED":
				return "0";
			default:
				return "2";
		}
	}

	@Override
	public Object convertToDo(Request request) {
		return null;
	}

	@Override
	public RabbitMqProcessResponse convertToDto(Object value) {
		return RabbitMqProcessResponse.builder().build();
	}

}
