package cn.caijiajia.feecalculator.service.adjust.order;

import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustOrderV1Req;
import cn.caijiajia.feecalculator.common.resp.adjust.order.PlanInfo;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Maps;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-12-01.
 */
@Service
public class AdjustOrderUpV1Service extends AdjustOrderV1Service {

    @Override
    void sort(List<AdjustOrderV1Req.OrderInfoV1> orderInfoV1s) {
        orderInfoV1s.sort(Collections.reverseOrder());
    }

    @Override
    DirectionEnum getDirectionEnum() {
        return DirectionEnum.UP;
    }

    @Override
    void validateParam(AdjustOrderV1Req adjustOrderV1Req) {
        Integer applyAmount = adjustOrderV1Req.getAmount();
        Integer adjustedAmount = adjustOrderV1Req.getOrderInfoV1Req().stream()
                .map(AdjustOrderV1Req.OrderInfoV1::getPlanInfo)
                .flatMap(Collection::stream)
                .mapToInt(plan -> Math.abs(plan.getAdjustDownTotalWarrantyFee() + plan.getAdjustDownTotalAmcFee() + plan.getAdjustDownTotalLateFee() + plan.getAdjustDownTotalInterest()
                        + plan.getAdjustDownTotalFee() + plan.getAdjustDownTotalEarlySettleFee())).sum();
        CjjClientPreconditions.checkArgument(applyAmount <= adjustedAmount, "调整金额不能大于已调减总金额！");
    }

    @Override
    List<AdjustOrderV1Req.PlanInfoV1> sortPlanInfoList(List<AdjustOrderV1Req.PlanInfoV1> planInfos) {
        return planInfos.stream()
                .sorted(Comparator.comparingInt(AdjustOrderV1Req.PlanInfoV1::getStageNo).reversed())
                .collect(Collectors.toList());
    }

    @Override
    List<ComponentsEnum> getComponents() {
        List<PlanAdjustComponentOrderV1> adjustComponentOrders = Lists.newArrayList();
        adjustComponentOrders.addAll(configs.getAdjustComponentOrders());
        return adjustComponentOrders.stream()
                .sorted(Comparator.comparingInt(PlanAdjustComponentOrderV1::getOrder).reversed())
                .map(PlanAdjustComponentOrderV1::getComponent)
                .collect(Collectors.toList());
    }

    @Override
    List<PlanInfo> adjustAndComponentsPriority(AdjustOrderContext context, List<AdjustOrderV1Req.PlanInfoV1> planInfoV1s, List<ComponentsEnum> components) {
        return adjustPlan(context, planInfoV1s, components);
    }

    @Override
    List<PlanInfo> adjustAndPlanPriority(AdjustOrderContext context, List<AdjustOrderV1Req.PlanInfoV1> planInfoV1s, List<ComponentsEnum> components) {
        return adjustPlan(context, planInfoV1s, components);
    }

    private List<PlanInfo> adjustPlan(AdjustOrderContext context, List<AdjustOrderV1Req.PlanInfoV1> planInfoV1s, List<ComponentsEnum> components){
        List<PlanInfo> planInfoList = Lists.newArrayList();
        Map<String, PlanInfo> map = Maps.newHashMap();
        //纵向调整，成分调整优先 分期第二
        for (ComponentsEnum component : components) {
            for (AdjustOrderV1Req.PlanInfoV1 plan : planInfoV1s) {
                if (map.containsKey(plan.getStagePlanNo())) {
                    PlanInfo planInfo = map.get(plan.getStagePlanNo());
                    adjustPlanUp(context, planInfo, plan, component);
                } else {
                    PlanInfo planInfo = newPlan(plan.getStagePlanNo());
                    adjustPlanUp(context, planInfo, plan, component);
                    planInfoList.add(planInfo);
                    map.put(plan.getStagePlanNo(), planInfo);
                }
            }
        }
        return planInfoList;
    }

    private void adjustPlanUp(AdjustOrderContext context,
                                PlanInfo planInfo,
                                AdjustOrderV1Req.PlanInfoV1 plan,
                                ComponentsEnum component) {
        Integer planLeftAmt = getComponentAmount(plan, component);
        int adjustAmt = context.getLeftAmount() + planLeftAmt < 0 ? context.getLeftAmount() : -planLeftAmt;
        if(adjustAmt > 0) {
            adjustPlan(context, planInfo, component, DirectionEnum.UP, adjustAmt);
        }
    }

    private Integer getComponentAmount(AdjustOrderV1Req.PlanInfoV1 plan, ComponentsEnum componentsEnum) {
        switch (componentsEnum) {
            case FEE:
                return plan.getAdjustDownTotalFee();
            case INTEREST:
                return plan.getAdjustDownTotalInterest();
            case LATE_FEE:
                return plan.getAdjustDownTotalLateFee();
            case WARRANTY_FEE:
                return plan.getAdjustDownTotalWarrantyFee();
            case EARLY_SETTLE_FEE:
                return ObjectUtils.defaultIfNull(plan.getAdjustDownTotalEarlySettleFee(), 0);
            case AMC_FEE:
                return ObjectUtils.defaultIfNull(plan.getAdjustDownTotalAmcFee(), 0);
            default:
                return 0;
        }
    }
}
