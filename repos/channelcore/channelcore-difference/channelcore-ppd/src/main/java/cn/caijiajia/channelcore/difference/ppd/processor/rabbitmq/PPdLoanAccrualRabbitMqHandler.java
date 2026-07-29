package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.entity.mqdto.PPdRepayPlanNotifyBo;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LoanAccrualRabbitMqRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.PlanStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import com.alibaba.fastjson.JSONArray;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

@RabbitMqHandler(routeName = PPdSystemConstant.RouteName_Code,routeKey = "channelcore.queue.loanCalc",describe = "【消息】拍拍贷单计提动账通知")
public class PPdLoanAccrualRabbitMqHandler extends AbsRabbitmqHandlerService<LoanAccrualRabbitMqRequest, RabbitMqProcessResponse>{
    @Autowired
    private LendBasicServiceImpl lendBasicService;
    @Autowired
    private RepayPlanServiceImpl repayPlanService;
    @Autowired
    private CreditQueryServiceImpl creditQueryServiceImpl;
    @Autowired
    private CommonService commonService;
	@Autowired
	private RepayBasicServiceImpl repayBasicServiceImpl;

	@Override
	public void verifyParameter(LoanAccrualRabbitMqRequest request) throws BizException {
	}

	@Override
	public RabbitMqProcessResponse handle(LoanAccrualRabbitMqRequest request) throws ServiceException {
		List<String> orderNos = request.getOrderNos() ;
		for (String order : orderNos) {
			LendOrder lendOrder = lendBasicService
					.queryByOrderNoAndChannel(order, request.getChannel());
			if (null == lendOrder) {
				logger.warn("警告! 非法订单 order:{}, channel:{}",order,request.getChannel());
				continue ;
			};
			if (lendOrder.getLoanStatus().equals("PAY_OFF") ) {
				logger.info("此订单已结清 orderNo:{}",order);
				if ((System.currentTimeMillis() - lendOrder.getUpdatedAt().getTime()) > 23 * 60 * 60 * 1000 ) {
					logger.info("订单已经超过 23小时，无须推送");
					continue ;
				} ;
			} else if (!lendOrder.getLoanStatus().equals("LEND_SUCCESS") ) {
				logger.warn("警告! 非法订单(非成功的借款) order:={}, channel:={}",order,request.getChannel());
				continue ;
			} ;
			UserApply credit = creditQueryServiceImpl.getUserApply(lendOrder.getUid(), request.getChannel());
	        //调用公共还款计划逻辑
	        OrderInfoResp orderInfoResp = null;
	        try {
	            RepayPlanReq req = RepayPlanReq.builder().serial(lendOrder.getSerial())
	            		.channel(lendOrder.getChannel()).build();
	            orderInfoResp = repayPlanService.getRepayPlan(req);
	        } catch (ServiceException e) {
	            logger.warn("还款计划获取失败", e);
	            throw e;
	        } catch (Exception e) {
	            logger.warn("还款计划获取失败", e);
	            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getCode(), 
	            		ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getMsg());
	        } ;
	        
	        List<OrderPlanResp> orderPlans = orderInfoResp.getPlans() ;
	        List<PPdRepayPlanNotifyBo.PlanInfo> notifyPlan = new ArrayList<PPdRepayPlanNotifyBo.PlanInfo>();
			List<RepayOrder> repayOrderList = repayBasicServiceImpl.fundOrderByChannelAndOrderNoAndRepaySuc(HttpReqContextLocal.getChannel()
					, lendOrder.getOrderNo());
	        for (OrderPlanResp orderPlanResp : orderPlans) {
	        	PPdRepayPlanNotifyBo.PlanInfo planInfo = convertDtoInfoPlan(repayOrderList , orderInfoResp,orderPlanResp);
	        	notifyPlan.add(planInfo);
			} ;
	        PPdRepayPlanNotifyBo notify = PPdRepayPlanNotifyBo.builder()
	        		.orderNo(credit.getSerial())
	        		.loanNo(lendOrder.getSerial())
	        		.bankCard(lendOrder.getBankCardNo())
	        		.openBank(lendOrder.getBankName())
	        		.canPrepay(1)
	        		.repaymentPlan(notifyPlan)
					//阳关消金T+2,其他资方T+1
	        		.canPrepayTime("YGXJCFC".equals(orderInfoResp.getBank())?DateUtils.addDays(lendOrder.getLendDate(), 2).getTime() / 1000:DateUtils.addDays(lendOrder.getLendDate(), 1).getTime() / 1000)
					.orderRate(orderInfoResp.getAnnualFeeRate().divide(BigDecimal.valueOf(100),2, RoundingMode.HALF_UP).floatValue())
					.build();
	        //单计提动账通知第三方
	        PPdNotifOutDTO outDto = commonService.
	        		egressPost(request.getChannel(), "loanCalcChangeNotify", notify, PPdNotifOutDTO.class);
	        if (outDto.getCode() != 200) {
	        	logger.warn("单计提动账通知返回结果非成功! code:"+outDto.getCode()+";mgs:"+outDto.getMsg());
	        	throw new ServiceException(new RuntimeException(outDto.getMsg()));
	        } ;
		} ;
		return RabbitMqProcessResponse.builder().build();
	}

	private PPdRepayPlanNotifyBo.PlanInfo convertDtoInfoPlan (List<RepayOrder> repayOrderList , OrderInfoResp orderInfoResp , OrderPlanResp orderPlan) {
		PPdRepayPlanNotifyBo.PlanInfo.PlanInfoBuilder planBuilder = PPdRepayPlanNotifyBo.PlanInfo.builder() ;
		planBuilder.periodNo(orderPlan.getStageNo());
		planBuilder.dueTime(orderPlan.getRepaymentDate().getTime() / 1000);
		planBuilder.amount(orderPlan.getAmount());
		planBuilder.principalAmount(orderPlan.getPrincipal());
		planBuilder.interestFee(orderPlan.getFee());
		/// 滞纳金 + 罚息
		planBuilder.overdueFee(orderPlan.getLateFee() + orderPlan.getInterest());
		/// 提前结清违约金 + 应还担保费 
		planBuilder.otherFee(orderPlan.getPrepaymentFee() + orderPlan.getWarrantyFee());
		/// 总金额 - 未还款金额
		planBuilder.paidAmount(orderPlan.getAmount() - orderPlan.getLeftAmount()) ;
		/// 本金 - 未还本金
		planBuilder.paidPrincipalAmount(orderPlan.getPrincipal() - orderPlan.getLeftPrincipal()) ;
		/// 息费 - 未还手续费
		planBuilder.paidInterestFee(orderPlan.getFee() - orderPlan.getLeftFee()) ;
		/// 滞纳金 + 罚息 - 未还滞纳金 - 未还罚息
		planBuilder.paidOverdueFee(orderPlan.getLateFee() + orderPlan.getInterest() - orderPlan.getLeftLateFee() - orderPlan.getLeftInterest()) ;
		/// 提前结清违约金 + 应还担保费  - 未还提前结清违约金 - 未还应还担保费 
		planBuilder.paidOtherFee(orderPlan.getPrepaymentFee() + orderPlan.getWarrantyFee() - orderPlan.getLeftPrepaymentFee() - orderPlan.getLeftWarrantyFee());
		/// 减免费
		planBuilder.waiverFee(0);
		planBuilder.payType(5);
		planBuilder.billStatus(convertPlanStatus(orderPlan.getLendStatus(), orderPlan.getExceedStatus()));
		planBuilder.settleType(judgeSettleType(repayOrderList,orderPlan));
		planBuilder.canRepayTime(orderPlan.getRepaymentDate().getTime() / 1000) ;
		planBuilder.successTime(orderPlan.getRepaidAt() != null ?
				             orderPlan.getRepaidAt().getTime() / 1000:null);
		planBuilder.remark(String.format("含本金%s元，利息&手续费%s元，担保费%s元，逾期费%s元",
				formatAmount(orderPlan.getPrincipal()),formatAmount(orderPlan.getFee()),
						formatAmount(orderPlan.getWarrantyFee()),formatAmount(orderPlan.getLateFee() + orderPlan.getInterest())));
		return planBuilder.build() ;
	} ;
	
	private String formatAmount (Integer intValue) {
		double doubleValue = BigDecimal.valueOf(intValue).divide(BigDecimal.valueOf(100))
				.doubleValue();
		DecimalFormat percentFormat = new DecimalFormat("0.00");
		return percentFormat.format(doubleValue);
	}
	
	
    private int convertPlanStatus(String lendStatus, String exceedStatus) {
        Integer code = PlanStatusEnum.from(lendStatus, exceedStatus);
		return code;
    }

	private int judgeSettleType(List<RepayOrder> repayOrderList, OrderPlanResp planInfo) {
		int result = 3;
		List<Integer> repayOrderPayoff = new ArrayList<Integer>() ,
				repayOrderSingle = new ArrayList<Integer>()  ;
		for (RepayOrder repayOrder:repayOrderList) {
			if ("PAYOFF".equals(repayOrder.getRepayType())) {
				repayOrderPayoff.addAll(JSONArray.parseArray(repayOrder.getStages(),Integer.class))  ;
			} else if ("SINGLE".equals(repayOrder.getRepayType())) {
				repayOrderSingle.addAll(JSONArray.parseArray(repayOrder.getStages(),Integer.class))  ;
			} ;
		} ;
		if (repayOrderPayoff.contains(planInfo.getStageNo())) result = 1; //结清还款
		if (repayOrderSingle.contains(planInfo.getStageNo())) result = 3; //单期还款
		return result ;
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
