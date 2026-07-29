package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.entity.mqdto.PPdActiveRepayNotifyBo;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LoanAccrualRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.TradeMsgRabbitMqRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.LimitChangeEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import groovy.transform.builder.Builder;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;

@RabbitMqHandler(routeName = PPdSystemConstant.RouteName_Code , routeKey = "channelcore.queue.tradeMsg", describe = "【消息】拍拍贷自动代扣消息")
public class PPdTradeMsgRabbitMqHandler extends AbsRabbitmqHandlerService<TradeMsgRabbitMqRequest, RabbitMqProcessResponse> {
	static final Joiner joiner=Joiner.on(",");
    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private CommonService commonService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private ChannelcoreProductImpl channelcoreProductImpl;
    @Autowired
    private CreditQueryServiceImpl creditQueryServiceImpl;
    
	@Override
	public void verifyParameter(TradeMsgRabbitMqRequest request) throws BizException {
        UserInfo userInfo = userService.queryByUid(request.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
	}

	@Override
	public RabbitMqProcessResponse handle(TradeMsgRabbitMqRequest request) throws ServiceException {
		final String reqJson = JSON.toJSONString(request);
		logger.info("拍拍贷接收入账消息 : {}", reqJson);
        List<TradeMsgRabbitMqRequest.RepayDetail> repayDetailList = request.getRepayDetailList();
        if (CollectionUtils.isEmpty(repayDetailList)) {
			return RabbitMqProcessResponse.builder().build();
		}
        Map<String,HashSet<TradeMsgData>> orders = new HashMap<String,HashSet<TradeMsgData>>();
        for (TradeMsgRabbitMqRequest.RepayDetail repayDetail : repayDetailList) {
        	String orderNo = repayDetail.getStageOrderNo() ;
        	LendOrder lendOrder = lendBasicService.queryByOrderNo(orderNo) ;
        	if (null==lendOrder || !lendOrder.getLoanStatus().equals("LEND_SUCCESS")) {
        		logger.warn("警告! order_no:{},非法! 忽略此消息",orderNo );
        		continue ;
        	}
        	///// 订单结清状态变更
        	OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
        	if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())) {
                lendBasicService.updateStatusAndMessageByOrderNo(orderNo, LendOrderStatusEnum.PAY_OFF.name(),
                		LendOrderStatusEnum.PAY_OFF.getDescribe());
            } ;
            //{"CH2020***":[10,20,20]}
            if (orders.get(repayDetail.getStageOrderNo())==null) {
            	HashSet<TradeMsgData> tradeMsg = new HashSet<TradeMsgData>();
            	TradeMsgData data = new TradeMsgData();data.setStage(repayDetail.getStage());
            	data.setRepaymentDate(repayDetail.getRepaymentDate());data.setStageOrderNo(repayDetail.getStageOrderNo());
            	tradeMsg.add(data);
            	orders.put(repayDetail.getStageOrderNo(), tradeMsg);
            } else {
            	HashSet<TradeMsgData> tradeMsg = orders.get(repayDetail.getStageOrderNo());
            	TradeMsgData data = new TradeMsgData();data.setStage(repayDetail.getStage());
            	data.setRepaymentDate(repayDetail.getRepaymentDate());data.setStageOrderNo(repayDetail.getStageOrderNo());
            	tradeMsg.add(data);
            	orders.put(repayDetail.getStageOrderNo(),tradeMsg);
            } ;
           
        } ;
        ////  非代扣还款  MANUAL_DEDUCT_ALL（人工催收发起代扣）、OFFLINE_REPAY（线下还款）
        if(!(DeductTypeEnum.AUTO_DEDUCT.name().equals(request.getDeductType().name()) 
        		|| DeductTypeEnum.MANUAL_DEDUCT_ALL.name().equals(request.getDeductType().name())
        		||DeductTypeEnum.OFFLINE_REPAY.name().equals(request.getDeductType().name()))) {
        	return (RabbitMqProcessResponse) convertToDto(null) ;
        };

		Iterator<Map.Entry<String,HashSet<TradeMsgData>>> it = orders.entrySet().iterator();
		while (it.hasNext()){
			Map.Entry<String,HashSet<TradeMsgData>> entry=it.next();
			String orderNo=entry.getKey();
			HashSet<TradeMsgData> stages =entry.getValue();
			if (stages == null || stages.isEmpty()) {
				continue ;
			} ;
			List<Integer> repayStagesList = stages.stream().map(TradeMsgData::getStage).collect(Collectors.toList());
			//调用公共还款计划逻辑
			OrderInfoResp orderInfoResp = null;
			LendOrder lendOrder = lendBasicService.queryByOrderNo(orderNo) ;
			try {
				RepayPlanReq req = RepayPlanReq.builder().serial(lendOrder.getSerial())
						.channel(lendOrder.getChannel()).build();
				orderInfoResp = repayPlanService.getRepayPlan(req);
			} catch (Exception e) {
				logger.warn("还款计划获取失败", e);
				throw new ServiceException(ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getCode(),
						ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getMsg());
			} ;
			UserApply credit = creditQueryServiceImpl.getUserApply(lendOrder.getUid(), lendOrder.getChannel());
			/// 还款计划列表
			List<OrderPlanResp> plansList = orderInfoResp.getPlans().stream()
					.filter(plan -> repayStagesList.contains(plan.getStageNo())).collect(Collectors.toList());
			PPdActiveRepayNotifyBo notifyBuilder = convertDtoActiveRepay(plansList) ;
			notifyBuilder.setOrderNo(credit.getSerial());
			notifyBuilder.setLoanNo(lendOrder.getSerial());
			notifyBuilder.setPeriodNos(joiner.join(repayStagesList));
			notifyBuilder.setRepayPlace("2");//代扣
			//推送还款结果
			String channel = lendOrder.getChannel();
			notifyBuilder.setSuccessTime(Lists.newArrayList(stages).get(0).getRepaymentDate()
					.getTime() / 1000);
			notifyBuilder.setRepayStatus("1");// 还款成功
			PPdNotifOutDTO outDto = commonService
					.egressPost(channel, "repayResultNotify", notifyBuilder, PPdNotifOutDTO.class);
			if (outDto.getCode() != 200) {
				logger.warn("返回结果非成功! code:"+outDto.getCode()+";mgs:"+outDto.getMsg());
				throw new ServiceException(new RuntimeException(outDto.getMsg()));
			} ;
			//// 还款成功后 推送 单计提通知 [还款成功、借款成功、逾期]
			LoanAccrualRabbitMqRequest req = new LoanAccrualRabbitMqRequest();
			req.setChannel(channel);
			req.setOrderNos(Arrays.asList(orderNo));
			req.setLimitChangeType(LimitChangeEnum.UP);
			req.setUid(lendOrder.getUid());
			channelcoreProductImpl.sendRouterEventExceedMsg(channel, "channelcore.queue.loanCalc", req);
		}

        return (RabbitMqProcessResponse) convertToDto(null);
	}

	@Builder
	@Getter
	@Setter
	private static class TradeMsgData {
		/** 期数 **/
		private Integer stage ;
		/** 借据号 **/
		private String stageOrderNo ;
		/** 还款日期 **/
		private Date repaymentDate ;
		
		@Override
		public int hashCode() {
			return Objects.hash(stageOrderNo,stage);
		}

		@Override
		public boolean equals(Object o) {
			if (o == null) return false;
			if (this == o) return true;
			if(this.getClass()!=o.getClass()) return false;
			if (o.getClass() != this.getClass()) return false;
			TradeMsgData that = (TradeMsgData) o;
			return Objects.equals(stage, that.stage) &&
					Objects.equals(stageOrderNo, that.stageOrderNo) &&
					Objects.equals(repaymentDate, that.repaymentDate);
		}
	}
	
	private PPdActiveRepayNotifyBo convertDtoActiveRepay ( List<OrderPlanResp> stagesPlan){
    	PPdActiveRepayNotifyBo activeRepayNotify = PPdActiveRepayNotifyBo.builder().build() ;
    	stagesPlan.forEach(plan -> {
    		activeRepayNotify.setAmount((null==activeRepayNotify.getAmount())?plan.getAmount():
    			(activeRepayNotify.getAmount()+plan.getAmount()));
    		activeRepayNotify.setPrincipleAmount((null==activeRepayNotify.getPrincipleAmount())?plan.getPrincipal():
    			(activeRepayNotify.getPrincipleAmount()+plan.getPrincipal()));
    		activeRepayNotify.setInterestFee((null==activeRepayNotify.getInterestFee())?plan.getFee():
    			(activeRepayNotify.getInterestFee()+plan.getFee()));
    		//// 总逾期
    		if (null == activeRepayNotify.getOverdueFee()) {
    			activeRepayNotify.setOverdueFee(plan.getLateFee() + plan.getInterest());
    		} else {
    			activeRepayNotify.setOverdueFee(plan.getLateFee() + plan.getInterest() 
    			    + activeRepayNotify.getOverdueFee());
    		} ;
    		/// 其它费用
    		if (null == activeRepayNotify.getOtherFee()) {
    			activeRepayNotify.setOtherFee(plan.getPrepaymentFee() + plan.getWarrantyFee());
    		} else {
    			activeRepayNotify.setOtherFee(plan.getPrepaymentFee() + plan.getWarrantyFee()
    			+ activeRepayNotify.getOtherFee());
    		}
    	});
    	activeRepayNotify.setOverdueList(Maps.newHashMap());
    	activeRepayNotify.setRemark(String.format("本金:%s元，利息%s元，罚息%s元", formatAmount(activeRepayNotify.getPrincipleAmount()),
    			formatAmount(activeRepayNotify.getInterestFee()),formatAmount(activeRepayNotify.getOverdueFee())));
		return activeRepayNotify ;
	}

	private String formatAmount (Integer intValue) {
		double doubleValue = BigDecimal.valueOf(intValue).divide(BigDecimal.valueOf(100))
				.doubleValue();
		DecimalFormat percentFormat = new DecimalFormat("0.00");

		return percentFormat.format(doubleValue);
	}	
	
	@Override
	public Object convertToDo(Request request) {
		return null;
	}

	@Override
	public Response convertToDto(Object value) {
		return null;
	}


}
