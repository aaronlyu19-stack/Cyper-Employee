package cn.caijiajia.feecalculator.service;

import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.util.preconditions.CjjClientPreconditions;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.ComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.feecalculator.common.v3.bo.TrialDeductBo;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentPlanResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.OrderService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess.RepayTrialBizFlowP20006Service;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/4/15 2:59 PM
 */
@Service
public class RepayRespDealService {

    private static final String COUPON_EFFECTIVE_TYPE = "REBATE";

    @Autowired
    private OrderInfoService orderInfoService;
    @Autowired
    private LogMonitorService logMonitorService;

    /**
     * 构造订单终态结果
     */
    public Map<String, RepaymentOrderResult> getOrderResult(List<RepaymentDetailByDeduct> repaymentDetails
            , List<OrderInfoBo> repayOrder, RepayCoupon repayCoupon, Date repayDate, RepaySceneEnum repaySceneEnum) {
        Map<String, RepaymentOrderResult> orderResultMap = Maps.newHashMap();

        Map<String, OrderInfoBo> orderBoMap = repayOrder.stream()
                .collect(Collectors.toMap(OrderInfoBo::getOrderNo, Function.identity(), (oldValue, newValue) -> newValue));

        repaymentDetails.forEach(deductDetail -> {
            List<IncomeOrderTrialFeign> repaymentOrderInfos = deductDetail.getRepaymentOrderInfos();

            if (CollectionUtils.isNotEmpty(repaymentOrderInfos)) {
                repaymentOrderInfos.forEach(orderTrialInfo -> {
                    OrderInfoBo orderBo = orderBoMap.get(orderTrialInfo.getBillNo());
                    if (!orderResultMap.containsKey(orderTrialInfo.getBillNo())) {
                        Map<String, StagePlanInfoBo> origPlanBoMap = orderBo.getOriginalStagePlanList().stream()
                                .collect(Collectors.toMap(StagePlanInfoBo::getStagePlanNo, Function.identity()));

                        List<RepaymentPlanResult> repaymentPlanResults = getRepaymentPlanResults(orderTrialInfo, origPlanBoMap);

                        RepaymentOrderResult orderResult = new RepaymentOrderResult();
                        orderResult.setOrderNo(orderBo.getOrderNo());
                        orderResult.setTotalStage(orderBo.getTotalStage());
                        orderResult.setEarlySettleType(orderBo.getEarlySettleType());
                        orderResult.setRecalculateStagePlan(orderBo.isRecalculateStagePlan());
                        orderResult.setRepaymentPlanResults(repaymentPlanResults);
                        orderResult.setRechargeType(orderBo.getRechargeTypeEnum() != null ? orderBo.getRechargeTypeEnum().name() : null);
                        orderResultMap.put(orderResult.getOrderNo(), orderResult);
                    } else {
                        RepaymentOrderResult orderResult = orderResultMap.get(orderTrialInfo.getBillNo());

                        List<RepaymentPlanResult> planResultList = orderResult.getRepaymentPlanResults();

                        Map<String, StagePlanInfoBo> originalPlanMap = orderBo.getOriginalStagePlanList()
                                .stream()
                                .collect(Collectors.toMap(StagePlanInfoBo::getStagePlanNo, Function.identity()));

                        integratePlanResult(planResultList, orderTrialInfo.getIncomePlanTrialList(), originalPlanMap);
                    }
                });
            }
        });
        //订单属性更新
        orderResultUpdate(orderResultMap, orderBoMap, repayDate, repayCoupon);
        // 未来期分期数据兜底处理(部分还款场景会变更未来分期，为未来分期遗漏字段赋值)
        planRechargeDeal(orderResultMap);
        return orderResultMap;
    }

    private void planRechargeDeal(Map<String, RepaymentOrderResult> orderResultMap) {
        orderResultMap.values().forEach(orderResult -> {
            Set<String> rechargeSet = orderResult.getRepaymentPlanResults().stream().map(RepaymentPlanResult::getRechargeType)
                    .filter(StringUtils::isNotEmpty).collect(Collectors.toSet());
            if (rechargeSet.size() > 1) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_TRIAL_RECHARGE_TYPE_NO_UNIQUE_ERROR, String.format("回灌类型不一致，orderNo:%s,rechargeType:%s", orderResult.getOrderNo(), rechargeSet));
            }
            if (rechargeSet.isEmpty()) {
                return;
            }
            orderResult.getRepaymentPlanResults().stream().filter(repaymentPlanResult -> StringUtils.isBlank(repaymentPlanResult.getRechargeType())).forEach(e->{
                e.setRechargeType(rechargeSet.iterator().next());
            });


        });
    }


    /**
     * 订单属性更新
     *
     * @param orderResultMap
     * @param orderBoMap
     * @param repayDate
     * @param repayCoupon
     */
    private void orderResultUpdate(Map<String, RepaymentOrderResult> orderResultMap, Map<String, OrderInfoBo> orderBoMap, Date repayDate, RepayCoupon repayCoupon) {
        orderResultMap.values().forEach(orderResult -> {
            int repayAmount = 0, couponReduceAmount = 0, rebateAmount = 0;
            int realTotPrincipal = 0, realTotFee = 0, realTotWarrantyFee = 0, realTotAmcFee = 0, realTotEarlySettleFee = 0, realTotInterest = 0, realTotLateFee = 0, realTotMerchantFee = 0, realTotCompoundInterest = 0;

            for (RepaymentPlanResult planResult : orderResult.getRepaymentPlanResults()) {
                AdjustAmountInfoBo amountInfoBo = planResult.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT);
                repayAmount += planResult.getRepayAmount();
                //还款券统计该优惠金额
                if (repayCoupon != null && CouponTypeEnum.NONE != repayCoupon.getCouponType()) {
                    couponReduceAmount += amountInfoBo.getRepayCouponDownValue();
                }
                //统计分期返现金额
                rebateAmount += amountInfoBo.getPostRebateValue();

                if (amountInfoBo.getPostLeftValue() != 0) {
                    planResult.setPlanStatus(PlanStatusEnum.LENDING);
                } else if (amountInfoBo.getPreValue() == amountInfoBo.getPreLeftValue()) {
                    //一次性结清
                    planResult.setPlanStatus(PlanStatusEnum.ONCE_PAY_OFF);
                } else {
                    planResult.setPlanStatus(PlanStatusEnum.PAY_OFF);
                }

                //统计分期实还金额
                realTotPrincipal += this.getPlanRealRepayAmount(planResult.getAdjustAmountInfoBo(), ComponentsEnum.PRINCIPAL);
                realTotFee += this.getPlanRealRepayAmount(planResult.getAdjustAmountInfoBo(), ComponentsEnum.FEE);
                realTotWarrantyFee += this.getPlanRealRepayAmount(planResult.getAdjustAmountInfoBo(), ComponentsEnum.WARRANTY_FEE);
                realTotAmcFee += this.getPlanRealRepayAmount(planResult.getAdjustAmountInfoBo(), ComponentsEnum.AMC_FEE);
                realTotEarlySettleFee += this.getPlanRealRepayAmount(planResult.getAdjustAmountInfoBo(), ComponentsEnum.EARLY_SETTLE_FEE);
                realTotInterest += this.getPlanRealRepayAmount(planResult.getAdjustAmountInfoBo(), ComponentsEnum.INTEREST);
                realTotLateFee += this.getPlanRealRepayAmount(planResult.getAdjustAmountInfoBo(), ComponentsEnum.LATE_FEE);
                realTotMerchantFee += this.getPlanRealRepayAmount(planResult.getAdjustAmountInfoBo(), ComponentsEnum.MERCHANT_FEE);
                realTotCompoundInterest += this.getPlanRealRepayAmount(planResult.getAdjustAmountInfoBo(), ComponentsEnum.COMPOUND_INTEREST);
            }

            orderResult.setRebateValue(rebateAmount);
            orderResult.setRepayAmount(repayAmount);
            orderResult.setCouponReduceValue(couponReduceAmount);
            orderResult.setRealTotPrincipal(realTotPrincipal);
            orderResult.setRealTotFee(realTotFee);
            orderResult.setRealTotWarrantyFee(realTotWarrantyFee);
            orderResult.setRealTotAmcFee(realTotAmcFee);
            orderResult.setRealTotEarlySettleFee(realTotEarlySettleFee);
            orderResult.setRealTotInterest(realTotInterest);
            orderResult.setRealTotLateFee(realTotLateFee);
            orderResult.setRealTotMerchantFee(realTotMerchantFee);
            orderResult.setRealTotCompoundInterest(realTotCompoundInterest);
            OrderInfoBo orderInfoBo = orderBoMap.get(orderResult.getOrderNo());
            Date settleFeeDate = orderInfoService.calcSettleFeeDate(orderResult.getRepaymentPlanResults(), orderInfoBo, repayDate);
            orderResult.setSettleFeeDate(settleFeeDate);

            // 重算还款模式
            RepayTxnModel.RepayResult repayResult = RepayTrialBizFlowP20006Service.calcRepayResult(orderResult, orderInfoBo);
            RepayTxnModel repayTxnModel = RepayTxnModel.transferTxnModel(orderInfoBo.getRepayPeriod(), orderInfoBo.getRepayCount(), repayResult);
            orderResult.setRepayTxnModel(repayTxnModel);
        });
    }

    /**
     * 获取分期实还金额
     * @param adjustAmountInfoBo
     * @param componentsEnum
     * @return
     */
    private int getPlanRealRepayAmount(Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo, ComponentsEnum componentsEnum) {
        int planRealRepayAmt = 0;
        AdjustAmountInfoBo adjustAmountInfo = adjustAmountInfoBo.get(componentsEnum);
        if(adjustAmountInfo != null) {
            planRealRepayAmt = adjustAmountInfo.getRepayValue();
        }
        return planRealRepayAmt;
    }
    public static RepayTxnModel.RepayResult calcRepayResult(RepaymentOrderResult repaymentOrderResult, OrderInfoBo order) {
        RepayTxnModel.RepayResult repayResult = order.getRepayResult();
        if (repayResult == null) {
            boolean allPayOff = repaymentOrderResult.getRepaymentPlanResults().stream().noneMatch(repaymentPlanResult -> repaymentPlanResult.getPlanStatus() == PlanStatusEnum.LENDING);
            repayResult = allPayOff ? RepayTxnModel.RepayResult.FULL : RepayTxnModel.RepayResult.PART;
        }
        return repayResult;
    }

    private void integratePlanResult(List<RepaymentPlanResult> planResultList
            , List<IncomePlanTrialFeign> newPlanResultList, Map<String, StagePlanInfoBo> originalPlanMap) {
        Map<String, RepaymentPlanResult> planResultMap = planResultList.stream()
                .collect(Collectors.toMap(RepaymentPlanResult::getStagePlanNo, Function.identity()));

        newPlanResultList.forEach(planResult -> {
            if (planResultMap.containsKey(planResult.getTermId())) {
                RepaymentPlanResult existPlanResult = planResultMap.get(planResult.getTermId());
                planResult.getAdjustAmountInfoMap().forEach(((component, adjustAmountInfoBo) -> {
                    if (!ComponentsEnum.AMOUNT.toString().equals(component)) {
                        AdjustAmountInfoBo existAdjustAmountInfoBo = existPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.valueOf(component));
                        if (existAdjustAmountInfoBo != null) {
                            OrderService.updateAdjustAmountInfo(existAdjustAmountInfoBo, adjustAmountInfoBo.getRepayCouponDownValue()
                                    , adjustAmountInfoBo.getReduceValue(), adjustAmountInfoBo.getRepayValue());
                        } else {
                            existAdjustAmountInfoBo = BeanCopyUtil.depthCopy(adjustAmountInfoBo, AdjustAmountInfoBo.class);
                            existPlanResult.getAdjustAmountInfoBo().put(ComponentsEnum.valueOf(component), existAdjustAmountInfoBo);
                        }
                    }
                }));

                existPlanResult.getAdjustAmountInfoBo().remove(ComponentsEnum.AMOUNT);
                AdjustAmountInfoBo amountInfoBo = buildAmountComponent(existPlanResult.getAdjustAmountInfoBo());
                existPlanResult.getAdjustAmountInfoBo().put(ComponentsEnum.AMOUNT, amountInfoBo);
                existPlanResult.setAmount(amountInfoBo.getPostValue());
                existPlanResult.setLeftAmount(amountInfoBo.getPostLeftValue());
                existPlanResult.setRepayAmount(amountInfoBo.getRepayValue());
            } else {
                StagePlanInfoBo planBo = originalPlanMap.get(planResult.getTermId());
                RepaymentPlanResult result = getRepaymentPlanResult(planResult, planBo);
                planResultList.add(result);
            }
        });
    }

    private List<RepaymentPlanResult> getRepaymentPlanResults(IncomeOrderTrialFeign orderTrialInfo, Map<String, StagePlanInfoBo> planBoMap) {
        List<RepaymentPlanResult> repaymentPlanResults = Lists.newArrayList();

        orderTrialInfo.getIncomePlanTrialList().forEach(incomePlanTrial -> {
            StagePlanInfoBo stagePlanBo = planBoMap.get(incomePlanTrial.getTermId());

            RepaymentPlanResult planResult = getRepaymentPlanResult(incomePlanTrial, stagePlanBo);

            repaymentPlanResults.add(planResult);
        });
        return repaymentPlanResults;
    }

    private static RepaymentPlanResult getRepaymentPlanResult(IncomePlanTrialFeign incomePlanTrial, StagePlanInfoBo stagePlanBo) {
        RepaymentPlanResult planResult = new RepaymentPlanResult();
        planResult.setStagePlanNo(incomePlanTrial.getTermId());
        planResult.setStageNo(stagePlanBo.getStageNo());
        planResult.setStmtNo(stagePlanBo.getStmtNo());
        planResult.setAmount(incomePlanTrial.getAmount());
        planResult.setLeftAmount(incomePlanTrial.getLeftAmount());
        planResult.setRepayAmount(incomePlanTrial.getRepayAmount());
        planResult.setRepayScene(incomePlanTrial.getRepayScene());
        planResult.setRechargeType(stagePlanBo.getRechargeType() != null ? stagePlanBo.getRechargeType().name() : null);
        planResult.setPmtDueDate(stagePlanBo.getRepaymentDate());

        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = Maps.newHashMap();
        incomePlanTrial.getAdjustAmountInfoMap().forEach((key, value) -> {
            AdjustAmountInfoBo amountInfoBo = BeanCopyUtil.depthCopy(value, AdjustAmountInfoBo.class);
            adjustAmountInfoBo.put(ComponentsEnum.valueOf(key), amountInfoBo);
        });
        planResult.setAdjustAmountInfoBo(adjustAmountInfoBo);

        if(incomePlanTrial.getSubAdjustAmountInfoMap() != null) {
            Map<SubComponentsEnum, AdjustAmountInfoBo> subAdjustAmountInfoBo = Maps.newHashMap();
            incomePlanTrial.getSubAdjustAmountInfoMap().forEach((key, value) -> {
                AdjustAmountInfoBo amountInfoBo = BeanCopyUtil.depthCopy(value, AdjustAmountInfoBo.class);
                subAdjustAmountInfoBo.put(SubComponentsEnum.valueOf(key), amountInfoBo);
            });
            planResult.setSubAdjustAmountInfoBo(subAdjustAmountInfoBo);
        }
        return planResult;
    }
    /**
     * 分期变动明细返现优惠处理
     * @return
     */
    public void planRebateCoupDeal(Map<String, RepaymentOrderResult> orderResultMap, List<RepaymentDetailByDeduct> filterDeducts
            , Map<String, OrderInfoBo> orderBoMap, Date repayDate) {
        List<String> rebateOrderNos = new ArrayList<>();
        //订单明细返现兜底逻辑
        orderResultMap.values().forEach(orderResult -> {
            //新息费券，返现兜底逻辑
            OrderInfoBo orderBo = orderBoMap.get(orderResult.getOrderNo());
            OrderConfigsBo configsBo = orderBo.getRepayTrialOrderConfigs();
            if(CouponTypeEnum.YHQ_INTEREST.name().equals(orderBo.getCouponType())
                    && COUPON_EFFECTIVE_TYPE.equals(configsBo.getCouponEffectiveType())) {
                //已调整的订单不做优惠追回操作
                if(!orderBo.getCoupNoRecovery()) {
                    //订单已结清，无剩余金额
                    int leftTotAmount = orderResult.getRepaymentPlanResults().stream()
                            .map(RepaymentPlanResult::getAdjustAmountInfoBo)
                            .mapToInt(f->f.get(ComponentsEnum.AMOUNT).getPostLeftValue())
                            .sum();
                    //订单非最后一期到期日还款
                    List<StagePlanInfoBo> rebateList = orderBo.getOriginalStagePlanList().stream().filter(f->f.getRepaymentDate().compareTo(repayDate)>0).collect(Collectors.toList());
                    if(leftTotAmount == 0 && CollectionUtils.isNotEmpty(rebateList)
                            && !EarlySettleTypeEnum.NOT_EARLY_SETTLE.equals(orderResult.getEarlySettleType())) {
                        //提前结清返现抹零
                        this.planRebateRecovery(orderResult);
                        rebateOrderNos.add(orderResult.getOrderNo());
                    } else {
                        //灵活还款返现抹零
                        if(EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY.equals(configsBo.getEarlySettleFeeRule())) {
                            //本次还款金额
                            int repayTotAmount = orderResult.getRepaymentPlanResults().stream()
                                    .map(RepaymentPlanResult::getAdjustAmountInfoBo)
                                    .mapToInt(f->f.get(ComponentsEnum.AMOUNT).getRepayValue())
                                    .sum();
                            //是否到期结清当期
                            boolean isCurPlanPayOff = orderResult.getRepaymentPlanResults().stream()
                                    .filter(f->f.getPmtDueDate().compareTo(repayDate) == 0
                                            && f.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT).getPostLeftValue() == 0
                                            && repayTotAmount == f.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT).getRepayValue())
                                    .count() > 0;
                            //是否逾期还款
                            boolean isPlanOverPay = orderResult.getRepaymentPlanResults().stream()
                                    .filter(f->f.getPmtDueDate().compareTo(repayDate) < 0
                                            && f.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT).getRepayValue() > 0)
                                    .count() > 0;
                            //非到期结清当期&&非逾期还款场景，返现抹零
                            if(!isCurPlanPayOff && !isPlanOverPay) {
                                this.planRebateRecovery(orderResult);
                                rebateOrderNos.add(orderResult.getOrderNo());
                            }
                        }
                    }
                }
            }
        });

        //扣款单明细返现兜底逻辑
        if(CollectionUtils.isNotEmpty(rebateOrderNos)) {
            filterDeducts.forEach(deduct->{
                for (IncomeOrderTrialFeign order : deduct.getRepaymentOrderInfos()) {
                    if(rebateOrderNos.contains(order.getBillNo())) {
                        order.getIncomePlanTrialList().forEach(plan->{
                            plan.getAdjustAmountInfoMap().forEach((componentsEnum, amountInfo)->{
                                if(ComponentsEnum.FEE.name().equals(componentsEnum) || ComponentsEnum.WARRANTY_FEE.name().equals(componentsEnum)
                                        || ComponentsEnum.AMOUNT.name().equals(componentsEnum)) {
                                    amountInfo.setPostRebateValue(0);
                                    amountInfo.setChangeRebateValue(-amountInfo.getPreRebateValue());
                                }
                            });
                        });
                    }
                }
            });
        }
    }


    /**
     * 分期返现抹零
     * @param orderResult
     */
    private void planRebateRecovery(RepaymentOrderResult orderResult) {
        orderResult.getRepaymentPlanResults().forEach(planResults->{
            planResults.getAdjustAmountInfoBo().forEach((componentsEnum,amountInfo)->{
                if(ComponentsEnum.FEE.equals(componentsEnum) || ComponentsEnum.WARRANTY_FEE.equals(componentsEnum)
                        || ComponentsEnum.AMOUNT.equals(componentsEnum)) {
                    amountInfo.setPostRebateValue(0);
                    amountInfo.setChangeRebateValue(-amountInfo.getPreRebateValue());
                }
            });
        });
    }

    private AdjustAmountInfoBo buildAmountComponent(Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap) {
        int preValue = 0, postValue = 0, changeValue = 0, preLeftValue = 0, postLeftValue = 0, changeLeftValue = 0, repayCouponDownValue = 0, repayCouponReverseValue = 0, reduceValue = 0, repayValue = 0;

        for (AdjustAmountInfoBo amountInfoBo : adjustAmountInfoBoMap.values()) {
            preValue += amountInfoBo.getPreValue();
            postValue += amountInfoBo.getPostValue();
            changeValue += amountInfoBo.getChangeValue();
            preLeftValue += amountInfoBo.getPreLeftValue();
            postLeftValue += amountInfoBo.getPostLeftValue();
            changeLeftValue += amountInfoBo.getChangeLeftValue();
            repayCouponDownValue += amountInfoBo.getRepayCouponDownValue();
            repayCouponReverseValue += amountInfoBo.getRepayCouponReverseValue();
            reduceValue += amountInfoBo.getReduceValue();
            repayValue += amountInfoBo.getRepayValue();
        }

        AdjustAmountInfoBo amountInfoBo = new AdjustAmountInfoBo();
        amountInfoBo.setPreValue(preValue);
        amountInfoBo.setPostValue(postValue);
        amountInfoBo.setChangeValue(changeValue);
        amountInfoBo.setPreLeftValue(preLeftValue);
        amountInfoBo.setPostLeftValue(postLeftValue);
        amountInfoBo.setChangeLeftValue(changeLeftValue);
        amountInfoBo.setRepayCouponDownValue(repayCouponDownValue);
        amountInfoBo.setRepayCouponReverseValue(repayCouponReverseValue);
        amountInfoBo.setReduceValue(reduceValue);
        amountInfoBo.setRepayValue(repayValue);
        return amountInfoBo;
    }

    public RepaymentTrialRespV3 mergeResp(RepaymentTrialRespV3 trialRespV3, List<OrderInfoBo> repayOrders, List<RepaymentDetailByDeduct> thisRepayDetails, Map<String, RepaymentOrderResult> thisOrderResultMap, List<TrialDeductBo> trialDeducts) {
        JSONObject thisRepayConfig = buildRepayConfigResp(repayOrders);
        Map<String, RepaymentOrderResult> newOrderResultMap = thisOrderResultMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, stringRepaymentOrderResultEntry -> BeanCopyUtil.depthCopy(stringRepaymentOrderResultEntry.getValue(), RepaymentOrderResult.class)));
        List<RepaymentDetailByDeduct> newRepayDetails = BeanCopyUtil.listDepthCopy(thisRepayDetails, RepaymentDetailByDeduct.class);
        if (trialRespV3 == null) {
            trialRespV3 = RepaymentTrialRespV3.builder()
                    .orderResultMap(newOrderResultMap)
                    .repaymentDetailByDeducts(newRepayDetails)
                    .repayTrialConfigsMap(thisRepayConfig)
                    .build();
        } else {
            mergeRepaymentDetail(trialRespV3.getRepaymentDetailByDeducts(), newRepayDetails,trialRespV3.getRepayTrialConfigsMap());
            mergeOrderResultMap(trialRespV3.getOrderResultMap(), newOrderResultMap,trialRespV3.getRepayTrialConfigsMap());
        }
        mergeOrderConfig(trialRespV3.getRepayTrialConfigsMap(),thisRepayConfig);
        mergeOriginalOrder(trialRespV3.getOrderResultMap(), repayOrders);
        // 试算单金额处理
        mergeDeductInfos(trialDeducts, newRepayDetails);
        return trialRespV3;
    }

    private static void mergeOrderConfig(JSONObject repayTrialConfigsMap, JSONObject thisRepayConfig) {
        repayTrialConfigsMap.putAll(thisRepayConfig);
    }

    private static void mergeOriginalOrder(Map<String, RepaymentOrderResult> thisOrderResultMap, List<OrderInfoBo> repayOrders) {
        repayOrders.forEach(orderInfoBo -> {
            if (thisOrderResultMap.containsKey(orderInfoBo.getOrderNo())) {
                RepaymentOrderResult orderResult = thisOrderResultMap.get(orderInfoBo.getOrderNo());
                orderInfoBo.setLastSettleDate(orderResult.getSettleFeeDate());
                // 原始计划重试赋值
                orderInfoBo.getOriginalStagePlanList().forEach(stagePlanInfoBo -> {
                    Map<String, RepaymentPlanResult> thisPlanResultMaps = orderResult.getRepaymentPlanResults().stream().collect(Collectors.toMap(RepaymentPlanResult::getStagePlanNo, Function.identity()));
                    if (thisPlanResultMaps.containsKey(stagePlanInfoBo.getStagePlanNo())) {
                        RepaymentPlanResult thisPlanResult = thisPlanResultMaps.get(stagePlanInfoBo.getStagePlanNo());
                        Map<ComponentsEnum, AdjustAmountInfoBo> thisAdjustAmountInfoBo = thisPlanResult.getAdjustAmountInfoBo();
                        Map<SubComponentsEnum, AdjustAmountInfoBo> thisSubAdjustAmountInfoBo = thisPlanResult.getSubAdjustAmountInfoBo();
                        mergeComponentAmt(stagePlanInfoBo, thisAdjustAmountInfoBo);
                        mergeOrigAmountInfoBo(stagePlanInfoBo.getAdjustAmountInfoBo(), thisAdjustAmountInfoBo);
                        mergeOrigAmountInfoBo(stagePlanInfoBo.getSubAdjustAmountInfoBo(), thisSubAdjustAmountInfoBo);
                        if (thisAdjustAmountInfoBo.containsKey(ComponentsEnum.FEE)) {
                            stagePlanInfoBo.setCouponFee(IntegerUtil.plus(stagePlanInfoBo.getCouponFee(), thisAdjustAmountInfoBo.get(ComponentsEnum.FEE).getRepayCouponDownValue()));
                        }
                        if (thisAdjustAmountInfoBo.containsKey(ComponentsEnum.WARRANTY_FEE)) {
                            stagePlanInfoBo.setCouponGuarFee(IntegerUtil.plus(stagePlanInfoBo.getCouponGuarFee(), thisAdjustAmountInfoBo.get(ComponentsEnum.WARRANTY_FEE).getRepayCouponDownValue()));
                        }
                        stagePlanInfoBo.setRepayScene(RepaySceneEnum.valueOf(thisPlanResult.getRepayScene()));
                        stagePlanInfoBo.setTermStatus(PlanStatusEnum.LENDING.equals(thisPlanResult.getPlanStatus()) ? TermStatus.U.name() : TermStatus.S.name());
                        if (MapUtils.isNotEmpty(thisSubAdjustAmountInfoBo)) {
                            if (thisSubAdjustAmountInfoBo.containsKey(SubComponentsEnum.WARRANTY_FEE_IN)) {
                                stagePlanInfoBo.setCouponGuarFeeIn(IntegerUtil.plus(stagePlanInfoBo.getCouponGuarFeeIn(), thisSubAdjustAmountInfoBo.get(SubComponentsEnum.WARRANTY_FEE_IN).getRepayCouponDownValue()));
                            }
                            if (thisSubAdjustAmountInfoBo.containsKey(SubComponentsEnum.WARRANTY_FEE_OUT)) {
                                stagePlanInfoBo.setCouponGuarFeeOut(IntegerUtil.plus(stagePlanInfoBo.getCouponGuarFeeIn(), thisSubAdjustAmountInfoBo.get(SubComponentsEnum.WARRANTY_FEE_OUT).getRepayCouponDownValue()));
                            }
                        }
//                        stagePlanInfoBo.setComponentAmountMap();
//                        stagePlanInfoBo.setOrderNo();
//                        stagePlanInfoBo.setPayFlag();
//                        stagePlanInfoBo.setRepaidAt();
//                        stagePlanInfoBo.setStageNo();
//                        stagePlanInfoBo.setStmtNo();
//                        stagePlanInfoBo.setStagePlanNo();
//                        stagePlanInfoBo.setRepaymentDate();
                    }
                });
            }
        });
    }

    private static void mergeDeductInfos(List<TrialDeductBo> deductRepayPlan, List<RepaymentDetailByDeduct> repaymentDetails) {
        repaymentDetails.forEach(repaymentDetail -> {
            TrialDeductBo trialDeductBo = deductRepayPlan.stream().filter(e -> e.getBizSerial().equals(repaymentDetail.getBizSerial())).findFirst().orElseThrow(CjjClientException::new);
            int allRepayAmt = repaymentDetail.getRepaymentOrderInfos().stream().mapToInt(IncomeOrderTrialFeign::getRepayAmount).sum();
            CjjClientPreconditions.isTrue(trialDeductBo.getTrialAmount() >= allRepayAmt);
            trialDeductBo.setTrialAmount(trialDeductBo.getTrialAmount() - allRepayAmt);
        });
    }

    /**
     * 原始值合并
     * - 前值、后值均赋值为上一次结果值，其他字段设0
     *
     * @param adjustAmountInfoBo
     * @param thisAdjustInfoBo
     */
    private static <T> void mergeOrigAmountInfoBo(Map<T, AdjustAmountInfoBo> adjustAmountInfoBo, Map<T, AdjustAmountInfoBo> thisAdjustInfoBo) {
        if (adjustAmountInfoBo == null || thisAdjustInfoBo == null) {
            return;
        }
        thisAdjustInfoBo.forEach((componentsEnum, thisAmountInfoBo) -> {
            if (adjustAmountInfoBo.containsKey(componentsEnum)) {
                AdjustAmountInfoBo amountInfoBo = adjustAmountInfoBo.get(componentsEnum);
                amountInfoBo.setPreValue(thisAmountInfoBo.getPostValue());
                amountInfoBo.setPreLeftValue(thisAmountInfoBo.getPostLeftValue());
                amountInfoBo.setPreRebateValue(thisAmountInfoBo.getPostRebateValue());
                amountInfoBo.setPostValue(thisAmountInfoBo.getPostValue());
                amountInfoBo.setPostLeftValue(thisAmountInfoBo.getPostLeftValue());
                amountInfoBo.setPostRebateValue(thisAmountInfoBo.getPostRebateValue());
                amountInfoBo.setRepayValue(0);
                amountInfoBo.setChangeValue(0);
                amountInfoBo.setChangeLeftValue(0);
                amountInfoBo.setChangeRebateValue(0);
                amountInfoBo.setReduceValue(0);
                amountInfoBo.setRepayCouponDownValue(0);
            } else {
                adjustAmountInfoBo.put(componentsEnum, BeanCopyUtil.depthCopy(thisAmountInfoBo, AdjustAmountInfoBo.class));
            }
        });
    }

    private static void mergeComponentAmt(StagePlanInfoBo stagePlanInfoBo, Map<ComponentsEnum, AdjustAmountInfoBo> thisAdjustAmountInfoBo) {
        Map<ComponentsEnum, ComponentAmount> componentAmountMap = stagePlanInfoBo.getComponentAmountMap();
        thisAdjustAmountInfoBo.forEach((key, value) -> {
            if (componentAmountMap.containsKey(key)) {
                ComponentAmount componentAmount = componentAmountMap.get(key);
                componentAmount.setAmount(value.getPostValue());
                componentAmount.setLeftAmount(value.getPostLeftValue());
                componentAmount.setLeftRebateAmt(IntegerUtil.plus(componentAmount.getLeftRebateAmt(), value.getChangeRebateValue()));
                componentAmount.setSchdTotRebateAmt(value.getPostRebateValue());
            } else {
                componentAmountMap.put(key,
                        ComponentAmount.builder()
                                .amount(value.getPostValue())
                                .leftAmount(value.getPostLeftValue())
                                .leftRebateAmt(value.getChangeRebateValue())
                                .schdTotRebateAmt(value.getChangeRebateValue())
                                .build()
                );
            }
        });
    }

    private static void mergeOrderResultMap(Map<String, RepaymentOrderResult> orderResultMap, Map<String, RepaymentOrderResult> thisOrderResultMap, JSONObject repayTrialConfigsMap) {
        thisOrderResultMap.forEach((billNo, thisOrderResult) -> {
            if (orderResultMap.containsKey(billNo)) {
                RepaymentOrderResult orderResult = orderResultMap.get(billNo);
                // 分期信息合并
                mergePlanResults(orderResult.getRepaymentPlanResults(), thisOrderResult.getRepaymentPlanResults());
                OrderConfigsBo orderConfigsBo = repayTrialConfigsMap.getObject(billNo, OrderConfigsBo.class);
                orderResult.setRepayTxnModel(orderConfigsBo.getRepayTxnModel());
                orderResult.setSettleFeeDate(thisOrderResult.getSettleFeeDate());
                orderResult.setRecalculateStagePlan(thisOrderResult.isRecalculateStagePlan());
                orderResult.setEarlySettleType(thisOrderResult.getEarlySettleType());
                orderResult.setRepayAmount(IntegerUtil.plus(orderResult.getRepayAmount(), thisOrderResult.getRepayAmount()));
                orderResult.setCouponReduceValue(IntegerUtil.plus(orderResult.getCouponReduceValue(), thisOrderResult.getCouponReduceValue()));
                orderResult.setRebateValue(IntegerUtil.plus(orderResult.getRebateValue(), thisOrderResult.getRebateValue()));
                orderResult.setRealTotPrincipal(IntegerUtil.plus(orderResult.getRealTotPrincipal(), thisOrderResult.getRealTotPrincipal()));
                orderResult.setRealTotFee(IntegerUtil.plus(orderResult.getRealTotFee(), thisOrderResult.getRealTotFee()));
                orderResult.setRealTotWarrantyFee(IntegerUtil.plus(orderResult.getRealTotWarrantyFee(), thisOrderResult.getRealTotWarrantyFee()));
                orderResult.setRealTotAmcFee(IntegerUtil.plus(orderResult.getRealTotAmcFee(), thisOrderResult.getRealTotAmcFee()));
                orderResult.setRealTotEarlySettleFee(IntegerUtil.plus(orderResult.getRealTotEarlySettleFee(), thisOrderResult.getRealTotEarlySettleFee()));
                orderResult.setRealTotLateFee(IntegerUtil.plus(orderResult.getRealTotLateFee(), thisOrderResult.getRealTotLateFee()));
                orderResult.setRealTotInterest(IntegerUtil.plus(orderResult.getRealTotInterest(), thisOrderResult.getRealTotInterest()));
                orderResult.setRealTotCompoundInterest(IntegerUtil.plus(orderResult.getRealTotCompoundInterest(), thisOrderResult.getRealTotCompoundInterest()));
                orderResult.setRealTotMerchantFee(IntegerUtil.plus(orderResult.getRealTotMerchantFee(), thisOrderResult.getRealTotMerchantFee()));
//                orderResult.setOrderNo();
//                orderResult.setOrderLimitAmt();
//                orderResult.setRefundAmount();
//                orderResult.setTotalStage();
//                orderResult.setRechargeType();
//                orderResult.setOrderSettleRate();
            } else {
                orderResultMap.put(billNo, BeanCopyUtil.depthCopy(thisOrderResult, RepaymentOrderResult.class));
            }
        });
    }


    private static void mergePlanResults(List<RepaymentPlanResult> repaymentPlanResults, List<RepaymentPlanResult> thisPlanResults) {
        Map<String, RepaymentPlanResult> planResultMapByTermId = repaymentPlanResults.stream().collect(Collectors.toMap(RepaymentPlanResult::getStagePlanNo, Function.identity()));

        thisPlanResults.forEach(thisPlanResult -> {
            if (planResultMapByTermId.containsKey(thisPlanResult.getStagePlanNo())) {
                RepaymentPlanResult repaymentPlanResult = planResultMapByTermId.get(thisPlanResult.getStagePlanNo());
                // 同一分期不应该在多个还款场景下同时有还款金额
                CjjClientPreconditions.isFalse(repaymentPlanResult.getRepayAmount() > 0 && thisPlanResult.getRepayAmount() > 0, ErrorCode.ERR_REPAY_REPAY_PLAN_MULTI_SCENE);
                mergeAmountInfoBo(repaymentPlanResult.getAdjustAmountInfoBo(), thisPlanResult.getAdjustAmountInfoBo());
                mergeAmountInfoBo(repaymentPlanResult.getSubAdjustAmountInfoBo(), thisPlanResult.getSubAdjustAmountInfoBo());
                repaymentPlanResult.setRepayAmount(thisPlanResult.getRepayAmount());
                repaymentPlanResult.setPlanStatus(thisPlanResult.getPlanStatus());
                repaymentPlanResult.setAmount(thisPlanResult.getAmount());
                repaymentPlanResult.setLeftAmount(thisPlanResult.getLeftAmount());
                repaymentPlanResult.setRechargeType(thisPlanResult.getRechargeType());
                repaymentPlanResult.setRepayScene(thisPlanResult.getRepayScene());
//                repaymentPlanResult.setStageNo(thisPlanResult.getStageNo());
//                repaymentPlanResult.setStmtNo();
//                repaymentPlanResult.setStagePlanNo();
//                repaymentPlanResult.setPmtDueDate(thisPlanResult.getPmtDueDate());
            } else {
                repaymentPlanResults.add(BeanCopyUtil.depthCopy(thisPlanResult, RepaymentPlanResult.class));
            }
        });
    }


    private static void mergeRepaymentDetail(List<RepaymentDetailByDeduct> repaymentDetailByDeducts, List<RepaymentDetailByDeduct> thisRepayDetailByDeducts, JSONObject repayTrialConfigsMap) {
        Map<String, RepaymentDetailByDeduct> repaymentDetailByDeductMap = repaymentDetailByDeducts.stream().collect(Collectors.toMap(RepaymentDetailByDeduct::getBizSerial, Function.identity()));
        thisRepayDetailByDeducts.forEach(thisDetail -> {
            if (repaymentDetailByDeductMap.containsKey(thisDetail.getBizSerial())) {
                RepaymentDetailByDeduct repaymentDetailByDeduct = repaymentDetailByDeductMap.get(thisDetail.getBizSerial());
                repaymentDetailByDeduct.setCouponUseAmount(IntegerUtil.plus(repaymentDetailByDeduct.getCouponUseAmount(), thisDetail.getCouponUseAmount()));
                mergeIncomeOrderDetail(repaymentDetailByDeduct.getRepaymentOrderInfos(), thisDetail.getRepaymentOrderInfos(), repayTrialConfigsMap);
            } else {
                repaymentDetailByDeducts.add(BeanCopyUtil.depthCopy(thisDetail, RepaymentDetailByDeduct.class));
            }
        });
    }

    private static void mergeIncomeOrderDetail(List<IncomeOrderTrialFeign> incomeOrderDetails, List<IncomeOrderTrialFeign> thisIncomeOrderDetails, JSONObject repayTrialConfigsMap) {
        Map<String, IncomeOrderTrialFeign> incomeOrderDetailMap = incomeOrderDetails.stream().collect(Collectors.toMap(IncomeOrderTrialFeign::getBillNo, Function.identity()));
        thisIncomeOrderDetails.forEach(thisIncomeOrderDetail -> {
            if (incomeOrderDetailMap.containsKey(thisIncomeOrderDetail.getBillNo())) {
                IncomeOrderTrialFeign incomeOrderTrialFeign = incomeOrderDetailMap.get(thisIncomeOrderDetail.getBillNo());
                mergeIncomePlans(incomeOrderTrialFeign.getIncomePlanTrialList(), thisIncomeOrderDetail.getIncomePlanTrialList());
                incomeOrderTrialFeign.setAmount(thisIncomeOrderDetail.getAmount());
                incomeOrderTrialFeign.setCurrentSettleDate(thisIncomeOrderDetail.getCurrentSettleDate());
                incomeOrderTrialFeign.setLastSettlePaidInt(thisIncomeOrderDetail.getLastSettlePaidInt());
                incomeOrderTrialFeign.setLeftAmount(thisIncomeOrderDetail.getLeftAmount());
                incomeOrderTrialFeign.setLastSettlePaidGuarFee(thisIncomeOrderDetail.getLastSettlePaidGuarFee());
                OrderConfigsBo orderConfigsBo = repayTrialConfigsMap.getObject(thisIncomeOrderDetail.getBillNo(), OrderConfigsBo.class);
                incomeOrderTrialFeign.setRepayTxnModel(orderConfigsBo.getRepayTxnModel().name());
                incomeOrderTrialFeign.setRepayAmount(IntegerUtil.plus(incomeOrderTrialFeign.getRepayAmount(), thisIncomeOrderDetail.getRepayAmount()));
                incomeOrderTrialFeign.setEarlySettleAmount(IntegerUtil.plus(incomeOrderTrialFeign.getEarlySettleAmount(), thisIncomeOrderDetail.getEarlySettleAmount()));
            } else {
                incomeOrderDetails.add(BeanCopyUtil.depthCopy(thisIncomeOrderDetail, IncomeOrderTrialFeign.class));
            }
        });

    }
    private static void mergeIncomePlans(List<IncomePlanTrialFeign> incomePlanTrialList, List<IncomePlanTrialFeign> thisIncomePlanTrialList) {
        Map<String, IncomePlanTrialFeign> incomePlanTrialFeignMap = incomePlanTrialList.stream().collect(Collectors.toMap(IncomePlanTrialFeign::getTermId, Function.identity()));
        thisIncomePlanTrialList.forEach(thisIncomePlan -> {
            if (incomePlanTrialFeignMap.containsKey(thisIncomePlan.getTermId())) {
                IncomePlanTrialFeign incomePlanTrialFeign = incomePlanTrialFeignMap.get(thisIncomePlan.getTermId());
                // 同一分期不应该在多个还款场景下同时有还款金额
                CjjClientPreconditions.isFalse(incomePlanTrialFeign.getRepayAmount() > 0 && thisIncomePlan.getRepayAmount() > 0, ErrorCode.ERR_REPAY_REPAY_PLAN_MULTI_SCENE);
                incomePlanTrialFeign.setRepayAmount(IntegerUtil.plus(incomePlanTrialFeign.getRepayAmount(), thisIncomePlan.getRepayAmount()));
                incomePlanTrialFeign.setAmount(thisIncomePlan.getAmount());
                incomePlanTrialFeign.setLeftAmount(thisIncomePlan.getAmount());
                incomePlanTrialFeign.setRepayScene(thisIncomePlan.getRepayScene());
                mergeIncomeAmountInfoBo(incomePlanTrialFeign.getAdjustAmountInfoMap(), thisIncomePlan.getAdjustAmountInfoMap());
                mergeIncomeAmountInfoBo(incomePlanTrialFeign.getSubAdjustAmountInfoMap(), thisIncomePlan.getSubAdjustAmountInfoMap());
            }else {
                incomePlanTrialList.add(BeanCopyUtil.depthCopy(thisIncomePlan, IncomePlanTrialFeign.class));
            }
        });
    }

    /**
     * result明细合并
     * 前值不变，后值覆盖，调整值累加；还款值相加（不应该出现还款值同时大于0场景）
     *
     * @param adjustAmountInfoBo
     * @param thisAdjustInfoBo
     */
    private static <T> void mergeAmountInfoBo(Map<T, AdjustAmountInfoBo> adjustAmountInfoBo, Map<T, AdjustAmountInfoBo> thisAdjustInfoBo) {
        if (adjustAmountInfoBo == null) {
            return;
        }
        thisAdjustInfoBo.forEach((componentsEnum, thisAmountInfoBo) -> {
            if (adjustAmountInfoBo.containsKey(componentsEnum)) {
                AdjustAmountInfoBo amountInfoBo = adjustAmountInfoBo.get(componentsEnum);
                amountInfoBo.setPostValue(thisAmountInfoBo.getPostValue());
                amountInfoBo.setPostLeftValue(thisAmountInfoBo.getPostLeftValue());
                amountInfoBo.setPostRebateValue(thisAmountInfoBo.getPostRebateValue());
                amountInfoBo.setRepayValue(IntegerUtil.plus(amountInfoBo.getRepayValue(), thisAmountInfoBo.getRepayValue()));
                amountInfoBo.setChangeValue(IntegerUtil.plus(amountInfoBo.getChangeValue(), thisAmountInfoBo.getChangeValue()));
                amountInfoBo.setChangeLeftValue(IntegerUtil.plus(amountInfoBo.getChangeLeftValue(), thisAmountInfoBo.getChangeLeftValue()));
                amountInfoBo.setChangeRebateValue(IntegerUtil.plus(amountInfoBo.getChangeRebateValue(), thisAmountInfoBo.getChangeRebateValue()));
                amountInfoBo.setReduceValue(IntegerUtil.plus(amountInfoBo.getReduceValue(), thisAmountInfoBo.getReduceValue()));
                amountInfoBo.setRepayCouponDownValue(IntegerUtil.plus(amountInfoBo.getRepayCouponDownValue(),thisAmountInfoBo.getRepayCouponDownValue()));
            } else {
                adjustAmountInfoBo.put(componentsEnum, BeanCopyUtil.depthCopy(thisAmountInfoBo, AdjustAmountInfoBo.class));
            }
        });
    }

    /**
     * 入账明细赋值
     * 前值/后值覆盖，调整值累加；还款值相加（不应该出现还款值同时大于0场景）
     *
     * @param adjustAmountInfoBo
     * @param thisAdjustInfoBo
     */
    private static <T> void mergeIncomeAmountInfoBo(Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoBo, Map<String, AdjustAmountInfoBoFeign> thisAdjustInfoBo) {
        if (adjustAmountInfoBo == null) {
            return;
        }
        thisAdjustInfoBo.forEach((componentsEnum, thisAmountInfoBo) -> {
            if (adjustAmountInfoBo.containsKey(componentsEnum)) {
                AdjustAmountInfoBoFeign amountInfoBo = adjustAmountInfoBo.get(componentsEnum);
                amountInfoBo.setPreValue(thisAmountInfoBo.getPreValue());
                amountInfoBo.setPreLeftValue(thisAmountInfoBo.getPreLeftValue());
                amountInfoBo.setPreRebateValue(thisAmountInfoBo.getPreRebateValue());
                amountInfoBo.setPostValue(thisAmountInfoBo.getPostValue());
                amountInfoBo.setPostLeftValue(thisAmountInfoBo.getPostLeftValue());
                amountInfoBo.setPostRebateValue(thisAmountInfoBo.getPostRebateValue());
                amountInfoBo.setRepayValue(IntegerUtil.plus(amountInfoBo.getRepayValue(), thisAmountInfoBo.getRepayValue()));
                amountInfoBo.setChangeValue(IntegerUtil.plus(amountInfoBo.getChangeValue(), thisAmountInfoBo.getChangeValue()));
                amountInfoBo.setChangeLeftValue(IntegerUtil.plus(amountInfoBo.getChangeLeftValue(), thisAmountInfoBo.getChangeLeftValue()));
                amountInfoBo.setChangeRebateValue(IntegerUtil.plus(amountInfoBo.getChangeRebateValue(), thisAmountInfoBo.getChangeRebateValue()));
                amountInfoBo.setReduceValue(IntegerUtil.plus(amountInfoBo.getReduceValue(), thisAmountInfoBo.getReduceValue()));
                amountInfoBo.setRepayCouponDownValue(IntegerUtil.plus(amountInfoBo.getRepayCouponDownValue(),thisAmountInfoBo.getRepayCouponDownValue()));
            } else {
                adjustAmountInfoBo.put(componentsEnum, BeanCopyUtil.depthCopy(thisAmountInfoBo, AdjustAmountInfoBoFeign.class));
            }
        });
    }

    public static JSONObject buildRepayConfigResp(List<OrderInfoBo> orderBoList) {
        JSONObject repayTrialConfigs = new JSONObject();
        orderBoList.forEach(orderBo -> {
            repayTrialConfigs.put(orderBo.getOrderNo(), orderBo.getRepayTrialOrderConfigs());
        });
        return repayTrialConfigs;
    }
}
