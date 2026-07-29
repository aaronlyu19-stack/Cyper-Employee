package cn.caijiajia.feecalculator.service.adjust.order;

import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustOrderV1Req;
import cn.caijiajia.feecalculator.common.resp.adjust.order.PlanInfo;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-12-01.
 */
@Service
public class AdjustOrderDownV1Service extends AdjustOrderV1Service{

    @Override
    void sort(List<AdjustOrderV1Req.OrderInfoV1> orderInfoV1s) {
        Collections.sort(orderInfoV1s);
    }

    @Override
    DirectionEnum getDirectionEnum() {
        return DirectionEnum.DOWN;
    }

    @Override
    void validateParam(AdjustOrderV1Req adjustOrderV1Req) {
        long emptySize = adjustOrderV1Req.getOrderInfoV1Req().stream()
                .map(AdjustOrderV1Req.OrderInfoV1::getPlanInfo)
                .flatMap(Collection::stream)
                .filter(plan->{
                   return CollectionUtils.isEmpty(plan.getPlanAdjustComponentV1s());
                }).count();
        CjjClientPreconditions.checkArgument(emptySize == 0, "分期成分调整比例不能为空");
    }

    @Override
    List<ComponentsEnum> getComponents() {
        List<PlanAdjustComponentOrderV1> adjustComponentOrders = Lists.newArrayList();
        adjustComponentOrders.addAll(configs.getAdjustComponentOrders());
        Collections.sort(adjustComponentOrders);
        return adjustComponentOrders.stream().map(PlanAdjustComponentOrderV1::getComponent).collect(Collectors.toList());
    }

    @Override
    List<PlanInfo> adjustAndComponentsPriority(AdjustOrderContext context, List<AdjustOrderV1Req.PlanInfoV1> planInfoV1s, List<ComponentsEnum> components) {
        List<PlanInfo> planInfoList = Lists.newArrayList();
        Map<String, PlanInfo> map = Maps.newHashMap();
        //横向调整，分期调整优先 成分第二
        for (AdjustOrderV1Req.PlanInfoV1 plan : planInfoV1s) {
            for (ComponentsEnum component : components) {
                if (map.containsKey(plan.getStagePlanNo())) {
                    PlanInfo planInfo = map.get(plan.getStagePlanNo());
                    adjustPlanDown(context, planInfo, plan, component);
                } else {
                    PlanInfo planInfo = newPlan(plan.getStagePlanNo());
                    adjustPlanDown(context, planInfo, plan, component);
                    planInfoList.add(planInfo);
                    map.put(plan.getStagePlanNo(), planInfo);
                }
            }
        }
        return planInfoList;
    }

    @Override
    List<PlanInfo> adjustAndPlanPriority(AdjustOrderContext context, List<AdjustOrderV1Req.PlanInfoV1> planInfoV1s, List<ComponentsEnum> components) {
        List<PlanInfo> planInfoList = Lists.newArrayList();
        Map<String, PlanInfo> map = Maps.newHashMap();
        //纵向调整，成分调整优先 分期第二
        for (ComponentsEnum component : components) {
            for (AdjustOrderV1Req.PlanInfoV1 plan : planInfoV1s) {
                if (map.containsKey(plan.getStagePlanNo())) {
                    PlanInfo planInfo = map.get(plan.getStagePlanNo());
                    adjustPlanDown(context, planInfo, plan, component);
                } else {
                    PlanInfo planInfo = newPlan(plan.getStagePlanNo());
                    adjustPlanDown(context, planInfo, plan, component);
                    planInfoList.add(planInfo);
                    map.put(plan.getStagePlanNo(), planInfo);
                }
            }
        }
        return planInfoList;
    }

    private void adjustPlanDown(AdjustOrderContext context,
                               PlanInfo planInfo,
                               AdjustOrderV1Req.PlanInfoV1 plan,
                               ComponentsEnum component) {
        Map<ComponentsEnum, AdjustOrderV1Req.PlanAdjustComponentV1> map = plan.planAdjustComponentMap();
        if (!map.containsKey(component)) {
            return;
        }
        Integer planLeftAmt = getComponentAmount(plan, component);
        int adjustAmt = computeAdjustAmt(planLeftAmt, map.get(component).getPercent(), context.getLeftAmount());
        if(adjustAmt > 0) {
            adjustPlan(context, planInfo, component, DirectionEnum.DOWN, adjustAmt);
        }
    }

    public int computeAdjustAmt(int leftAmt, int percent, int totalAdjustLeftAmt) {
        //调整金额向上取整数
        int adj = BigDecimal.valueOf(leftAmt * percent).divide(BigDecimal.valueOf(100), 0, RoundingMode.CEILING).intValue();
        //调整计算金额 和 总剩余调整金额取小
        return Math.max(Math.min(totalAdjustLeftAmt, adj), 0);
    }

    private Integer getComponentAmount(AdjustOrderV1Req.PlanInfoV1 plan, ComponentsEnum componentsEnum) {
        switch (componentsEnum) {
            case FEE:
                return plan.getFee();
            case INTEREST:
                return plan.getInterest();
            case LATE_FEE:
                return plan.getLateFee();
            case WARRANTY_FEE:
                return plan.getWarrantyFee();
            case EARLY_SETTLE_FEE:
                return ObjectUtils.defaultIfNull(plan.getEarlySettleFee(), 0);
            case AMC_FEE:
                return ObjectUtils.defaultIfNull(plan.getAmcFee(), 0);
            default:
                return 0;
        }
    }
}
