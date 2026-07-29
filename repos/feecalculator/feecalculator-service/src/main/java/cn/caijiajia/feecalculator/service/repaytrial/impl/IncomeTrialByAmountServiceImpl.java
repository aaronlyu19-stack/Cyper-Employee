package cn.caijiajia.feecalculator.service.repaytrial.impl;

import cn.caijiajia.feecalculator.common.bo.RepayTrialConfigs;
import cn.caijiajia.feecalculator.common.req.repay.IncomeTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialPlan;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeDetailByDeduct;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeOrderTrial;
import cn.caijiajia.feecalculator.common.resp.repay.IncomePlanTrial;
import cn.caijiajia.feecalculator.service.repaytrial.IncomeTrialService;
import cn.caijiajia.feecalculator.service.repaytrial.RepayTrialService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2020-06-02 13:48
 */
@Service
public class IncomeTrialByAmountServiceImpl implements IncomeTrialService {


    @Override
    public List<IncomeDetailByDeduct> incomeTrial(IncomeTrialReq incomeTrialReq, Map<String, RepayTrialOrder> originalOrderMap) {
        List<IncomeDetailByDeduct> incomeDetailByDeductList = Lists.newArrayList();

        incomeTrialReq.getIncomeTrialByDeducts().forEach(incomeTrialByDeduct -> {

            //还款成分
            List<ComponentsEnum> repayComponents = incomeTrialByDeduct.getRepayComponents();

            List<IncomeOrderTrial> incomeOrderTrials = Lists.newArrayList();

            List<RepayTrialOrder> repayStageOrders = incomeTrialReq.getRepayStageOrders();
            repayStageOrders.forEach(order -> {
                IncomeOrderTrial incomeOrderTrial = incomeOrderTrial(order, incomeTrialByDeduct.getRepayAmount(), repayComponents);
                incomeOrderTrials.add(incomeOrderTrial);
            });

            IncomeDetailByDeduct incomeDetail = new IncomeDetailByDeduct();
            incomeDetail.setIncomeSerial(incomeTrialByDeduct.getIncomeSerial());
            incomeDetail.setBizSerial(incomeTrialByDeduct.getBizSerial());
            incomeDetail.setIncomeOrderTrials(incomeOrderTrials);
            incomeDetail.setCouponUseAmount(0);

            incomeDetailByDeductList.add(incomeDetail);
        });

        return incomeDetailByDeductList;
    }

    private IncomeOrderTrial incomeOrderTrial(RepayTrialOrder repayTrialOrder, Integer repayAmount, List<ComponentsEnum> repayComponents) {
        List<RepayTrialPlan> repayStagePlans = repayTrialOrder.getRepayStagePlans()
                .stream()
                .sorted(Comparator.comparing(RepayTrialPlan::getStageNo))
                .collect(Collectors.toList());

        List<OrdersInfo.PlanInfo> originalPlanList = repayTrialOrder.getOriginalStagePlans();

        List<String> repayPlanNos = repayStagePlans.stream()
                .map(RepayTrialPlan::getStagePlanNo)
                .collect(Collectors.toList());

        int needRepayPrincipal =  originalPlanList.stream().filter(planInfo -> repayPlanNos.contains(planInfo.getStagePlanNo()))
                .mapToInt(OrdersInfo.PlanInfo::getLeftPrincipal).sum();

        boolean isRepayAmountCoverPrincipal = repayAmount >= needRepayPrincipal;

        Map<String, OrdersInfo.PlanInfo> originalPlanMap = repayTrialOrder.getOriginalStagePlans().stream()
                .collect(Collectors.toMap(OrdersInfo.PlanInfo::getStagePlanNo, planBo -> planBo, (key1, key2) -> key2));

        //按冲账顺序对还款成分排序
        repayComponents = incomeComponentSort(repayComponents, repayTrialOrder.getRepayTrialConfigs());

        List<IncomePlanTrial> incomePlanTrialList = Lists.newArrayList();

        if(isRepayAmountCoverPrincipal){
            //还款金额覆盖分期本金，还款分期结清，还款金额不足时调减非本金成分金额
            //除本金外还款金额
            int repayNotIncludePrincipalAmount = repayAmount - needRepayPrincipal;
            for (RepayTrialPlan repayTrialPlan : repayStagePlans) {
                OrdersInfo.PlanInfo originalPlan = originalPlanMap.get(repayTrialPlan.getStagePlanNo());
                IncomePlanTrial incomePlanTrial = incomePlanTrial(repayNotIncludePrincipalAmount
                        , originalPlan, repayComponents, false);
                if(incomePlanTrial != null) {
                    repayNotIncludePrincipalAmount = repayNotIncludePrincipalAmount + originalPlan.getLeftPrincipal() - incomePlanTrial.getRepayAmount();
                    incomePlanTrialList.add(incomePlanTrial);
                }
            }
        }else {
            //还款金额不足以覆盖所有分期本金，不调减，按顺序对分期入账
            for (RepayTrialPlan repayTrialPlan : repayStagePlans) {
                if(repayAmount == 0) {
                    break;
                }
                OrdersInfo.PlanInfo originalPlan = originalPlanMap.get(repayTrialPlan.getStagePlanNo());
                IncomePlanTrial incomePlanTrial = incomePlanTrial(repayAmount
                        , originalPlan, repayComponents, true);

                if(incomePlanTrial != null) {
                    repayAmount = repayAmount - incomePlanTrial.getRepayAmount();
                    incomePlanTrialList.add(incomePlanTrial);
                }
            }
        }

        return buildIncomeOrderTrial(repayTrialOrder, originalPlanList, incomePlanTrialList);
    }


    /**
     * 还款金额覆盖分期本金，还款分期结清，还款金额不足时调减非本金成分金额
     */
    private IncomePlanTrial incomePlanTrial(int repayAmount, OrdersInfo.PlanInfo planInfo
            , List<ComponentsEnum> repayComponents, boolean repayAmountIncludePrincipal){

        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = Maps.newHashMap();

        for (ComponentsEnum componentsEnum : repayComponents){
            Integer preValue = getComponentAmount(planInfo, componentsEnum);
            Integer preLeftValue = getComponentLeftAmount(planInfo, componentsEnum);

            if(preValue != null && preLeftValue != null) {
                if(!repayAmountIncludePrincipal) {
                    //还款金额不包含本金，对分期结清
                    int repayValue = Math.min(preLeftValue, repayAmount);
                    int reduceValue = preLeftValue - repayValue;
                    int postValue = preValue - reduceValue;
                    int postLeftValue = 0;

                    int repayCouponDownValue = 0;
                    int repayCouponReverseValue = 0;

                    if(ComponentsEnum.PRINCIPAL == componentsEnum){

                        repayValue = preLeftValue;
                        reduceValue = 0;
                        postValue = preValue;
                    }else {
                        repayAmount = repayAmount - repayValue;
                    }
                    AdjustAmountInfoBo adjustAmountInfoBo = getAdjustAmountInfoBo(preValue, preLeftValue
                            , postValue, postLeftValue, repayCouponDownValue, repayCouponReverseValue, reduceValue, repayValue, true);
                    if(adjustAmountInfoBo != null){
                        adjustAmountInfoBoMap.put(componentsEnum, adjustAmountInfoBo);
                    }
                }else {
                    //按实际还款金额入账,不调减
                    int repayValue = Math.min(preLeftValue, repayAmount);
                    int postValue = preValue;
                    int postLeftValue = preLeftValue - repayValue;

                    int reduceValue = 0;
                    int repayCouponDownValue = 0;
                    int repayCouponReverseValue = 0;

                    AdjustAmountInfoBo adjustAmountInfoBo = getAdjustAmountInfoBo(preValue, preLeftValue
                            , postValue, postLeftValue, repayCouponDownValue, repayCouponReverseValue, reduceValue, repayValue, false);
                    if(adjustAmountInfoBo != null){
                        adjustAmountInfoBoMap.put(componentsEnum, adjustAmountInfoBo);
                    }

                    repayAmount = repayAmount - repayValue;
                }
            }
        }

        return getIncomePlanTrial(planInfo, adjustAmountInfoBoMap);
    }

    private IncomePlanTrial getIncomePlanTrial(OrdersInfo.PlanInfo originalPlan, Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap) {
        int preAmount = adjustAmountInfoBoMap.values().stream().mapToInt(AdjustAmountInfoBo::getPreValue).sum();
        int postAmount = adjustAmountInfoBoMap.values().stream().mapToInt(AdjustAmountInfoBo::getPostValue).sum();
        int preLeftAmount = adjustAmountInfoBoMap.values().stream().mapToInt(AdjustAmountInfoBo::getPreLeftValue).sum();
        int postLeftAmount = adjustAmountInfoBoMap.values().stream().mapToInt(AdjustAmountInfoBo::getPostLeftValue).sum();
        int reduceValue = adjustAmountInfoBoMap.values().stream().mapToInt(AdjustAmountInfoBo::getReduceValue).sum();
        int repayAmount = adjustAmountInfoBoMap.values().stream().mapToInt(AdjustAmountInfoBo::getRepayValue).sum();

        //构造AMOUNT成分变动
        AdjustAmountInfoBo adjustAmountInfoBo = getAdjustAmountInfoBo(preAmount, preLeftAmount
                , postAmount, postLeftAmount, 0, 0, reduceValue, repayAmount, false);

        adjustAmountInfoBoMap.put(ComponentsEnum.AMOUNT, adjustAmountInfoBo);

        Map<ComponentsEnum, AdjustAmountInfoBo> amountInfoBoMap = Maps.newHashMap();

        adjustAmountInfoBoMap.forEach((key, value) -> {
            if(!isComponentNotChange(value)){
                amountInfoBoMap.put(key, value);
            }
        });

        return IncomePlanTrial.builder()
                .stagePlanNo(originalPlan.getStagePlanNo())
                .stageNo(originalPlan.getStageNo())
                .amount(postAmount)
                .leftAmount(postLeftAmount)
                .repayAmount(repayAmount)
                .adjustAmountInfoBo(amountInfoBoMap)
                .build();
    }





    /**
     * 按冲账顺序对入账成分进行排序
     */
    private List<ComponentsEnum> incomeComponentSort(List<ComponentsEnum> componentsEnumList
            , RepayTrialConfigs configs){

        List<ComponentsEnum> componentsList = Lists.newArrayList();

        List<ComponentsEnum> componentsEnums = RepayTrialService.getIncomeComponentsOrder(configs);

        componentsEnums.forEach(componentsEnum -> {
            if(componentsEnumList.contains(componentsEnum)){
                componentsList.add(componentsEnum);
            }
        });

        return componentsList;
    }

}
