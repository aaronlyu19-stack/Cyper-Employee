package cn.caijiajia.channelcore.difference.tckj.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepayPlanRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepayPlanResponse;
import cn.caijiajia.channelcore.difference.tckj.entity.vo.TckjRepayPlan;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.ExceedStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/4 16:30
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "repayPlan")
public class TckjRepayPlanConvert extends TckjGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        TckjRepayPlanRequest tckjLendQueryRequest = JSON
                .parseObject(obj.toString(), TckjRepayPlanRequest.class);
        ValidateUtil.validate(tckjLendQueryRequest);
        return RepayPlanRequest.builder()
                .thirdOrderNo(tckjLendQueryRequest.getOrderId().toString())
                .userId(tckjLendQueryRequest.getOpenId())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        RepayPlanResponse response = (RepayPlanResponse) obj;
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceData");
        LendOrder lendOrder = (LendOrder) HttpReqContextLocal.get().getArguments().get("serviceDataOrder");

        List<TckjRepayPlan> tckjRepayPlanList = Lists.newArrayList();
        Integer totalServiceFee = 0;
        Integer penalty = 0;
        Integer totalOverdue = 0;
        Integer totalAmount = 0;
        Integer totalPrincipal = 0;
        Integer totalInterest = 0;
        TckjRepayPlanResponse tckjRepayPlanResponse = new TckjRepayPlanResponse();
        for (OrderPlanResp planResponse : orderInfoResp.getPlans()) {
            TckjRepayPlan tckjRepayPlan = TckjRepayPlan.builder().build();
            Integer serviceFee = 0;
            Integer overdue = 0;
            tckjRepayPlan.setStatus(coverStatus(planResponse, orderInfoResp.getExceedStatus()));
            if (StagePlanStatus.PAY_OFF.name().equals(planResponse.getLendStatus())) {
                //实还
                tckjRepayPlan.setAmount(planResponse.getAmount() - planResponse.getLeftAmount());
                tckjRepayPlan.setPrincipal(planResponse.getPrincipal() - planResponse.getLeftPrincipal());
                tckjRepayPlan.setInterest(planResponse.getFee() - planResponse.getLeftFee());
                serviceFee = 0 < planResponse.getWarrantyFee() ?
                        planResponse.getWarrantyFee() - planResponse.getLeftWarrantyFee() : 0;
                overdue = 0 < planResponse.getInterest() ?
                        planResponse.getInterest() - planResponse.getLeftInterest() : 0;
            } else {
                //应还
                tckjRepayPlan.setAmount(planResponse.getLeftAmount());
                tckjRepayPlan.setPrincipal(planResponse.getLeftPrincipal());
                tckjRepayPlan.setInterest(planResponse.getLeftFee());
                serviceFee = planResponse.getLeftWarrantyFee();
                overdue = planResponse.getLeftInterest();
            }
            tckjRepayPlan.setPaidAmount(planResponse.getAmount() - planResponse.getLeftAmount());
            // 逾期费（罚息）
            tckjRepayPlan.setOverdue(overdue);
            JSONObject overdueFeeDetail = new JSONObject();
            overdueFeeDetail.put("罚息", overdue);
            tckjRepayPlan.setOverdueFeeName("罚息");
            tckjRepayPlan.setOverdueFeeDetail(overdueFeeDetail);
            // 服务费（担保费）
            tckjRepayPlan.setServiceFee(serviceFee);
            JSONObject serviceFeeDetail = new JSONObject();
            serviceFeeDetail.put("担保费", serviceFee);
            tckjRepayPlan.setServiceFeeName("担保费");
            tckjRepayPlan.setServiceFeeDetail(serviceFeeDetail);

            tckjRepayPlan.setRepayDate(planResponse.getRepaymentDate().getTime());
            tckjRepayPlan.setPeriodNo(planResponse.getStageNo());

            response.getRepayPlans().forEach(e -> {
                if (e.getPeriodNo().equals(planResponse.getStageNo())) {
                    tckjRepayPlan.setRemark(e.getRemark());
                }
            });
            tckjRepayPlan.setFinishTime(Objects.nonNull(planResponse.getRepaidAt()) ? planResponse.getRepaidAt().getTime() : null);
            tckjRepayPlan.setCanRepayTime(lendOrder.getUpdatedAt().getTime());
            tckjRepayPlan.setPayType(coverPayType(planResponse.getDeductType()));

            penalty += planResponse.getLeftPrepaymentFee();
            totalAmount += planResponse.getLeftAmount();
            totalPrincipal += planResponse.getLeftPrincipal();
            totalInterest += planResponse.getLeftFee();
            totalServiceFee += planResponse.getLeftWarrantyFee();
            totalOverdue += planResponse.getLeftInterest();

            tckjRepayPlanList.add(tckjRepayPlan);
        }


        tckjRepayPlanResponse.setTotalServiceFeeName("担保费");
        JSONObject totalServiceFeeDetail = new JSONObject();
        totalServiceFeeDetail.put("担保费", totalServiceFee);
        tckjRepayPlanResponse.setTotalServiceFeeDetail(totalServiceFeeDetail);

        tckjRepayPlanResponse.setTotalOverdueFeeName("罚息");
        JSONObject totalOverdueFeeDetail = new JSONObject();
        totalOverdueFeeDetail.put("罚息", totalOverdue);
        tckjRepayPlanResponse.setTotalOverdueFeeDetail(totalOverdueFeeDetail);

        tckjRepayPlanResponse.setTotalServiceFee(totalServiceFee);
        tckjRepayPlanResponse.setTotalOverdue(totalOverdue);
        tckjRepayPlanResponse.setCanAdvance(response.getCanPrepay());
        tckjRepayPlanResponse.setRepayPlanList(tckjRepayPlanList);
        tckjRepayPlanResponse.setPenalty(penalty);
        tckjRepayPlanResponse.setTotalAmount(totalAmount);
        tckjRepayPlanResponse.setTotalPrincipal(totalPrincipal);
        tckjRepayPlanResponse.setTotalInterest(totalInterest);

        return tckjRepayPlanResponse;
    }

    /**
     * 分期状态
     * 0：可还款，（用户可点击还款）
     * 1：待还款，（未到还款帐期，还款按钮置灰）
     * 2：逾期，（用户可点击还款）
     * 3：已结清
     * 4：逾期不可还（用户不能点击还款。当用户多期逾期时，用来限制按顺序还款）
     *
     * @param planResp
     * @param orderExceedStatus 订单逾期状态
     * @return
     */
    private Integer coverStatus(OrderPlanResp planResp, String orderExceedStatus) {
        // 已结清
        if (StagePlanStatus.PAY_OFF.name().equals(planResp.getLendStatus())) {
            return 3;
        }
        // 逾期
        if (!ExceedStatus.M0.name().equalsIgnoreCase(planResp.getExceedStatus())) {
            if (StringUtils.isNotBlank(orderExceedStatus) && orderExceedStatus.equals(planResp.getExceedStatus())) {
                return 2;
            }
            return 4;
        }
        // 当天到期
        if (DateUtil.currentDate().equals(DateUtil.formatDefault(planResp.getRepaymentDate(), null))) {
            return 0;
        }
        // 未到期
        return 1;

    }

    private Integer coverPayType(String payType) {
        if (StringUtils.isBlank(payType)) {
            return null;
        }
        DeductTypeEnum deductTypeEnum = DeductTypeEnum.valueOf(payType);
        switch (deductTypeEnum) {
            case MANUAL_REPAY:
                return 1;
            case AUTO_DEDUCT:
                return 2;
            default:
                return null;
        }
    }

}
