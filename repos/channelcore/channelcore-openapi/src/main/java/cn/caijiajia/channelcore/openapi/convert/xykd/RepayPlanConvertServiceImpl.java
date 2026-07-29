package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.CurrentBillHandlerService;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.xykd.OrderStatus;
import cn.caijiajia.channelcore.openapi.constant.xykd.PlanStatus;
import cn.caijiajia.channelcore.openapi.constant.xykd.RepayMode;
import cn.caijiajia.channelcore.openapi.constant.xykd.RepayType;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdRepayPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2023/6/14 14:58
 */
@Service("xykdRepayPlanConvertServiceImpl")
public class RepayPlanConvertServiceImpl extends BaseConvertService implements IConvertService {

    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private CurrentBillHandlerService currentBillHandlerService;

    @Override
    public String scene() {
        return RouteKey.REPAY_PLAN;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        RepayPlanResponse repayPlanResponse = (RepayPlanResponse) responseBody;
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceData");
        LendOrder lendOrder = (LendOrder) HttpReqContextLocal.get().getArguments().get("serviceDataOrder");
        List<XykdRepayPlanResponse.RepayPlanInfo> repayPlanInfos = Lists.newArrayList();

        List<OrderPlanResp> planRespList = orderInfoResp.getPlans().stream()
                .sorted(Comparator.comparing(OrderPlanResp::getStageNo))
                .collect(Collectors.toList());

        for (OrderPlanResp e : orderInfoResp.getPlans()) {
            RepayMode repayMode = convertRepayMode(orderInfoResp, e, planRespList);
            XykdRepayPlanResponse.RepayPlanInfo repayPlanInfo = XykdRepayPlanResponse.RepayPlanInfo.builder()
                    .termNo(e.getStageNo())
                    .termStatus(convertTermStatus(e))
                    .planRepayDate(DateUtil.convert2Str(e.getRepaymentDate(), DateUtil.NYR))
                    .planRepayAmount(e.getAmount().longValue())
                    .planRepayPrincipal(e.getPrincipal().longValue())
                    .planRepayInterest(e.getFee().longValue())
                    .planRepayServiceFee(0L)
                    .planRepayOverdueInterest(e.getInterest().longValue())
                    .planRepayGuaranteeFee(e.getWarrantyFee().longValue())
                    .planRepayLateFee(e.getLateFee().longValue())
                    .planViolateFee(e.getPrepaymentFee().longValue())
                    .planRepayOtherFeeTotal(0L)
                    .planRepayAmcServiceFee(e.getAmcFee().longValue())
                    .planRepayAmcPenaltyFee(0L)
                    .paidTime(Objects.nonNull(e.getRepaidAt()) ? (int) (e.getRepaidAt().getTime() / 1000) : null)
                    .paidAmount((long) (e.getAmount() - e.getLeftAmount()))
                    .paidPrincipal((long) (e.getPrincipal() - e.getLeftPrincipal()))
                    .paidInterest((long) (e.getFee() - e.getLeftFee()))
                    .paidServiceFee(0L)
                    .paidOverdueInterest((long) (e.getInterest() - e.getLeftInterest()))
                    .paidGuaranteeFee((long) (e.getWarrantyFee() - e.getLeftWarrantyFee()))
                    .paidLateFee((long) (e.getLateFee() - e.getLeftLateFee()))
                    .paidViolateFee((long) (e.getPrepaymentFee() - e.getLeftPrepaymentFee()))
                    .paidOtherFeeTotal(0L)
                    .paidAmcServiceFee(e.getPaidAmcFee().longValue())
                    .paidAmcPenaltyFee(0L)
                    .reduceFee(0L)
                    .violateFee(e.getPrepaymentFee().longValue())
                    .repayType(convertRepayType(e))
                    .repayMode(Objects.nonNull(repayMode) ? repayMode.name() : null)
                    .exceedDays(countExceedDays(e))
                    .isOverdue("M0".equals(e.getExceedStatus()) ? 0 : 1)
                    .isPreRepay(RepayMode.S.equals(repayMode) || RepayMode.A.equals(repayMode) ? 1 : 0)
                    .payableAmount(e.getLeftAmount().longValue())
                    .payablePrincipal(e.getLeftPrincipal().longValue())
                    .payableInterest(e.getLeftFee().longValue())
                    .payableServiceFee(0L)
                    .payableOverdueInterest(e.getLeftInterest().longValue())
                    .payableGuaranteeFee(e.getLeftWarrantyFee().longValue())
                    .payableLateFee(e.getLeftLateFee().longValue())
                    .payableViolateFee(e.getLeftPrepaymentFee().longValue())
                    .payableOtherFeeTotal(0L)
                    .payableAmcServiceFee(e.getLeftAmcFee().longValue())
                    .payableAmcPenaltyFee(0L)
                    .amcReduceFee(0L)
                    .build();

            repayPlanInfos.add(repayPlanInfo);
        }

        Date currentDate = new Date();
        List<OrderPlanResp> orderPlanRespList = orderInfoResp.getPlans().stream()
                .filter(e -> currentDate.after(e.getRepaymentDate()))
                .sorted(Comparator.comparing(OrderPlanResp::getStageNo))
                .collect(Collectors.toList());

        OrderPlanResp currentPlanResp = CollectionUtils.isNotEmpty(orderPlanRespList) ?
                orderPlanRespList.get(orderPlanRespList.size() - 1) : orderInfoResp.getPlans().get(0);

        XykdRepayPlanResponse xykdRepayPlanResponse = XykdRepayPlanResponse.builder()
                .loanAmount(lendOrder.getAmount().intValue())
                .termNum(orderInfoResp.getTotalStage())
                .currentPeriod(currentPlanResp.getStageNo())
                .isCanRepay(currentBillHandlerService.canRepay(currentDate, currentPlanResp, lendOrder.getChannel()))
                .isCanAdvanceRepay(0 == repayPlanResponse.getCanPrepay() ? 1 : 0)
                .repayPlanInfos(repayPlanInfos)
                .build();
        convertOrderStatus(xykdRepayPlanResponse, orderInfoResp);
        return super.success(xykdRepayPlanResponse);
    }

    private Integer countExceedDays(OrderPlanResp planResp) {
        StagePlanStatus stagePlanStatus = StagePlanStatus.valueOf(planResp.getLendStatus());
        int diffDays;
        if (StagePlanStatus.PAY_OFF.equals(stagePlanStatus)) {
            diffDays = DateUtil.getDiffDays(planResp.getRepaymentDate(), planResp.getRepaidAt());
        } else {
            diffDays = DateUtil.getDiffDays(planResp.getRepaymentDate(), new Date());
        }
        return Math.max(diffDays, 0);
    }

    private RepayMode convertRepayMode(OrderInfoResp orderInfoResp, OrderPlanResp planResp, List<OrderPlanResp> planRespList) {
        StageOrderStatus stageOrderStatus = StageOrderStatus.valueOf(orderInfoResp.getLendStatus());
        StagePlanStatus stagePlanStatus = StagePlanStatus.valueOf(planResp.getLendStatus());
        if (StagePlanStatus.PAY_OFF.equals(stagePlanStatus)) {
            DeductTypeEnum deductTypeEnum = DeductTypeEnum.valueOf(planResp.getDeductType());
            if (!DeductTypeEnum.AUTO_DEDUCT.equals(deductTypeEnum) && !DeductTypeEnum.MANUAL_REPAY.equals(deductTypeEnum)) {
                return RepayMode.O;
            }
            if (planResp.getRepaidAt().after(DateUtil.getDateAddN(planResp.getRepaymentDate(), 1))) {
                return RepayMode.E;
            }
            if (StageOrderStatus.PAY_OFF.equals(stageOrderStatus)) {
                if (planResp.getStageNo().equals(orderInfoResp.getTotalStage())) {
                    OrderPlanResp prePlanResp = planRespList.get(planRespList.size() - 2);
                    if (planResp.getRepaidAt().before(prePlanResp.getRepaymentDate())) {
                        return RepayMode.S;
                    } else {
                        if (planResp.getRepaidAt().before(planResp.getRepaymentDate())) {
                            return RepayMode.A;
                        } else {
                            return RepayMode.N;
                        }
                    }
                } else {
                    OrderPlanResp lastPlanResp = planRespList.get(planRespList.size() - 1);
                    if (planResp.getRepaidAt().equals(lastPlanResp.getRepaidAt())) {
                        return RepayMode.S;
                    } else {
                        if (planResp.getRepaidAt().before(planResp.getRepaymentDate())) {
                            return RepayMode.A;
                        } else if (planResp.getRepaidAt().after(DateUtil.getDateAddN(planResp.getRepaymentDate(), 1))) {
                            return RepayMode.E;
                        } else {
                            return RepayMode.N;
                        }
                    }
                }
            } else {
                if (planResp.getRepaidAt().before(planResp.getRepaymentDate())) {
                    return RepayMode.A;
                } else if (planResp.getRepaidAt().after(DateUtil.getDateAddN(planResp.getRepaymentDate(), 1))) {
                    return RepayMode.E;
                } else {
                    return RepayMode.N;
                }
            }
        } else {
            if (planResp.getAmount() > planResp.getLeftAmount()) {
                return RepayMode.P;
            }
        }
        return null;
    }

    private Integer convertRepayType(OrderPlanResp planResp) {
        if (StringUtils.isBlank(planResp.getDeductType())) {
            return null;
        }
        DeductTypeEnum deductTypeEnum = DeductTypeEnum.valueOf(planResp.getDeductType());
        switch (deductTypeEnum) {
            case AUTO_DEDUCT:
                return RepayType.AUTO_DEDUCT.getCode();
            case MANUAL_REPAY:
                return RepayType.MANUAL_REPAY.getCode();
            default:
                return RepayType.OFFLINE_REPAY.getCode();
        }
    }

    private String convertTermStatus(OrderPlanResp planResp) {
        StagePlanStatus stagePlanStatus = StagePlanStatus.valueOf(planResp.getLendStatus());
        switch (stagePlanStatus) {
            case PAY_OFF:
                return PlanStatus.PAYOFF.name();
            case THIRD_PAYING:
                return PlanStatus.PROCESSING.name();
            default:
                if (!"M0".equals(planResp.getExceedStatus())) {
                    return PlanStatus.OVERDUE.name();
                } else {
                    if (planResp.getLeftAmount() < planResp.getAmount()) {
                        return PlanStatus.PART_PAID.name();
                    } else {
                        return PlanStatus.PAYING.name();
                    }
                }
        }
    }

    private void convertOrderStatus(XykdRepayPlanResponse xykdRepayPlanResponse, OrderInfoResp orderInfoResp) {
        StageOrderStatus stageOrderStatus = StageOrderStatus.valueOf(orderInfoResp.getLendStatus());
        switch (stageOrderStatus) {
            case PAY_OFF:
                xykdRepayPlanResponse.setStatus(OrderStatus.PAYOFF.name());
                xykdRepayPlanResponse.setPayoffTime((int) (orderInfoResp.getSettleDate().getTime() / 1000));
                break;
            case EXCEED:
                xykdRepayPlanResponse.setStatus(OrderStatus.OVERDUE.name());
                break;
            default:
                xykdRepayPlanResponse.setStatus(OrderStatus.PAYING.name());
                break;
        }
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }
}
