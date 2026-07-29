package cn.caijiajia.feecalculator.service.v3.methord;

import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.common.v3.bo.StagePlanBo;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.ComponentsAdjustService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.RepayTrialFactory;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2020-12-07 10:34
 */
@Service
@Deprecated
public class EarlySettleFactory {

    @Autowired
    private RepayTrialFactory repayTrialFactory;


    public List<OrderBo> earlySettleTrial(List<OrderBo> orderBoList, Date repayDate, int repayAmount, boolean isBill) {
        orderBoList.forEach(orderBo -> orderBo.setEarlySettleType(EarlySettleTypeEnum.NOT_EARLY_SETTLE));

        List<OrderBo> duplicateOrderList = BeanCopyUtil.listDepthCopy(orderBoList, OrderBo.class);
        //对订单聚合
        Map<String, OrderBo> gatherOrderMap = Maps.newHashMap();
        duplicateOrderList.forEach(orderBo -> {
            if (gatherOrderMap.containsKey(orderBo.getOrderNo())) {
                OrderBo order = gatherOrderMap.get(orderBo.getOrderNo());
                order.getRepayStagePlanList().addAll(orderBo.getRepayStagePlanList());
            } else {
                gatherOrderMap.put(orderBo.getOrderNo(), orderBo);
            }
        });

        //提前结清的分期
        List<String> earlySettleOrderNo = Lists.newArrayList();

        for (OrderBo orderBo : gatherOrderMap.values()) {
            //TODO 成分调整
            ComponentsAdjustService componentsAdjustService = repayTrialFactory.getComponentsAdjustMethod(orderBo);
            orderBo = componentsAdjustService.doComponentsAdjust(orderBo,repayAmount,repayDate,isBill,earlySettleOrderNo);
            repayAmount -= orderBo.getNeedRepayAmount();
        }

        if (CollectionUtils.isNotEmpty(earlySettleOrderNo)) {
            List<String> processedOrderNo = Lists.newArrayList();
            List<OrderBo> needRemoveOrder = Lists.newArrayList();

            orderBoList.forEach(orderBo -> {
                if (processedOrderNo.contains(orderBo.getOrderNo())) {
                    needRemoveOrder.add(orderBo);
                } else if (earlySettleOrderNo.contains(orderBo.getOrderNo())) {
                    OrderBo earlySettleOrder = gatherOrderMap.get(orderBo.getOrderNo());
                    orderBo.setRepayStagePlanList(earlySettleOrder.getRepayStagePlanList());
                    orderBo.setEarlySettleType(earlySettleOrder.getEarlySettleType());
                    if(CollectionUtils.isNotEmpty(earlySettleOrder.getBankRepayPlans())) {
                        orderBo.setBankRepayPlans(earlySettleOrder.getBankRepayPlans());
                    }
                    processedOrderNo.add(orderBo.getOrderNo());
                }
            });

            if (CollectionUtils.isNotEmpty(needRemoveOrder)) {
                orderBoList.removeAll(needRemoveOrder);
            }
        }

        return orderBoList.stream()
                .sorted(Comparator.comparing(orderBo -> {
                    if (orderBo.getEarlySettleType() == EarlySettleTypeEnum.PRINCIPAL_AND_FEE_EARLY_SETTLE
                            || orderBo.getEarlySettleType() == EarlySettleTypeEnum.ALL_EARLY_SETTLE) {
                        return 0;
                    } else {
                        return 1;
                    }
                }))
                .collect(Collectors.toList());

    }


    public static Boolean isEarlySettleOrder(OrderBo orderBo, Date repayDate) {
        //原始分期已按分期号从小到大排序
        List<StagePlanBo> originalStagePlanList = orderBo.getOriginalStagePlanList();
        //最后一期
        StagePlanBo lastPlan = originalStagePlanList.get(orderBo.getTotalStage() - 1);

        //还款日期在最后一期还款日之后
        if (!lastPlan.getRepaymentDate().after(repayDate)) {
            return false;
        }

        //还款的分期
        List<Integer> repayStageNos = orderBo.getRepayStagePlanList()
                .stream()
                .map(StagePlanBo::getStageNo)
                .collect(Collectors.toList());

        //未包含最后一期
        if (!repayStageNos.contains(lastPlan.getStageNo())) {
            return false;
        }

        List<StagePlanBo> exceedRepayPlan = originalStagePlanList.stream()
                .filter(stagePlanBo -> repayStageNos.contains(stagePlanBo.getStageNo()) && stagePlanBo.getRepaymentDate().before(repayDate))
                .collect(Collectors.toList());
        //还款分期有逾期
        if (CollectionUtils.isNotEmpty(exceedRepayPlan)) {
            return false;
        }

        //本次还款分期外还有未结清的分期
        /*List<StagePlanBo> notRepayAndPayOffPlan = originalStagePlanList.stream()
                .filter(stagePlanBo -> !repayStageNos.contains(stagePlanBo.getStageNo()))
                .filter(stagePlanBo -> stagePlanBo.getComponentAmountMap().values().stream().mapToInt(ComponentAmount::getLeftAmount).sum() > 0)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(notRepayAndPayOffPlan)) {
            return false;
        }*/

        //有提前结清手续费的分期
        List<StagePlanBo> earlySettlePlan = orderBo.getRepayStagePlanList()
                .stream()
                .filter(stagePlanBo -> stagePlanBo.getComponentAmountMap().get(ComponentsEnum.EARLY_SETTLE_FEE).getAmount() > 0)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(earlySettlePlan)) {
            return false;
        }

        return true;
    }

}
