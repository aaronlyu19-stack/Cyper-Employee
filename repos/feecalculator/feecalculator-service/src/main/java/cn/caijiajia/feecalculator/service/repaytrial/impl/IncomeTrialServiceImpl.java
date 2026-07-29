package cn.caijiajia.feecalculator.service.repaytrial.impl;

import cn.caijiajia.feecalculator.common.bo.*;
import cn.caijiajia.feecalculator.common.req.repay.IncomeTrialByDeduct;
import cn.caijiajia.feecalculator.common.req.repay.IncomeTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialPlan;
import cn.caijiajia.feecalculator.common.resp.repay.*;
import cn.caijiajia.feecalculator.service.repaytrial.EarlySettleCalculatorMethodFactory;
import cn.caijiajia.feecalculator.service.repaytrial.IncomeTrialService;
import cn.caijiajia.feecalculator.service.repaytrial.RepayTrialService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2020-05-08 13:55
 */
@Service
public class IncomeTrialServiceImpl implements IncomeTrialService {

    @Autowired
    private EarlySettleCalculatorMethodFactory earlySettleCalculatorMethodFactory;

    /**
     * 算费计算
     */
    @Override
    public List<IncomeDetailByDeduct> incomeTrial(IncomeTrialReq incomeTrialReq, Map<String, RepayTrialOrder> originalOrderMap) {
        //bo转换
        List<RepayTrialOrderBo> repayTrialOrders = RepayTrialService.transformBo(incomeTrialReq.getRepayStageOrders(), incomeTrialReq.getIsBill());

        Map<String, RepayTrialPlan> originalPlanMap = getOriginalRepayTrialPlanMap(incomeTrialReq.getRepayStageOrders());

        List<IncomeTrialByDeduct> deductList = getIncomeTrialByDeducts(incomeTrialReq);

        int repayAmount = deductList.stream().mapToInt(IncomeTrialByDeduct::getRepayAmount).sum();
        //计算优惠券使用逻辑
        int couponDownAmount = RepayTrialService.couponTrialResult(repayTrialOrders, incomeTrialReq.getCoupon(), false);
        //优惠券减免金额同时减少原始分期金额
        RepayTrialService.reduceOriginalPlanAmount(repayTrialOrders, originalOrderMap);
        //提前结清逻辑
        List<RepayTrialOrderBo> earlySettleTrialOrders = earlySettleCalculatorMethodFactory.earlySettleTrialResult(incomeTrialReq.getIsBill(), false, repayAmount, incomeTrialReq.getRepayDate(), repayTrialOrders, incomeTrialReq.getRepayStageOrders());

        //入账金额分配
        List<IncomeDetailByDeduct> incomeDetailByDeducts = Lists.newArrayList();
        //本次还款未还的成分
        List<ComponentsEnum> allComponentsEnums = getNotRepayComponentsEnums(deductList);

        deductList.forEach(incomeTrialByDeduct -> {
            IncomeDetailByDeduct detail = incomeDistribution(incomeTrialByDeduct, earlySettleTrialOrders, originalPlanMap, originalOrderMap, allComponentsEnums);
            incomeDetailByDeducts.add(detail);
        });
        return incomeDetailByDeducts;
    }


    private List<ComponentsEnum> getNotRepayComponentsEnums(List<IncomeTrialByDeduct> deductList) {
        List<ComponentsEnum> allComponentsEnums = RepayTrialService.getIncomeComponentsOrder(null);

        deductList.forEach(incomeTrialByDeduct -> {
            if(CollectionUtils.isNotEmpty(incomeTrialByDeduct.getRepayComponents())){
                List<ComponentsEnum> repayComponents = incomeTrialByDeduct.getRepayComponents();
                allComponentsEnums.removeAll(repayComponents);
            }
        });
        return allComponentsEnums;
    }

    private List<IncomeTrialByDeduct> getIncomeTrialByDeducts(IncomeTrialReq incomeTrialReq) {
        List<IncomeTrialByDeduct> deductList = incomeTrialReq.getIncomeTrialByDeducts();
        for (IncomeTrialByDeduct deduct : deductList){
            if(deduct.getIncomeOrder() == null){
                return deductList;
            }
        }

        deductList = incomeTrialReq.getIncomeTrialByDeducts().stream().sorted(Comparator.comparing(IncomeTrialByDeduct::getIncomeOrder)).collect(Collectors.toList());
        return deductList;
    }

    private IncomeDetailByDeduct incomeDistribution(IncomeTrialByDeduct incomeTrialByDeduct, List<RepayTrialOrderBo> repayTrialOrderBos
            , Map<String, RepayTrialPlan> originalPlanMap, Map<String, RepayTrialOrder> originalOrderMap, List<ComponentsEnum> notRepayComponents){
        //本次扣款入账金额
        int incomeAmount = incomeTrialByDeduct.getRepayAmount();
        //还款成分
        List<ComponentsEnum> repayComponents = incomeTrialByDeduct.getRepayComponents();
        //订单调整后的总金额
        Map<String, Integer> orderAmountMap = getOrderTotalAmount(repayTrialOrderBos);

        List<IncomeOrderTrial> incomeOrderTrials = Lists.newArrayList();
        //优惠券实际使用金额
        int couponUseAmount = 0;

        for (RepayTrialOrderBo orderBo : repayTrialOrderBos){
            if(incomeAmount == 0){
                break;
            }

            List<RepayTrialPlanBo> repayTrialPlanBoList = orderBo.getRepayTrialPlanBoList();

            //按冲账顺序对还款成分排序
            repayComponents = incomeComponentSort(repayComponents, orderBo.getRepayTrialConfigs());

            List<IncomePlanTrial> incomePlanTrialList = Lists.newArrayList();

            for (RepayTrialPlanBo planBo : repayTrialPlanBoList){

                if(planBo.getLeftAmount() == 0 && !planBo.isLeftAmountChanged()){
                    continue;
                }

                IncomePlanTrial incomePlanTrial = new IncomePlanTrial();
                incomePlanTrial.setStagePlanNo(planBo.getStagePlanNo());
                incomePlanTrial.setStageNo(planBo.getStageNo());

                //调账成分明细
                Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = ObjectUtils.defaultIfNull(planBo.getAdjustAmountInfoBo(), Maps.newHashMap());

                //入账成分变动明细
                Map<ComponentsEnum, AdjustAmountInfoBo> incomeAdjustAmountInfoBoMap = Maps.newHashMap();

                int planIncomeAmount = 0;
                for (ComponentsEnum componentsEnum : repayComponents){
                    if(incomeAmount == 0 && planBo.getLeftPrincipal() > 0){
                        break;
                    }
                    //当前分期对应成分金额
                    int componentAmount = RepayTrialService.getComponentLeftAmount(planBo, componentsEnum);
                    //分期成分本次入账金额
                    int componentIncomeAmount = Math.min(componentAmount, incomeAmount);
                    //分期入账金额
                    planIncomeAmount += componentIncomeAmount;
                    //减少入账总金额
                    incomeAmount -= componentIncomeAmount;
                    reduceComponentAmount(planBo, componentsEnum, componentIncomeAmount);

                    if(componentIncomeAmount > 0 || adjustAmountInfoBoMap.containsKey(componentsEnum)){
                        AdjustAmountInfoBo adjustAmountInfoBo = RepayTrialService.buildAdjustAmountInfo(adjustAmountInfoBoMap.get(componentsEnum)
                                , 0, 0, componentIncomeAmount);
                        if(componentHadChange(adjustAmountInfoBo)){
                            incomeAdjustAmountInfoBoMap.put(componentsEnum, adjustAmountInfoBo);
                            //调账、优惠券减免入账只记录一次
                            cleanReduceComponent(planBo, componentsEnum);
                        }
                    }
                }

                if(ObjectUtils.defaultIfNull(orderBo.getIsEarlySettle(), false) && CollectionUtils.isNotEmpty(notRepayComponents)){
                    for (ComponentsEnum componentsEnum : notRepayComponents){
                        if(incomeAmount == 0 && planBo.getLeftPrincipal() > 0){
                            break;
                        }
                        if(adjustAmountInfoBoMap.containsKey(componentsEnum)){
                            AdjustAmountInfoBo adjustAmountInfoBo = RepayTrialService.buildAdjustAmountInfo(adjustAmountInfoBoMap.get(componentsEnum)
                                    , 0, 0, 0);
                            if(componentHadChange(adjustAmountInfoBo)){
                                incomeAdjustAmountInfoBoMap.put(componentsEnum, adjustAmountInfoBo);
                                //调账、优惠券减免入账只记录一次
                                cleanReduceComponent(planBo, componentsEnum);
                            }
                        }
                    }
                }

                if(incomeAdjustAmountInfoBoMap.isEmpty()){
                    continue;
                }

                incomePlanTrial.setAdjustAmountInfoBo(incomeAdjustAmountInfoBoMap);
                incomePlanTrial.setRepayAmount(planIncomeAmount);

                int couponDownAmount = incomeAdjustAmountInfoBoMap.values().stream().mapToInt(AdjustAmountInfoBo::getRepayCouponDownValue).sum();
                int reduceDownAmount = incomeAdjustAmountInfoBoMap.values().stream().mapToInt(AdjustAmountInfoBo::getReduceValue).sum();
                int repayAmount = incomeAdjustAmountInfoBoMap.values().stream().mapToInt(AdjustAmountInfoBo::getRepayValue).sum();
                //优惠券实际使用金额
                couponUseAmount += couponDownAmount;

                RepayTrialPlan originalRepayPlan = originalPlanMap.get(planBo.getStagePlanNo());
                //根据原始金额-调减金额-优惠券减免金额-还款金额计算
                int amount = originalRepayPlan.getAmount() - couponDownAmount - reduceDownAmount;
                int leftAmount = originalRepayPlan.getLeftAmount() - couponDownAmount - reduceDownAmount - repayAmount;

                incomePlanTrial.setAmount(amount);
                incomePlanTrial.setLeftAmount(leftAmount);

                //本次入账后调整amount成分
                AdjustAmountInfoBo adjustAmountInfoBo = RepayTrialService.buildAdjustAmountInfo(adjustAmountInfoBoMap.get(ComponentsEnum.AMOUNT)
                        , couponDownAmount, reduceDownAmount, repayAmount);
                incomePlanTrial.getAdjustAmountInfoBo().put(ComponentsEnum.AMOUNT, adjustAmountInfoBo);

                //调账、优惠券减免入账只记录一次
                cleanReduceComponent(planBo, ComponentsEnum.AMOUNT);


                //修改原始分期值，在下一个扣款单计算时在本次计算结果上计算
                originalRepayPlan.setAmount(amount);
                originalRepayPlan.setLeftAmount(leftAmount);

                incomePlanTrialList.add(incomePlanTrial);
            }

            if(CollectionUtils.isEmpty(incomePlanTrialList)){
                continue;
            }

            IncomeOrderTrial incomeOrderTrial = new IncomeOrderTrial();
            incomeOrderTrial.setOrderNo(orderBo.getOrderNo());
            incomeOrderTrial.setBillCycle(orderBo.getBillCycle());
            incomeOrderTrial.setIncomePlanTrial(incomePlanTrialList);

            int orderTotalRepayAmount = incomePlanTrialList.stream().mapToInt(IncomePlanTrial::getRepayAmount).sum();
            incomeOrderTrial.setRepayAmount(orderTotalRepayAmount);

            incomeOrderTrials.add(incomeOrderTrial);
        }

        incomeOrderTrials = integrateOrderTrial(incomeOrderTrials, originalOrderMap, orderAmountMap, originalPlanMap);

        IncomeDetailByDeduct incomeDetail = new IncomeDetailByDeduct();
        incomeDetail.setIncomeSerial(incomeTrialByDeduct.getIncomeSerial());
        incomeDetail.setBizSerial(incomeTrialByDeduct.getBizSerial());
        incomeDetail.setIncomeOrderTrials(incomeOrderTrials);
        incomeDetail.setCouponUseAmount(couponUseAmount);

        return incomeDetail;
    }

    private Map<String, RepayTrialPlan> getOriginalRepayTrialPlanMap(List<RepayTrialOrder> originalRepayStageOrders) {
        Map<String, RepayTrialPlan> originalPlan = Maps.newHashMap();
        originalRepayStageOrders.forEach(order -> {
            originalPlan.putAll(order.getRepayStagePlans().stream().
                    collect(Collectors.toMap(RepayTrialPlan::getStagePlanNo, planBo -> planBo, (key1, key2) -> key2)));
        });
        return originalPlan;
    }

    //对订单的分期聚合
    private List<IncomeOrderTrial> integrateOrderTrial(List<IncomeOrderTrial> orderTrialList, Map<String, RepayTrialOrder> originalOrderMap
            , Map<String, Integer> orderAmountMap, Map<String, RepayTrialPlan> afterRepayPlanMap){
        List<IncomeOrderTrial> incomeOrderTrialList = Lists.newArrayList();

        LinkedHashMap<String, IncomeOrderTrial> orderTrialMap = Maps.newLinkedHashMap();

        orderTrialList.forEach(orderTrial -> {
            String orderNo = orderTrial.getOrderNo();
            orderTrial.setAmount(orderAmountMap.get(orderNo));

            RepayTrialOrder originalOrder = originalOrderMap.get(orderNo);

            List<RepayTrialPlan> originalPlanList = Lists.newArrayList();
            originalOrder.getRepayStagePlans().forEach(repayTrialPlan ->
                    originalPlanList.add(afterRepayPlanMap.get(repayTrialPlan.getStagePlanNo()))
            );

            int orderTotalAmount = originalPlanList.stream().mapToInt(RepayTrialPlan::getAmount).sum();
            int orderTotalLeftAmount = originalPlanList.stream().mapToInt(RepayTrialPlan::getLeftAmount).sum();

            List<String> planNos = originalPlanList.stream().map(RepayTrialPlan::getStagePlanNo).collect(Collectors.toList());
            //未还款的分期剩余总金额
            int orderNotPayLeftAmount = 0;
            if(CollectionUtils.isNotEmpty(originalOrder.getOriginalStagePlans())){
                orderNotPayLeftAmount = originalOrder.getOriginalStagePlans().stream().filter(planInfo -> !planNos.contains(planInfo.getStagePlanNo()))
                        .mapToInt(OrdersInfo.PlanInfo::getLeftAmount).sum();
            }

            orderTrial.setAmount(orderTotalAmount);
            orderTrial.setLeftAmount(orderTotalLeftAmount + orderNotPayLeftAmount);

            if(orderTrialMap.containsKey(orderNo)){
                //已存在，对多个订单聚合
                IncomeOrderTrial exist = orderTrialMap.get(orderNo);
                exist.getIncomePlanTrial().addAll(orderTrial.getIncomePlanTrial());

                int repayAmount = exist.getIncomePlanTrial().stream().mapToInt(IncomePlanTrial::getRepayAmount).sum();

                exist.setAmount(orderTrial.getAmount());
                exist.setLeftAmount(orderTrial.getLeftAmount());
                exist.setRepayAmount(repayAmount);
            }else {
                orderTrialMap.put(orderNo, orderTrial);
            }
        });

        incomeOrderTrialList.addAll(orderTrialMap.values());

        return incomeOrderTrialList;
    }

    private Map<String, Integer> getOrderTotalAmount(List<RepayTrialOrderBo> repayTrialOrderBos){
        Map<String, Integer> orderAmount = Maps.newHashMap();

        repayTrialOrderBos.forEach(repayTrialOrderBo -> {
            int amount = ObjectUtils.defaultIfNull(orderAmount.get(repayTrialOrderBo.getOrderNo()), 0);
            for(RepayTrialPlanBo planBo : repayTrialOrderBo.getRepayTrialPlanBoList()){
                amount += planBo.getAmount();
            }
            orderAmount.put(repayTrialOrderBo.getOrderNo(), amount);
        });

        return orderAmount;
    }


    /**
     * 按冲账顺序对入账成分进行排序
     */
    private List<ComponentsEnum> incomeComponentSort(List<ComponentsEnum> componentsEnumList
            , RepayTrialConfigs configs){

        List<ComponentsEnum> componentsEnums = RepayTrialService.getIncomeComponentsOrder(configs);

        List<ComponentsEnum> componentsList = Lists.newArrayList();

        componentsEnums.forEach(componentsEnum -> {
            if(componentsEnumList.contains(componentsEnum)){
                componentsList.add(componentsEnum);
            }
        });

        return componentsList;
    }

    /**
     * 成分是否有变动
     */
    private boolean componentHadChange(AdjustAmountInfoBo infoBo){
        if(infoBo.getRepayCouponDownValue() == 0 && infoBo.getRepayCouponReverseValue() == 0
                && infoBo.getReduceValue() == 0 && infoBo.getRepayValue() == 0){
            return false;
        }

        return true;
    }

    private void cleanReduceComponent(RepayTrialPlanBo planBo, ComponentsEnum componentsEnum){
        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = planBo.getAdjustAmountInfoBo();
        if(adjustAmountInfoBo == null || adjustAmountInfoBo.isEmpty()){
            return;
        }

        AdjustAmountInfoBo adjustAmount = adjustAmountInfoBo.get(componentsEnum);
        adjustAmount.setRepayCouponDownValue(0);
        adjustAmount.setRepayCouponReverseValue(0);
        adjustAmount.setReduceValue(0);
        adjustAmount.setRepayValue(0);

    }

    private void reduceComponentAmount(RepayTrialPlanBo planInfoBo, ComponentsEnum componentsEnum, int amount){
        switch (componentsEnum) {
            case PRINCIPAL:
                planInfoBo.setLeftPrincipal(planInfoBo.getLeftPrincipal() - amount);
                break;
            case FEE:
                planInfoBo.setLeftFee(planInfoBo.getLeftFee() - amount);
                break;
            case WARRANTY_FEE:
                planInfoBo.setLeftWarrantyFee(planInfoBo.getLeftWarrantyFee() - amount);
                break;
            case INTEREST:
                planInfoBo.setLeftInterest(planInfoBo.getLeftInterest() - amount);
                break;
            case LATE_FEE:
                planInfoBo.setLeftLateFee(planInfoBo.getLeftLateFee() - amount);
                break;
            case EARLY_SETTLE_FEE:
                planInfoBo.setLeftEarlySettleFee(planInfoBo.getLeftEarlySettleFee() - amount);
            default:
        }
        planInfoBo.setLeftAmount(planInfoBo.getLeftAmount() - amount);
    }
}
