package cn.caijiajia.channelcore.difference.zhx.handle;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Resource;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay.ZhxRepayPlansReponse;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay.ZhxRepayPlansReponse.ZhxDebtDetail;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay.ZhxRepayPlansReponse.ZhxPlanDetail;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay.ZhxRepayPlansRequest;
import cn.caijiajia.channelcore.difference.zhx.util.BigDecimalUtil;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.utils.PriceFormatUtils;

@RestFulHandler(name = "zhxRepayPlans", describe = "【接口】批量查询还款计划")
public class ZhxRepayPlansHandlerService extends AbsRestFulHandlerService<ZhxRepayPlansRequest, ZhxRepayPlansReponse>{
	@Resource
    private ILendBasicService lendBasicService;
	@Resource
    private IRepayPlanService repayPlanService;
	@Resource
    private IUserService userService;
	
	public static final String TEMPLATE_REPAY_DETAIL_REMARK_FULL_OVERDUE = "含本金%s元，手续费%s元，罚息&滞纳金%s元";
    public static final String TEMPLATE_REPAY_DETAIL_REMARK_FULL = "含本金%s元，手续费%s元";
    public static final String TEMPLATE_REPAY_DETAIL_REMARK_PAYOFF = "当期已还清，已还款%s元";
	
	
	@Override
	public void verifyParameter(ZhxRepayPlansRequest var1) throws BizException {
		
	}

	@Override
	public ZhxRepayPlansReponse handle(ZhxRepayPlansRequest request) throws ServiceException {
		List<String> loanRefNo = request.getLoanRefNoList();
		List<OrderInfoResp> loans = new ArrayList<OrderInfoResp>();
		for (String loan : loanRefNo) {
			LendOrder lendOrder = lendBasicService
					.queryBySerialAndChannel(loan, HttpReqContextLocal.getChannel());
			if (lendOrder == null)  {
				logger.error("订单号不存在,请检查请求参数 {}",loan);
				continue;
			}
			if ( !(LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus()) ||
	                LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus()) ||
	                LendOrderStatusEnum.EXCEED.name().equals(lendOrder.getLoanStatus())) ) {
				logger.info("订单状态正确，继续查询还款计划，订单号：{}", lendOrder.getOrderNo());
				continue;
			}
			//调用公共还款计划逻辑
	        OrderInfoResp orderInfoResp = null;
	        try {
	            RepayPlanReq req = RepayPlanReq.builder().serial(loan)
	            		.channel(HttpReqContextLocal.getChannel()).build();
	            orderInfoResp = repayPlanService.getRepayPlan(req);
	            //////赋值
	            orderInfoResp.setLendCardId(lendOrder.getBankCardNo());
	            orderInfoResp.setCusOrderNo(lendOrder.getSerial());// 替换成三方借据号
	            loans.add(orderInfoResp);
	        } catch (ServiceException e) {
	            logger.warn("还款计划获取失败", e);
	            throw e;
	        } catch (Exception e) {
	            logger.warn("还款计划获取失败", e);
	            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getMsg());
	        }
		}
		 //将公共service响应放入threadLocal方便convert层取值
        HttpReqContextLocal.get().getArguments().put("serviceData", loans);
		return convertToDto(loans);
	}

	@Override
	public Object convertToDo(Request var1) {
		return null;
	}

	@SuppressWarnings("unchecked")
	@Override
	public ZhxRepayPlansReponse convertToDto(Object var1) {
		List<OrderInfoResp> loans = (List<OrderInfoResp>)var1;
		String cuid = null;
		String defaultRepayCard = null;
		if (!loans.isEmpty()) {
			UserInfo userInf = userService
					.queryByUidAndChannel(loans.get(0).getUid(),HttpReqContextLocal.getChannel());
			cuid = userInf.getCuid();
			defaultRepayCard = userInf.getDefaultRepayCard();
		}
		List<ZhxDebtDetail> debtDetail = new ArrayList<ZhxRepayPlansReponse.ZhxDebtDetail>();
		for (OrderInfoResp loan : loans) {
            List<ZhxPlanDetail> planDetail = new ArrayList<ZhxPlanDetail>();
			List<OrderPlanResp> plans = loan.getPlans();
			for (OrderPlanResp plan : plans) {
				convertPlan(planDetail, plan);
			}
			convertDebt(cuid, defaultRepayCard, debtDetail, loan, planDetail);
		}	
		return ZhxRepayPlansReponse.ZhxRepayPlansReponse().debtDetail(debtDetail)
				.build();
	}
	
	private void convertDebt(String cuid, String defaultRepayCard, List<ZhxDebtDetail> debtDetail, OrderInfoResp loan,
			List<ZhxPlanDetail> planDetail) {
		debtDetail.add(ZhxDebtDetail.builder()
				.userId(cuid)
				.thirdOrderNo(loan.getCusOrderNo())
				.cardNo(defaultRepayCard)
				.totalStage(loan.getTotalStage())
				.overDueDays(loan.getExceedDay())
				.lendStatus(loan.getLendStatus())
				.exceedStatus(loan.getExceedStatus())
				.orderNo(loan.getOrderNo())
				.orderAmount(loan.getTotalAmount())
				.orderPrincipal(loan.getPrincipal())
				.orderFee(loan.getTotalFee())
				.orderWarrantyFee(loan.getTotalGuaranteeFee())
				.orderInterest(loan.getTotalInterest())
				.orderLateFee(loan.getTotalLateFee())
				.startDate(loan.getStartDate().getTime())
				.lendTime(loan.getLendTime().getTime())
				//.orderPrepaymentFee(null) 分期明细可以计算
				
				.annualFeeRate(BigDecimalUtil.formtStr(loan.getAnnualFeeRate(), "0.00", RoundingMode.DOWN))
				.bank(loan.getBank())
				.assetId(loan.getAssetId())
				.lendCardNo(loan.getLendCardId())
				.feeRate(BigDecimalUtil.formtStr(loan.getFeeRate(), "0.00000000", RoundingMode.DOWN))
				.interestRate(BigDecimalUtil.formtStr(loan.getInterestRate(), "0.00000000", RoundingMode.DOWN))
				.orderLeftAmount(loan.getLeftAmount())
				.orderLeftPrincipal(loan.getLeftPrincipal())
				.orderLeftFee(loan.getLeftFee())
				.orderLeftWarrantyFee(loan.getLeftWarrantyFee())
				.orderLeftInterest(loan.getLeftInterest())
				.orderLeftLateFee(loan.getLeftLateFee())
				.orderLeftPrepaymentFee(loan.getLeftPrepaymentFee())
				.repayPlans(planDetail)
				.build());
	}

	private void convertPlan(List<ZhxPlanDetail> planDetail, OrderPlanResp plan) {
		planDetail.add(ZhxPlanDetail.builder()
				.periodNo(plan.getStageNo())
				.startTime(plan.getStartDate().getTime())
				.payOffTime("PAY_OFF".equals(plan.getLendStatus())?plan.getRepaidAt().getTime():null)
				.amount(plan.getAmount())
				.principal(plan.getPrincipal())
				.fee(plan.getFee())
				.warrantyFee(plan.getWarrantyFee())
				.interest(plan.getInterest())
				.lateFee(plan.getLateFee())
				.prepaymentFee(plan.getPrepaymentFee())
				.dueTime(plan.getRepaymentDate().getTime())
				.actAmount(plan.getAmount() - plan.getPaidAmount())
				.actPrincipal(plan.getPrincipal() - plan.getPaidPrincipal())
				.actFee(plan.getFee() - plan.getPaidFee())
				.actWarrantyFee(plan.getWarrantyFee() - plan.getPaidWarrantyFee())
				.actInterest(plan.getInterest() - plan.getPaidInterest())
				.actLateFee(plan.getLateFee() - plan.getPaidLateFee())
				.actPrepaymentFee(plan.getPrepaymentFee() - plan.getPaidPrepaymentFee())
				.billStatus(plan.getLendStatus())
				.deductType(plan.getDeductType())
				.remark(getPlanRemark(plan))
				.couponFeeDownAmount(plan.getCouponFeeDownAmount())
				.couponWarrantyFeeDownAmount(plan.getCouponWarrantyFeeDownAmount())
				.exceedStatus(plan.getExceedStatus())
				.lendStatus(plan.getLendStatus())
				.overDueDays(plan.getOverDueDays())
				.leftAmount(plan.getLeftAmount())
				.leftPrincipal(plan.getLeftPrincipal())
				.leftFee(plan.getLeftFee())
				.leftWarrantyFee(plan.getLeftWarrantyFee())
				.leftInterest(plan.getLeftInterest())
				.leftLateFee(plan.getLeftLateFee())
				.leftPrepaymentFee(plan.getLeftPrepaymentFee())
				.leftCompoundInterest(plan.getLeftCompoundInterest())
				.paidAmount(plan.getPaidAmount())
				.paidPrincipal(plan.getPaidPrincipal())
				.paidFee(plan.getPaidFee())
				.paidWarrantyFee(plan.getPaidWarrantyFee())
				.paidInterest(plan.getPaidInterest())
				.paidLateFee(plan.getPaidLateFee())
				.paidPrepaymentFee(plan.getPaidPrepaymentFee())
				.paidCompoundInterest(plan.getPaidCompoundInterest())
				.workOrderFeeDownAmount(plan.getWorkOrderFeeDownAmount())
				.workOrderWarrantyFeeDownAmount(plan.getWorkOrderWarrantyFeeDownAmount())
				.workOrderInterestDownAmount(plan.getWorkOrderInterestDownAmount())
				.workOrderLateFeeDownAmount(plan.getWorkOrderLateFeeDownAmount())
				.repaidAt(plan.getRepaidAt() != null? plan.getRepaidAt().getTime():null)
				.build());
	}
	
	 private String getPlanRemark(OrderPlanResp orderPlanResp) {
	        if ("PAY_OFF".equals(orderPlanResp.getLendStatus())) {
	            return String.format(TEMPLATE_REPAY_DETAIL_REMARK_PAYOFF,
	                    PriceFormatUtils.getStringFormatValue(orderPlanResp.getAmount(), true));
	        }
	        Integer overDueFee = orderPlanResp.getLeftInterest() + orderPlanResp.getLeftLateFee();
	        if (overDueFee == 0) {
	            return String.format(TEMPLATE_REPAY_DETAIL_REMARK_FULL,
	                    PriceFormatUtils.getStringFormatValue(orderPlanResp.getPrincipal(), true),
	                    PriceFormatUtils.getStringFormatValue(orderPlanResp.getLeftFee() + orderPlanResp.getLeftPrepaymentFee() + orderPlanResp.getLeftWarrantyFee(), true));
	        } else {
	        	return String.format(TEMPLATE_REPAY_DETAIL_REMARK_FULL_OVERDUE,
	                    PriceFormatUtils.getStringFormatValue(orderPlanResp.getPrincipal(), true),
	                    PriceFormatUtils.getStringFormatValue(orderPlanResp.getLeftFee() + orderPlanResp.getLeftPrepaymentFee() + orderPlanResp.getLeftWarrantyFee(), true),
	                    PriceFormatUtils.getStringFormatValue(overDueFee, true));
	        }
	    }

}
