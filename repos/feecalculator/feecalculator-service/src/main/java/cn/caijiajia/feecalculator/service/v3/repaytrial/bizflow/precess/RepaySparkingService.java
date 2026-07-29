package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.util.preconditions.CjjClientPreconditions;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.*;
import cn.caijiajia.feecalculator.common.v3.bo.ComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.feecalculator.common.v4.bo.StmtRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.LogUtil;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.methord.BizFlowEarlySettleFactory;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RepaySparkingService {
    @Autowired
    private Configs configs;

    public RepayInputBo buildRepayInputBo(String logId,
                                          BizFlowRepaymentTrialBo repaymentTrialBo,
                                          RepayCoupon repayCoupon,
                                          boolean bill) {
        String logKey = LogUtil.logKey("repaySparkingIn ", logId);
        List<OrderInfoBo> inputOrderList = buildInputOrderList(repaymentTrialBo.getOrderList());
        setEarlyFlag(repaymentTrialBo, inputOrderList);
        RepayInputBo repay = RepayInputBo.builder().orderList(inputOrderList)
                .trialDeducts(repaymentTrialBo.getTrialDeducts())
                .repayCoupon(repayCoupon)
                .isBill(bill)
                .repayDate(repaymentTrialBo.getRepayDate())
                .build();

        LogUtil.logBase64(log, configs.getLogFlag().getRepaySparkingIn(), logKey,
                LogUtil.buildSparkingIn("REPAY", repay));
        return repay;
    }

    /**
     * 构建策略入参
     *
     * @param thisRepayOrders
     * @return
     */
    public List<OrderInfoBo> buildInputOrderList(List<OrderInfoBo> thisRepayOrders) {
        return thisRepayOrders.stream().map(orderInfoBo -> {
            // AMC模式，映射为保费、双保费模式进行试算
            if (orderInfoBo.isWhetherAmc()) {
                OrderInfoBo inputOrder = BeanCopyUtil.depthCopy(orderInfoBo, OrderInfoBo.class);
                if (inputOrder.getRepayTrialOrderConfigs().isContainWarranty()) {
                    // 有保费场景，映射为双保费模式进行计算
                    amcToDoubleWarranty(inputOrder);
                } else {
                    // 无保费场景,映射为保费模式进行计算
                    amcToWarranty(inputOrder);
                }
                return inputOrder;
            }
            return orderInfoBo;
        }).collect(Collectors.toList());
    }

    private static void amcToDoubleWarranty(OrderInfoBo inputOrder) {
        CjjClientPreconditions.checkArgument(CollectionUtils.isEmpty(inputOrder.getSubComponentType()), ErrorCode.ERR_CONFIG_AMC_AND_SUB_WARRANTY);
        inputOrder.setSubComponentType(Lists.newArrayList(ComponentsEnum.WARRANTY_FEE.name()));
        inputOrder.setWarrantyPointcut(inputOrder.getAmcFeePointCut());
        inputOrder.getOriginalStagePlanList().forEach(stagePlanInfoBo -> {
            // AMC金额 -》 保2
            // 保费 -》 保1
            // AMC金额 + 保费 》保费
            Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = stagePlanInfoBo.getAdjustAmountInfoBo();
            AdjustAmountInfoBo warranty = adjustAmountInfoBo.get(ComponentsEnum.WARRANTY_FEE);
            AdjustAmountInfoBo amcFee = adjustAmountInfoBo.get(ComponentsEnum.AMC_FEE);
            AdjustAmountInfoBo newWarranty = mergeAdjustAmountInfoBo(warranty, amcFee);
            adjustAmountInfoBo.put(ComponentsEnum.WARRANTY_FEE, newWarranty);
            adjustAmountInfoBo.remove(ComponentsEnum.AMC_FEE);

            Map<SubComponentsEnum, AdjustAmountInfoBo> subAdjustAmountInfoBo = Maps.newHashMap();
            subAdjustAmountInfoBo.put(SubComponentsEnum.WARRANTY_FEE_OUT, amcFee);
            subAdjustAmountInfoBo.put(SubComponentsEnum.WARRANTY_FEE_IN, warranty);
            stagePlanInfoBo.setSubAdjustAmountInfoBo(subAdjustAmountInfoBo);

            stagePlanInfoBo.setCouponGuarFeeOut(stagePlanInfoBo.getCouponAmcFee());
            stagePlanInfoBo.setCouponGuarFeeIn(stagePlanInfoBo.getCouponGuarFee());
            stagePlanInfoBo.setCouponGuarFee(IntegerUtil.plus(stagePlanInfoBo.getCouponAmcFee(), stagePlanInfoBo.getCouponGuarFee()));

            Map<ComponentsEnum, ComponentAmount> componentAmountMap = stagePlanInfoBo.getComponentAmountMap();
            ComponentAmount warrantyComponentAmount = componentAmountMap.get(ComponentsEnum.WARRANTY_FEE);
            ComponentAmount amcFeeComponentAmount = componentAmountMap.get(ComponentsEnum.AMC_FEE);
            ComponentAmount newWarrantyComponentAmount = mergeComponentAmount(warrantyComponentAmount, amcFeeComponentAmount);
            componentAmountMap.put(ComponentsEnum.WARRANTY_FEE, newWarrantyComponentAmount);
            componentAmountMap.remove(ComponentsEnum.AMC_FEE);
        });
    }

    private static void amcToWarranty(OrderInfoBo inputOrder) {
        inputOrder.getRepayTrialOrderConfigs().setCapitalIrr(inputOrder.getAmcFeePointCut());
        inputOrder.getOriginalStagePlanList().forEach(stagePlanInfoBo -> {
            // AMC金额 -》 保费
            Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = stagePlanInfoBo.getAdjustAmountInfoBo();
            AdjustAmountInfoBo amcFee = adjustAmountInfoBo.get(ComponentsEnum.AMC_FEE);
            AdjustAmountInfoBo newWarranty = mergeAdjustAmountInfoBo(null, amcFee);
            adjustAmountInfoBo.put(ComponentsEnum.WARRANTY_FEE, newWarranty);
            adjustAmountInfoBo.remove(ComponentsEnum.AMC_FEE);

            stagePlanInfoBo.setCouponGuarFee(stagePlanInfoBo.getCouponAmcFee());

            Map<ComponentsEnum, ComponentAmount> componentAmountMap = stagePlanInfoBo.getComponentAmountMap();
            ComponentAmount amcFeeComponentAmount = componentAmountMap.get(ComponentsEnum.AMC_FEE);
            ComponentAmount newWarrantyComponentAmount = mergeComponentAmount(null, amcFeeComponentAmount);
            componentAmountMap.put(ComponentsEnum.WARRANTY_FEE, newWarrantyComponentAmount);
            componentAmountMap.remove(ComponentsEnum.AMC_FEE);
        });
    }

    private static ComponentAmount mergeComponentAmount(ComponentAmount warrantyComponentAmount, ComponentAmount amcFeeComponentAmount) {
        warrantyComponentAmount = ObjectUtils.defaultIfNull(warrantyComponentAmount, new ComponentAmount());
        amcFeeComponentAmount = ObjectUtils.defaultIfNull(amcFeeComponentAmount, new ComponentAmount());
        return ComponentAmount.builder()
                .amount(IntegerUtil.plus(warrantyComponentAmount.getAmount(), amcFeeComponentAmount.getAmount()))
                .leftAmount(IntegerUtil.plus(warrantyComponentAmount.getLeftAmount(), amcFeeComponentAmount.getLeftAmount()))
                .schdTotRebateAmt(IntegerUtil.plus(warrantyComponentAmount.getSchdTotRebateAmt(), amcFeeComponentAmount.getSchdTotRebateAmt()))
                .leftRebateAmt(IntegerUtil.plus(warrantyComponentAmount.getLeftRebateAmt() ,amcFeeComponentAmount.getLeftRebateAmt()))
                .build();
    }

    private static AdjustAmountInfoBo mergeAdjustAmountInfoBo(AdjustAmountInfoBo warranty, AdjustAmountInfoBo amcFee) {
        warranty = ObjectUtils.defaultIfNull(warranty, new AdjustAmountInfoBo());
        amcFee = ObjectUtils.defaultIfNull(amcFee, new AdjustAmountInfoBo());
        return AdjustAmountInfoBo.builder()
                .preValue(warranty.getPreValue() + amcFee.getPreValue())
                .postValue(warranty.getPostValue() + amcFee.getPostValue())
                .changeValue(warranty.getChangeValue() + amcFee.getChangeValue())
                .preLeftValue(warranty.getPreLeftValue() + amcFee.getPreLeftValue())
                .postLeftValue(warranty.getPreLeftValue() + amcFee.getPreLeftValue())
                .changeLeftValue(warranty.getChangeLeftValue() + amcFee.getChangeLeftValue())
                .preRebateValue(warranty.getPreRebateValue() + amcFee.getPreRebateValue())
                .postRebateValue(warranty.getPostRebateValue() + amcFee.getPostRebateValue())
                .changeRebateValue(warranty.getChangeRebateValue() + amcFee.getChangeRebateValue())
                .reduceValue(warranty.getReduceValue() + amcFee.getReduceValue())
                .repayCouponDownValue(warranty.getRepayCouponDownValue() + amcFee.getRepayCouponDownValue())
                .repayCouponReverseValue(warranty.getRepayCouponReverseValue() + amcFee.getRepayCouponReverseValue())
                .repayValue(warranty.getRepayValue() + amcFee.getRepayValue())
                .build();
    }

    public RepayInputBo buildRepayInputBo(StmtRepayBizFlowContextV4 billRepayBizFlowContext,
                                          boolean bill) {
        return RepayInputBo.builder()
                .orderList(billRepayBizFlowContext.getThisRepayOrders())
                .trialDeducts(billRepayBizFlowContext.getTrialDeducts())
                .repayCoupon(billRepayBizFlowContext.getRepayCoupon())
                .isBill(bill)
                .repayDate(billRepayBizFlowContext.getRepayDate())
                .build();
    }

    public Map<String, List<StagePlanInfoBo>> processRepayOutputBo(String logId,
                                                                   List<OrderInfoBo> orderList,
                                                                   RepayOutputBo repayOutputBo) {
        Map<String, String> orderMap = new HashMap<>();
        List<SparklOrderInfoBo> orderInfoBos = repayOutputBo.getOrderInfo();
        if (CollectionUtils.isNotEmpty(orderInfoBos)) {
            orderInfoBos.forEach(
                    orderOutPut -> orderList.stream()
                            .filter(origin -> orderOutPut.getOrderNo().equals(origin.getOrderNo()))
                            .forEach(orderInfoBo -> {
                                if ((RepayTxnModel.RepayPeriod.EARLY == orderInfoBo.getRepayPeriod() && RepayTxnModel.RepayCount.SINGLE == orderInfoBo.getRepayCount())) {
                                    orderInfoBo.setEarlySettleType(EarlySettleTypeEnum.NOT_EARLY_SETTLE);
                                } else {
                                    orderInfoBo.setEarlySettleType(EarlySettleTypeEnum.valueOf(orderOutPut.getEarlySettleType()));
                                }
                                RepayTxnModel.RepayResult repayResult = StringUtil.isBlank(orderOutPut.getRepayResult()) ? null : RepayTxnModel.RepayResult.valueOf(orderOutPut.getRepayResult());
                                orderInfoBo.setRepayResult(repayResult);

                                if (StringUtil.isNotEmpty(orderOutPut.getStrategyEnum())) {
                                    orderInfoBo.setStrategyEnum(SparklingTrailStrategyEnum.valueOf(orderOutPut.getStrategyEnum()));
                                }
                                //分期过滤，灵活还款产品，分期不过滤
                                EarlySettleFeeRuleEnum earlySettleFeeRule = orderInfoBo.getRepayTrialOrderConfigs().getEarlySettleFeeRule();
                                orderMap.put(orderInfoBo.getOrderNo(), earlySettleFeeRule.name());
                                orderInfoBo.setRecalcSettleFeeDate(orderOutPut.getSettleFeeDate());
                            }));

        }

        //还款金额分配到分期
        Map<String, List<StagePlanInfoBo>> deductRepayPlan = new HashedMap();
        List<SparklDeductInfoBo> deductInfoBos = repayOutputBo.getDeduct();
        if (CollectionUtils.isNotEmpty(deductInfoBos)) {
            deductInfoBos.forEach(f -> {
                //去除sparking返回的不需要的成分
                f.getRepayPlanList().forEach(stagePlanInfoBo -> {
                    if (MapUtils.isNotEmpty(stagePlanInfoBo.getAdjustAmountInfoBo())) {
                        //更新AMOUNT
                        AdjustAmountInfoBo amount = getAmount(stagePlanInfoBo.getAdjustAmountInfoBo());

                        //移除成分
                        List<ComponentsEnum> data = stagePlanInfoBo.getAdjustAmountInfoBo().keySet().stream()
                                .filter(it -> stagePlanInfoBo.getAdjustAmountInfoBo().get(it).adjEmpty()).collect(Collectors.toList());
                        data.add(ComponentsEnum.MERCHANT_FEE);

                        String earlySettleFeeRule = orderMap.get(stagePlanInfoBo.getOrderNo());
                        // 灵活还款时不过滤未调整分期
                        if (!Objects.equals(earlySettleFeeRule, EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY.name())) {
                            data.forEach(it -> stagePlanInfoBo.getAdjustAmountInfoBo().remove(it));
                        }
                        if (!stagePlanInfoBo.getAdjustAmountInfoBo().isEmpty()) {
                            stagePlanInfoBo.getAdjustAmountInfoBo().put(ComponentsEnum.AMOUNT, amount);
                        }
                    }
                });

                List<StagePlanInfoBo> list = f.getRepayPlanList().stream()
                        .filter(it -> filterData(it.getAdjustAmountInfoBo())).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(list)) {
                    deductRepayPlan.put(f.getBizSerial(), list);
                }
            });
        }
        String logKey = LogUtil.logKey("repaySparkingOut ", logId);
        LogUtil.logBase64(log, configs.getLogFlag().getRepaySparkingOut(), logKey, repayOutputBo);

        // AMC借据试算结果处理；
        dealAmcTrialResult(orderList, deductRepayPlan);
        return deductRepayPlan;
    }

    private void dealAmcTrialResult(List<OrderInfoBo> orderList, Map<String, List<StagePlanInfoBo>> deductRepayPlan) {
        deductRepayPlan.values().forEach(stagePlanInfoBos -> {
            stagePlanInfoBos.forEach(stagePlanInfoBo -> {
                OrderInfoBo orderInfoBo = orderList.stream().filter(it -> it.getOrderNo().equals(stagePlanInfoBo.getOrderNo())).findFirst().orElseThrow(() -> new RuntimeException("订单不存在"));
                // AMC模式，试算结果特殊处理
                if (orderInfoBo.isWhetherAmc()) {
                    if (orderInfoBo.getRepayTrialOrderConfigs().isContainWarranty()) {
                        // 保2 -》AMC金额
                        // 保1 -》保费
                        // 双保费金额 -》空
                        Map<SubComponentsEnum, AdjustAmountInfoBo> subAdjustAmountInfoBo = stagePlanInfoBo.getSubAdjustAmountInfoBo();
                        AdjustAmountInfoBo warrantyIn = subAdjustAmountInfoBo.get(SubComponentsEnum.WARRANTY_FEE_IN);
                        AdjustAmountInfoBo warrantyOut = subAdjustAmountInfoBo.get(SubComponentsEnum.WARRANTY_FEE_OUT);
                        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = stagePlanInfoBo.getAdjustAmountInfoBo();
                        adjustAmountInfoBo.put(ComponentsEnum.WARRANTY_FEE, warrantyIn);
                        adjustAmountInfoBo.put(ComponentsEnum.AMC_FEE, warrantyOut);
                        stagePlanInfoBo.setSubAdjustAmountInfoBo(null);
                    } else {
                        // 保费 -》AMC金额
                        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = stagePlanInfoBo.getAdjustAmountInfoBo();
                        AdjustAmountInfoBo warranty = adjustAmountInfoBo.get(ComponentsEnum.WARRANTY_FEE);
                        if (warranty != null) {
                            adjustAmountInfoBo.put(ComponentsEnum.AMC_FEE, warranty);
                        }
                        adjustAmountInfoBo.remove(ComponentsEnum.WARRANTY_FEE);
                    }
                }
            });
        });
    }

    private boolean filterData(Map<ComponentsEnum, AdjustAmountInfoBo> map) {
        if (MapUtils.isEmpty(map)) {
            return false;
        }
        if (map.size() == 1 && map.containsKey(ComponentsEnum.AMOUNT)) {
            return false;
        }
        return true;
    }

    private void setEarlyFlag(BizFlowRepaymentTrialBo repaymentTrialBo, List<OrderInfoBo> orderList) {
        orderList.forEach(orderInfoBo -> orderInfoBo.setIsEarlySettle(BizFlowEarlySettleFactory.isEarlySettleOrder(orderInfoBo, repaymentTrialBo.getRepayDate())));
    }

    private AdjustAmountInfoBo getAmount(Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo) {
        Integer preValue = 0;
        Integer postValue = 0;
        Integer changeValue = 0;
        Integer preLeftValue = 0;
        Integer postLeftValue = 0;
        Integer changeLeftValue = 0;
        Integer repayCouponDownValue = 0;
        Integer repayCouponReverseValue = 0;
        Integer preRebateValue = 0;
        Integer postRebateValue = 0;
        Integer changeRebateValue = 0;
        Integer reduceValue = 0;
        Integer repayValue = 0;
        for (AdjustAmountInfoBo info : adjustAmountInfoBo.values()) {
            preValue += info.getPreValue();
            postValue += info.getPostValue();
            changeValue += info.getChangeValue();
            preLeftValue += info.getPreLeftValue();
            postLeftValue += info.getPostLeftValue();
            changeLeftValue += info.getChangeLeftValue();
            repayCouponDownValue += info.getRepayCouponDownValue();
            repayCouponReverseValue += info.getRepayCouponReverseValue();
            preRebateValue += info.getPreRebateValue();
            postRebateValue += info.getPostRebateValue();
            changeRebateValue += info.getChangeRebateValue();
            reduceValue += info.getReduceValue();
            repayValue += info.getRepayValue();
        }
        return AdjustAmountInfoBo.builder()
                .preValue(preValue)
                .postValue(postValue)
                .changeValue(changeValue)
                .preLeftValue(preLeftValue)
                .postLeftValue(postLeftValue)
                .changeLeftValue(changeLeftValue)
                .repayCouponDownValue(repayCouponDownValue)
                .repayCouponReverseValue(repayCouponReverseValue)
                .preRebateValue(preRebateValue)
                .postRebateValue(postRebateValue)
                .changeRebateValue(changeRebateValue)
                .reduceValue(reduceValue)
                .repayValue(repayValue).build();
    }

    public RepayOutputBo getRepayOutputBo(Map<String, Object> facts) {
        JSONObject repay = JSONObject.parseObject(facts.get("OUTPUT").toString()).getJSONObject("REPAY");
        RepayOutputBo outputBo = JSONObject.parseObject(repay.toJSONString(), RepayOutputBo.class);
        outputBo.getOrderInfo().forEach(sparklOrderInfoBo -> sparklOrderInfoBo.setSettleFeeDate(DateUtil.hEngineDate(sparklOrderInfoBo.getSettleFeeDate())));
        return outputBo;
    }
}
