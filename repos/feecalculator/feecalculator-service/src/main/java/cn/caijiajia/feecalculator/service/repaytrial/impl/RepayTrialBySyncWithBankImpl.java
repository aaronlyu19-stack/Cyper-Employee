package cn.caijiajia.feecalculator.service.repaytrial.impl;

import cn.caijiajia.feecalculator.common.bo.RepaySplitDetail;
import cn.caijiajia.feecalculator.common.req.repay.BankStagePlan;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialPlan;
import cn.caijiajia.feecalculator.common.req.repay.RepaymentTrialReq;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.resp.repay.RepayTrialOrderResp;
import cn.caijiajia.feecalculator.common.resp.repay.RepayTrialPlanResp;
import cn.caijiajia.feecalculator.common.resp.repay.RepaymentTrialResp;
import cn.caijiajia.feecalculator.service.repaytrial.EarlySettleCalculatorMethodFactory;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 回灌试算
 * @author zhangxin
 * @date 2020-07-23 18:08
 */
@Service
public class RepayTrialBySyncWithBankImpl {

    private static final List<ComponentsEnum> REPAY_COMPONENTS_LIST = Lists.newArrayList(ComponentsEnum.PRINCIPAL
            , ComponentsEnum.FEE
            , ComponentsEnum.WARRANTY_FEE
            , ComponentsEnum.EARLY_SETTLE_FEE
            , ComponentsEnum.LATE_FEE
            , ComponentsEnum.INTEREST
            , ComponentsEnum.COMPOUND_INTEREST
            , ComponentsEnum.AMOUNT
    );

    public RepaymentTrialResp repaymentTrial(RepaymentTrialReq repaymentTrialReq){
        List<RepayTrialOrderResp> repayTrialOrderRespList = Lists.newArrayList();

        repaymentTrialReq.getRepayTrialOrders().forEach(repayTrialOrder -> {
            //提前结清判断
            boolean isEarlySettle = isEarlySettle(repaymentTrialReq.getRepayDate(), repaymentTrialReq.getRepayAmount(), repayTrialOrder);

            //分期还款试算
            List<RepayTrialPlanResp> repayTrialPlanRespList = getRepayTrialPlanResps(repayTrialOrder, isEarlySettle);
            //构造响应订单
            RepayTrialOrderResp orderResp = getRepayTrialOrderResp(repayTrialOrder, isEarlySettle, repayTrialPlanRespList);

            repayTrialOrderRespList.add(orderResp);
        });

        int totalAmount = repayTrialOrderRespList.stream().mapToInt(RepayTrialOrderResp::getTotalAmount).sum();
        int realRepayTotalAmount = repayTrialOrderRespList.stream().mapToInt(RepayTrialOrderResp::getRepayAmount).sum();

        RepaySplitDetail detail = new RepaySplitDetail();
        detail.setRealRepayAmount(realRepayTotalAmount);
        detail.setOverRepayAmount(0);
        detail.setCouponDownAmount(0);
        detail.setRepayTrialOrderResps(repayTrialOrderRespList);

        List<RepaySplitDetail> repaySplitDetails = Lists.newArrayList();
        repaySplitDetails.add(detail);

        return RepaymentTrialResp.builder()
                .totalAmount(totalAmount)
                .realTotalAmount(realRepayTotalAmount)
                .repayAmount(repaymentTrialReq.getRepayAmount())
                .repaySplitDetails(repaySplitDetails)
                .build();
    }

    private RepayTrialOrderResp getRepayTrialOrderResp(RepayTrialOrder repayTrialOrder, boolean isEarlySettle, List<RepayTrialPlanResp> repayTrialPlanRespList) {
        RepayTrialOrderResp orderResp = new RepayTrialOrderResp();
        orderResp.setStageOrderNo(repayTrialOrder.getOrderNo());
        orderResp.setBillCycle(repayTrialOrder.getBillCycle());

        boolean isAllPlanPayOff = true;
        for (RepayTrialPlanResp repayTrialPlanResp : repayTrialPlanRespList) {
            int leftValue = repayTrialPlanResp.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT).getPostLeftValue();
            if(leftValue != 0) {
                isAllPlanPayOff = false;
            }
        }

        orderResp.setIsAllPlanPayOff(isAllPlanPayOff);

        //待还总金额
        int totalAmount = repayTrialOrder.getOriginalStagePlans()
                .stream()
                .mapToInt(OrdersInfo.PlanInfo::getLeftAmount)
                .sum();
        //实际应还总本金
        int repayPrincipal = 0;
        //实际应还总金额
        int repayAmount = 0;
        //实际应还总保费
        int repayWarrantyFee = 0;
        //实际应还提前结清手续费
        int repayEarlySettleFee = 0;
        //实际应该总利息
        int repayFee = 0;

        for (RepayTrialPlanResp planResp : repayTrialPlanRespList){
            repayAmount += planResp.getAmount();
            repayPrincipal += planResp.getPrincipal();
            repayFee += planResp.getFee();
            repayWarrantyFee += planResp.getWarrantyFee();
            repayEarlySettleFee += planResp.getEarlySettleFee();
        }

        orderResp.setTotalAmount(totalAmount);
        orderResp.setRepayAmount(repayAmount);
        orderResp.setRepayPrincipal(repayPrincipal);
        orderResp.setRepayFee(repayFee);
        orderResp.setRepayWarrantyFee(repayWarrantyFee);
        orderResp.setRepayEarlySettleFee(repayEarlySettleFee);
        orderResp.setIsEarlySettle(isEarlySettle);

        orderResp.setRepayTrialPlanRespList(repayTrialPlanRespList);
        return orderResp;
    }


    private List<RepayTrialPlanResp> getRepayTrialPlanResps(RepayTrialOrder repayTrialOrder, boolean isEarlySettle) {
        List<RepayTrialPlanResp> repayTrialPlanRespList = Lists.newArrayList();

        //资方试算结果
        Map<Integer, BankStagePlan> bankRepayTrialPlanMap = repayTrialOrder.getBankRepayTrialPlans().stream()
                .collect(Collectors.toMap(BankStagePlan::getStageNo, stagePlan -> stagePlan, (key1, key2) -> key2));

        Map<Integer, OrdersInfo.PlanInfo> originalPlanMap = repayTrialOrder.getOriginalStagePlans().stream()
                .collect(Collectors.toMap(OrdersInfo.PlanInfo::getStageNo, stagePlan -> stagePlan, (key1, key2) -> key2));

        for (RepayTrialPlan repayTrialPlan : repayTrialOrder.getRepayStagePlans()){
            BankStagePlan bankRepayStagePlan = bankRepayTrialPlanMap.get(repayTrialPlan.getStageNo());
            OrdersInfo.PlanInfo originalPlan = originalPlanMap.get(repayTrialPlan.getStageNo());

            if(bankRepayStagePlan == null) {
                //分期缩期
                RepayTrialPlanResp planResp = reducePlan(originalPlan);
                repayTrialPlanRespList.add(planResp);
            }else {
                RepayTrialPlanResp planResp = getRepayTrialPlanResp(bankRepayStagePlan, originalPlan, isEarlySettle);
                repayTrialPlanRespList.add(planResp);
            }
        }

        return repayTrialPlanRespList;
    }

    private RepayTrialPlanResp getRepayTrialPlanResp(BankStagePlan bankRepayStagePlan, OrdersInfo.PlanInfo originalPlan, Boolean isEarlySettle) {
        RepayTrialPlanResp planResp = new RepayTrialPlanResp();
        planResp.setStagePlanNo(originalPlan.getStagePlanNo());
        planResp.setStageNo(originalPlan.getStageNo());
        planResp.setExceedStatus(originalPlan.getExceedStatus());

        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = Maps.newHashMap();

        REPAY_COMPONENTS_LIST.forEach(componentsEnum -> {
            Integer preValue = getComponentAmount(originalPlan, componentsEnum);
            Integer preLeftValue = getComponentLeftAmount(originalPlan, componentsEnum);

            if(preValue != null && preLeftValue != null){
                int repayValue = getRepayAmount(bankRepayStagePlan.getComponentAmountMap(), componentsEnum);
                int postValue = preValue;
                int postLeftValue = preLeftValue - repayValue;
                int repayCouponDownValue = 0;
                int repayCouponReverseValue = 0;

                if(isEarlySettle) {
                    //提前结清情况下，分期会结清,成分应收可能会调增
                    postValue = repayValue;
                    postLeftValue = 0;
                }
                int reduceValue = preValue - postValue;

                AdjustAmountInfoBo adjustAmountInfoBo = getAdjustAmountInfoBo(preValue, preLeftValue, postValue, postLeftValue, repayCouponDownValue, repayCouponReverseValue, reduceValue, repayValue, true);
                if(adjustAmountInfoBo != null){
                    adjustAmountInfoBoMap.put(componentsEnum, adjustAmountInfoBo);
                }
            }
        });

        dealAmountAdjustInfoBo(adjustAmountInfoBoMap);

        planResp.setTotalAmount(originalPlan.getLeftAmount());
        planResp.setAmount(getPlanRepayAmount(adjustAmountInfoBoMap, ComponentsEnum.AMOUNT));
        planResp.setPrincipal(getPlanRepayAmount(adjustAmountInfoBoMap, ComponentsEnum.PRINCIPAL));
        planResp.setFee(getPlanRepayAmount(adjustAmountInfoBoMap, ComponentsEnum.FEE));
        planResp.setWarrantyFee(getPlanRepayAmount(adjustAmountInfoBoMap, ComponentsEnum.WARRANTY_FEE));
        planResp.setLateFee(getPlanRepayAmount(adjustAmountInfoBoMap, ComponentsEnum.LATE_FEE));
        planResp.setInterest(getPlanRepayAmount(adjustAmountInfoBoMap, ComponentsEnum.INTEREST));
        planResp.setEarlySettleFee(getPlanRepayAmount(adjustAmountInfoBoMap, ComponentsEnum.EARLY_SETTLE_FEE));
        planResp.setReduceAmount(getPlanReduceAmount(adjustAmountInfoBoMap, ComponentsEnum.AMOUNT));
        planResp.setCouponReduceAmount(0);


        planResp.setAdjustAmountInfoBo(adjustAmountInfoBoMap);
        return planResp;
    }

    private int getPlanRepayAmount(Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap, ComponentsEnum componentsEnum){
        if(adjustAmountInfoBoMap.containsKey(componentsEnum)) {
            return adjustAmountInfoBoMap.get(componentsEnum).getRepayValue();
        }

        return 0;
    }

    private int getPlanReduceAmount(Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap, ComponentsEnum componentsEnum){
        if(adjustAmountInfoBoMap.containsKey(componentsEnum)) {
            return adjustAmountInfoBoMap.get(componentsEnum).getReduceValue();
        }

        return 0;
    }

    private int getRepayAmount(Map<ComponentsEnum, BankStagePlan.ComponentAmount>  componentAmountMap, ComponentsEnum componentsEnum){
        BankStagePlan.ComponentAmount componentAmount = componentAmountMap.get(componentsEnum);
        if(componentAmount == null){
            return 0;
        }
        return componentAmount.getRepayAmount();
    }

    private RepayTrialPlanResp reducePlan(OrdersInfo.PlanInfo originalPlan) {
        RepayTrialPlanResp planResp = new RepayTrialPlanResp();
        planResp.setStagePlanNo(originalPlan.getStagePlanNo());
        planResp.setStageNo(originalPlan.getStageNo());
        planResp.setExceedStatus(originalPlan.getExceedStatus());

        planResp.setTotalAmount(0);
        planResp.setAmount(0);
        planResp.setPrincipal(0);
        planResp.setFee(0);
        planResp.setWarrantyFee(0);
        planResp.setLateFee(0);
        planResp.setInterest(0);
        planResp.setEarlySettleFee(0);
        planResp.setEarlySettleFee(0);
        planResp.setReduceAmount(originalPlan.getLeftAmount());
        planResp.setCouponReduceAmount(0);


        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = Maps.newHashMap();

        REPAY_COMPONENTS_LIST.forEach(componentsEnum -> {
            Integer preValue = getComponentAmount(originalPlan, componentsEnum);
            Integer preLeftValue = getComponentLeftAmount(originalPlan, componentsEnum);

            if(preValue != null && preLeftValue != null){
                int postValue = 0;
                int postLeftValue = 0;
                int repayCouponDownValue = 0;
                int repayCouponReverseValue = 0;
                int reduceValue = preLeftValue;
                int repayValue = 0;

                AdjustAmountInfoBo adjustAmountInfoBo = getAdjustAmountInfoBo(preValue, preLeftValue, postValue, postLeftValue, repayCouponDownValue, repayCouponReverseValue, reduceValue, repayValue, true);

                if(adjustAmountInfoBo != null){
                    adjustAmountInfoBoMap.put(componentsEnum, adjustAmountInfoBo);
                }
            }
        });

        planResp.setAdjustAmountInfoBo(adjustAmountInfoBoMap);

        dealAmountAdjustInfoBo(adjustAmountInfoBoMap);
        return planResp;
    }

    private void dealAmountAdjustInfoBo(Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap) {
        adjustAmountInfoBoMap.get(ComponentsEnum.AMOUNT).setRepayValue(0);
        adjustAmountInfoBoMap.get(ComponentsEnum.AMOUNT).setReduceValue(0);
        adjustAmountInfoBoMap.get(ComponentsEnum.AMOUNT).setPostLeftValue(0);
        int repayAmount = adjustAmountInfoBoMap.values().stream().mapToInt(AdjustAmountInfoBo::getRepayValue).sum();
        int reduceValue = adjustAmountInfoBoMap.values().stream().mapToInt(AdjustAmountInfoBo::getReduceValue).sum();
        int postLeftValue = adjustAmountInfoBoMap.values().stream().mapToInt(AdjustAmountInfoBo::getPostLeftValue).sum();
        adjustAmountInfoBoMap.get(ComponentsEnum.AMOUNT).setRepayValue(repayAmount);
        adjustAmountInfoBoMap.get(ComponentsEnum.AMOUNT).setReduceValue(reduceValue);
        adjustAmountInfoBoMap.get(ComponentsEnum.AMOUNT).setPostLeftValue(postLeftValue);
    }

    /**
     * 构造分期成分变动对象
     * @param preValue
     * @param preLeftValue
     * @param postValue
     * @param postLeftValue
     * @param repayCouponDownValue
     * @param repayCouponReverseValue
     * @param reduceValue
     * @param repayValue
     * @param checkChanged
     * @return
     */
    private AdjustAmountInfoBo getAdjustAmountInfoBo(Integer preValue, Integer preLeftValue, int postValue, int postLeftValue
            , int repayCouponDownValue, int repayCouponReverseValue, int reduceValue, int repayValue, boolean checkChanged) {
        AdjustAmountInfoBo adjustAmountInfoBo = new AdjustAmountInfoBo();
        adjustAmountInfoBo.setPreValue(preValue);
        adjustAmountInfoBo.setPostValue(postValue);
        adjustAmountInfoBo.setChangeValue(postValue - preValue);

        adjustAmountInfoBo.setPreLeftValue(preLeftValue);
        adjustAmountInfoBo.setPostLeftValue(postLeftValue);
        adjustAmountInfoBo.setChangeLeftValue(postLeftValue - preLeftValue);

        adjustAmountInfoBo.setRepayCouponDownValue(repayCouponDownValue);
        adjustAmountInfoBo.setRepayCouponReverseValue(repayCouponReverseValue);

        adjustAmountInfoBo.setReduceValue(reduceValue);
        adjustAmountInfoBo.setRepayValue(repayValue);

        if(checkChanged && isComponentNotChange(adjustAmountInfoBo)) {
            return null;
        }

        return adjustAmountInfoBo;
    }

    /**
     * 获取成分金额
     */
    private Integer getComponentAmount(OrdersInfo.PlanInfo originalPlan, ComponentsEnum componentsEnum) {
        switch (componentsEnum) {
            case PRINCIPAL:
                return originalPlan.getPrincipal();
            case FEE:
                return originalPlan.getFee();
            case WARRANTY_FEE:
                return originalPlan.getWarrantyFee();
            case INTEREST:
                return originalPlan.getInterest();
            case LATE_FEE:
                return originalPlan.getLateFee();
            case EARLY_SETTLE_FEE:
                return originalPlan.getPrepaymentFee();
            case COMPOUND_INTEREST:
                return originalPlan.getCompoundInterest();
            case AMOUNT:
                return originalPlan.getAmount();
            default:
                return 0;
        }
    }

    /**
     * 获取成分剩余金额
     */
    private Integer getComponentLeftAmount(OrdersInfo.PlanInfo originalPlan, ComponentsEnum componentsEnum) {
        switch (componentsEnum) {
            case PRINCIPAL:
                return originalPlan.getLeftPrincipal();
            case FEE:
                return originalPlan.getLeftFee();
            case WARRANTY_FEE:
                return originalPlan.getLeftWarrantyFee();
            case INTEREST:
                return originalPlan.getLeftInterest();
            case LATE_FEE:
                return originalPlan.getLeftLateFee();
            case EARLY_SETTLE_FEE:
                return originalPlan.getLeftPrepaymentFee();
            case COMPOUND_INTEREST:
                return originalPlan.getLeftCompoundInterest();
            case AMOUNT:
                return originalPlan.getLeftAmount();
            default:
                return 0;
        }
    }

    /**
     * 成分金额未变化
     * @param adjustAmountInfoBo
     * @return
     */
    private boolean isComponentNotChange(AdjustAmountInfoBo adjustAmountInfoBo) {
        if(adjustAmountInfoBo.getChangeValue() == 0
                && adjustAmountInfoBo.getChangeLeftValue() ==0
                && adjustAmountInfoBo.getRepayCouponDownValue() == 0
                && adjustAmountInfoBo.getRepayCouponReverseValue() == 0
                && adjustAmountInfoBo.getReduceValue() == 0
                && adjustAmountInfoBo.getRepayValue() == 0){
            return true;
        }
        return false;
    }

    private boolean isEarlySettle(Date repayDate, int repayAmount, RepayTrialOrder repayTrialOrder){
        boolean isEarlySettle = EarlySettleCalculatorMethodFactory.isEarlySettle(repayTrialOrder, repayDate);

        if(!isEarlySettle) {
            return false;
        }

        //判断还款金额是否足够
        int needRepayAmount = repayTrialOrder.getBankEarlySettleInfo()
                .getBankAdjustedComponents()
                .get(ComponentsEnum.AMOUNT);

        //是提前结清
        if(repayAmount >= needRepayAmount) {
            return true;
        }

        return false;
    }
}
