package cn.caijiajia.channelcore.difference.didi.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.*;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "ordersRepayPlan")
public class DidiRepayPlanConvert extends DidiGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        DidiRepayPlanRequest didiRepayPlanRequest = JSON.parseObject(obj.toString(), DidiRepayPlanRequest.class);
        ValidateUtil.validate(didiRepayPlanRequest);
        //根据授信id查询用户所有待还借据列表
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(didiRepayPlanRequest.getApplicationId(), channel);
        if (null == ua) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        List<LendOrder> lendOrderSuccess = lendBasicService.findAllByLendingOrderASC(ua.getUid(), channel);

        List<RepayPlanRequest> repayPlanRequests = new ArrayList<>();
        for (LendOrder lendOrder : lendOrderSuccess) {
            repayPlanRequests.add(RepayPlanRequest.builder()
                    .userId(lendOrder.getCuid())
                    .thirdOrderNo(lendOrder.getSerial())
                    .build());
        }
        return DidiPlanRequest.builder().repayPlanRequests(repayPlanRequests).build();
    }

    @Override
    public Response convertToDto(Object obj) {
        DidiPlanResponse response = (DidiPlanResponse) obj;
        DidiRepayPlanResponse didiResponse = DidiRepayPlanResponse.builder().build();
        List<DidiRepayPlanResponse.LoanOrder> loanOrderList = new ArrayList<>();
        for (RepayPlanResponse repayPlanResponse : response.getRepayPlanResponses()) {
            LendOrder lendOrder = (LendOrder) HttpReqContextLocal.get().getArguments().get("serviceDataOrder" + repayPlanResponse.getThirdOrderNo());
            OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceData" + lendOrder.getSerial());
            DidiRepayPlanResponse.LoanOrder loanOrder = convertLoanOrder(orderInfoResp, lendOrder);
            loanOrderList.add(loanOrder);
        }
        didiResponse.setLoanOrderList(loanOrderList);
        didiResponse.setTotalCount(loanOrderList.size());
        return didiResponse;
    }


    private DidiRepayPlanResponse.LoanOrder convertLoanOrder(OrderInfoResp orderInfoResp, LendOrder lendOrder) {

        DidiRepayPlanResponse.LoanOrder loanOrder = new DidiRepayPlanResponse.LoanOrder();
        loanOrder.setLoanOrderId(lendOrder.getSerial());
        loanOrder.setOverdueFlag("M0".equals(orderInfoResp.getExceedStatus()) ? 0 : 1);
        loanOrder.setTotalDuration(orderInfoResp.getPlans().size());
        loanOrder.setLoanOrderTime(DateUtil.convertStandardString(lendOrder.getCreatedAt()));
        loanOrder.setLoanIssueTime(DateUtil.convertStandardString(orderInfoResp.getLendTime()));
        loanOrder.setInterestType(2);
        loanOrder.setDailyInterestRate(Math.round(orderInfoResp.getAnnualFeeRate().multiply(new BigDecimal(10000)).divide(new BigDecimal(365),6, RoundingMode.HALF_UP).doubleValue()));
        loanOrder.setDailyPenaltyRate(Math.round(orderInfoResp.getInterestRate().multiply(new BigDecimal(1000000)).doubleValue()));
        loanOrder.setYearInterestRate(Math.round(orderInfoResp.getAnnualFeeRate().multiply(new BigDecimal(10000)).doubleValue()));
        loanOrder.setYearPenaltyRate(Math.round(orderInfoResp.getInterestRate().multiply(new BigDecimal(365 * 1000000)).doubleValue()));
        AmountInfo loanAmountInfo = new AmountInfo();
        loanOrder.setLoanAmountInfo(loanAmountInfo);
        AmountInfo needPayAmountInfo = new AmountInfo();
        loanOrder.setNeedPayAmountInfo(needPayAmountInfo);
        List<DidiRepayPlanResponse.RepayPlan> repayPlanList = new ArrayList<>();
        loanOrder.setRepayPlanList(repayPlanList);
        //遍历订单下的所有还款计划
        List<OrderPlanResp> plans = orderInfoResp.getPlans();
        for (int i = 0; i < plans.size(); i++) {
            OrderPlanResp plan = plans.get(i);
            DidiRepayPlanResponse.RepayPlan repayPlan = new DidiRepayPlanResponse.RepayPlan();
            repayPlan.setLoanOrderId(lendOrder.getSerial());
            repayPlan.setDurationNum(plan.getStageNo());
            repayPlan.setPlanBeginTime(plan.getStageNo() == 1 ? DateUtil.convertStandardString(orderInfoResp.getLendTime()) : DateUtil.convertStandardString(DateUtil.getDateAddN(orderInfoResp.getPlans().get(i - 1).getRepaymentDate(), 1)));
            repayPlan.setPlanEndTime(DateUtil.convert2Str(plan.getRepaymentDate(), DateUtil.STANDARD_DATE_FORMAT) + " 23:59:59");
            repayPlan.setClearFlag("PAY_OFF".equals(plan.getLendStatus()) ? 1 : 0);
            repayPlan.setOverdueFlag("M0".equals(plan.getExceedStatus()) ? 0 : 1);
            repayPlan.setRepayable(new Date().before(plan.getRepaymentDate()) ? 0 : 1);
            repayPlan.setOverdueDays(DateUtil.betweenNow(DateUtil.convert2Str(plan.getRepaymentDate(),DateUtil.STANDARD_DATE_FORMAT)));
            repayPlan.setNeedPayAmountInfo(
                    AmountInfo.builder()
                            .totalAmount(plan.getLeftAmount())
                            .principal(plan.getLeftPrincipal())
                            .interest(plan.getLeftFee())
                            .principalPenalty(plan.getLeftLateFee() + plan.getLeftInterest())
                            .guaranteeFee(plan.getLeftWarrantyFee())
                            .advanceClearFee(plan.getLeftPrepaymentFee())
                            .build()
            );
            loanAmountInfo.setPrincipal(loanAmountInfo.getPrincipal() + plan.getPrincipal());
            needPayAmountInfo.setTotalAmount(needPayAmountInfo.getTotalAmount() + plan.getLeftAmount());
            needPayAmountInfo.setPrincipal(needPayAmountInfo.getPrincipal() + plan.getLeftPrincipal());
            needPayAmountInfo.setInterest(needPayAmountInfo.getInterest() + plan.getLeftFee());
            needPayAmountInfo.setPrincipalPenalty(needPayAmountInfo.getPrincipalPenalty() + plan.getLeftLateFee() + plan.getLeftInterest());
            needPayAmountInfo.setGuaranteeFee(needPayAmountInfo.getGuaranteeFee() + plan.getLeftWarrantyFee());
            needPayAmountInfo.setAdvanceClearFee(needPayAmountInfo.getAdvanceClearFee() + plan.getLeftPrepaymentFee());
            repayPlanList.add(repayPlan);

        }
        return loanOrder;
    }


}
