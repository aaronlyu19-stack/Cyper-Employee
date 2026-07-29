package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.BankComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.feecalculator.common.v3.bo.TrialDeductBo;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentOrderV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentPlanResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.domain.bo.LogMonitorBo;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.log.LogMonitorUtils;
import cn.caijiajia.feecalculator.service.v3.repaytrial.OrderService;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 1。 构建orderResultMap
 * 2。 过滤无需返回的repaymentDetailByDeducts
 * @author zhangxin
 * @date 2021-01-21 14:17
 */
@Slf4j
@Service("P10005")
public class RepayTrialBizFlowP10005Service extends BaseOrderRepayTrialBizFlowProcess {

    // 是否包含协商还款订单
    public static final String CONTAIN_NEGOTIATE_ORDER_FLAG = "containNegotiateOrder";

    @Autowired
    private Configs configs;
    @Autowired
    private OrderInfoService orderInfoService;
    @Autowired
    private LogMonitorService logMonitorService;

    private static final String COUPON_EFFECTIVE_TYPE = "REBATE";
    //RE不处理复利和商户费
    private static final List<String> exclusionComponents = Lists.newArrayList(ComponentsEnum.COMPOUND_INTEREST.name(), ComponentsEnum.MERCHANT_FEE.name());

    @Override
    protected ProcessResult process(OrderRepayBizFlowContext repayBizFlowContext) {
        long stTim = System.currentTimeMillis();
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayBizFlowContext.getRepaymentTrialRespV3();

        BizFlowRepaymentTrialBo repaymentTrialBo = repayBizFlowContext.getRepaymentTrialBo();
        Map<String, OrderInfoBo> orderBoMap = repaymentTrialBo.getOrderList().stream()
                .collect(Collectors.toMap(OrderInfoBo::getOrderNo, Function.identity(), (oldValue, newValue) -> newValue));

        //构建订单明细
        Map<String, RepaymentOrderResult> orderResultMap = buildOrderResult(repaymentTrialRespV3.getRepaymentDetailByDeducts(), orderBoMap,repaymentTrialBo.getRepayDate());
        //扣款单明细过滤未入账明细
        List<RepaymentDetailByDeduct> filterDeducts = this.filterDeducts(repaymentTrialRespV3.getRepaymentDetailByDeducts());
        // 入账明细赋值结息时间、还款模式字段
        setRepayModelAndSettleFeeDate(filterDeducts, orderResultMap);

        //新息费券 - 返现兜底逻辑
        this.planRebateCoupDeal(orderResultMap, filterDeducts, orderBoMap, repaymentTrialBo.getRepayDate());

        repaymentTrialRespV3.setOrderResultMap(orderResultMap);
        repaymentTrialRespV3.setRepaymentDetailByDeducts(filterDeducts);

        //构造订单还款配置
        JSONObject repayConfig = buildRepayConfigResp(repaymentTrialBo.getOrderList());
        repaymentTrialRespV3.setRepayTrialConfigsMap(repayConfig);

        //回灌金额校验
        this.validateRechargeAmount(repayBizFlowContext.getRepaymentTrialReqV3(), repaymentTrialBo.getTrialDeducts(), orderResultMap, orderBoMap);

        //bizflow耗时监控
        logMonitorService.bizflowLogMonitor(LogMonitorKeyEnum.REPAY_TRIAL_BIZFLOW_TIME_CONSUME, "P10005-构造试算响应", stTim);

        return createSuccessProcessResult();
    }

    /**
     * 结息时间、还款模式字段赋值loancore入账明细
     * @param repaymentDetailByDeducts
     * @param orderResultMap
     */
    public static void setRepayModelAndSettleFeeDate(List<RepaymentDetailByDeduct> repaymentDetailByDeducts, Map<String, RepaymentOrderResult> orderResultMap) {
        repaymentDetailByDeducts.forEach(detailByDeduct -> detailByDeduct.getRepaymentOrderInfos().forEach(repaymentOrderInfo -> {
            RepaymentOrderResult orderResult = orderResultMap.get(repaymentOrderInfo.getBillNo());
            repaymentOrderInfo.setCurrentSettleDate(orderResult.getSettleFeeDate());
            repaymentOrderInfo.setRepayTxnModel(orderResult.getRepayTxnModel() != null ? orderResult.getRepayTxnModel().name() : null);
        }));
    }

    @Override
    protected void initFacts(ProcessContext<OrderRepayBizFlowContext> processContext, OrderRepayBizFlowContext repayBizFlowContext) {
        BizFlowRepaymentTrialBo repaymentTrialBo = repayBizFlowContext.getRepaymentTrialBo();
        Map<String, OrderInfoBo> orderBoMap = repaymentTrialBo.getOrderList().stream()
                .collect(Collectors.toMap(OrderInfoBo::getOrderNo, Function.identity(), (oldValue, newValue) -> newValue));
        // 是否包含协商还款订单
        boolean containNegotiateOrderFlag = orderBoMap.values().stream().anyMatch(OrderInfoBo::isNegotiateOrder);
        processContext.addFact(CONTAIN_NEGOTIATE_ORDER_FLAG, containNegotiateOrderFlag);
    }

    /**
     * 构造订单终态结果
     */
    public Map<String, RepaymentOrderResult> buildOrderResult(List<RepaymentDetailByDeduct> repaymentDetails
            , Map<String, OrderInfoBo> orderBoMap, Date repayDate) {
        Map<String, RepaymentOrderResult> orderResultMap = Maps.newHashMap();
        // TODO 应用incomeOrder排序后再循环； 是否修改待确认
        repaymentDetails.stream()
                .filter(deductDetail -> CollectionUtils.isNotEmpty(deductDetail.getRepaymentOrderInfos()))
                .forEach(deductDetail ->
                        deductDetail.getRepaymentOrderInfos().forEach(orderTrialInfo -> {
                            buildOrderResultMap(orderBoMap.get(orderTrialInfo.getBillNo()), orderResultMap, orderTrialInfo);
                        }));
        //订单属性更新
        orderResultUpdate(orderResultMap, orderBoMap, repayDate);

        return orderResultMap;
    }

    private void buildOrderResultMap(OrderInfoBo orderBo, Map<String, RepaymentOrderResult> orderResultMap, IncomeOrderTrialFeign orderTrialInfo) {
        Map<String, StagePlanInfoBo> originalPlanMap = orderBo.getOriginalStagePlanList()
                .stream().collect(Collectors.toMap(StagePlanInfoBo::getStagePlanNo, Function.identity()));
        if (!orderResultMap.containsKey(orderTrialInfo.getBillNo())) {
            List<RepaymentPlanResult> repaymentPlanResults = getRepaymentPlanResults(orderTrialInfo, originalPlanMap);
            RepaymentOrderResult orderResult = new RepaymentOrderResult();
            orderResult.setOrderNo(orderBo.getOrderNo());
            orderResult.setTotalStage(orderBo.getTotalStage());
            orderResult.setEarlySettleType(orderBo.getEarlySettleType());
            orderResult.setRepayTxnModel(orderBo.getRepayTxnModel());
            orderResult.setRepaymentPlanResults(repaymentPlanResults);
            orderResult.setRecalculateStagePlan(orderBo.isRecalculateStagePlan());
            orderResult.setRechargeType(orderBo.getRechargeTypeEnum() != null ? orderBo.getRechargeTypeEnum().name() : null);
            orderResultMap.put(orderResult.getOrderNo(), orderResult);
        } else {
            RepaymentOrderResult orderResult = orderResultMap.get(orderTrialInfo.getBillNo());
            List<RepaymentPlanResult> planResultList = orderResult.getRepaymentPlanResults();
            integratePlanResult(planResultList, orderTrialInfo.getIncomePlanTrialList(), originalPlanMap);
        }
    }

    /**
     * 订单属性更新
     *
     * @param orderResultMap
     * @param orderBoMap
     * @param repayDate
     */
    private void orderResultUpdate(Map<String, RepaymentOrderResult> orderResultMap, Map<String, OrderInfoBo> orderBoMap, Date repayDate) {
        orderResultMap.values().forEach(orderResult -> {
            int repayAmount = 0, couponReduceAmount = 0, rebateAmount = 0;
            int realTotPrincipal = 0, realTotFee = 0, realTotWarrantyFee = 0,realTotAmcFee = 0, realTotEarlySettleFee = 0, realTotInterest = 0, realTotLateFee = 0, realTotMerchantFee = 0, realTotCompoundInterest = 0;

            for (RepaymentPlanResult planResult : orderResult.getRepaymentPlanResults()) {
                AdjustAmountInfoBo amountInfoBo = planResult.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT);
                repayAmount += planResult.getRepayAmount();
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

    /**
     * 分期变动明细返现优惠处理
     * @return
     */
    private void planRebateCoupDeal(Map<String, RepaymentOrderResult> orderResultMap, List<RepaymentDetailByDeduct> filterDeducts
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

    /**
     * deducts明细过滤未变更的分期
     * @param repaymentDetailByDeducts
     * @return
     */
    private List<RepaymentDetailByDeduct> filterDeducts(List<RepaymentDetailByDeduct> repaymentDetailByDeducts) {
        List<RepaymentDetailByDeduct> filterDeducts = new ArrayList<>();
        for(RepaymentDetailByDeduct deduct : repaymentDetailByDeducts) {
            List<IncomeOrderTrialFeign> filterOrders = new ArrayList<>();
            for(IncomeOrderTrialFeign order : deduct.getRepaymentOrderInfos()) {
                List<IncomePlanTrialFeign> filterPlans = new ArrayList<>();
                order.getIncomePlanTrialList().forEach(plan->{
                    //有成分变动时，返回分期信息及amount金额，否则不返
                    List<String> data = plan.getAdjustAmountInfoMap().keySet().stream()
                            .filter(it -> !ComponentsEnum.AMOUNT.name().equals(it)
                                    && this.adjEmpty(plan.getAdjustAmountInfoMap().get(it))).collect(Collectors.toList());
                    data.forEach(it -> plan.getAdjustAmountInfoMap().remove(it));
                    if(plan.getAdjustAmountInfoMap().size() > 1) {
                        filterPlans.add(plan);
                    }
                });

                if(CollectionUtils.isNotEmpty(filterPlans)) {
                    order.setIncomePlanTrialList(filterPlans);
                    filterOrders.add(order);
                }
            }
            if(CollectionUtils.isNotEmpty(filterOrders)) {
                deduct.setRepaymentOrderInfos(filterOrders);
                filterDeducts.add(deduct);
            }
        }
        return filterDeducts;
    }

    /**
     * 是否有调整，是否有还款
     * @param adjustAmountInfoBo
     * @return
     */
    private boolean adjEmpty(AdjustAmountInfoBoFeign adjustAmountInfoBo) {
        return adjustAmountInfoBo.getChangeValue() == 0 && adjustAmountInfoBo.getChangeLeftValue() == 0
                && adjustAmountInfoBo.getRepayCouponDownValue() == 0 && adjustAmountInfoBo.getRepayCouponReverseValue() == 0
                && adjustAmountInfoBo.getChangeRebateValue() == 0 && adjustAmountInfoBo.getReduceValue() == 0 && adjustAmountInfoBo.getRepayValue() == 0;
    }

    @Override
    public String getName() {
        return "P10005-构造试算响应";
    }

    /**
     * 按成分重新生成还款结果，又则刷新无则赋值
     * @param planResultList    截止当前入账结果
     * @param newPlanResultList 本次入账明细
     * @param originalPlanMap   原始分期计划
     */
    private void integratePlanResult(List<RepaymentPlanResult> planResultList
            , List<IncomePlanTrialFeign> newPlanResultList, Map<String, StagePlanInfoBo> originalPlanMap) {
        Map<String, RepaymentPlanResult> planResultMap = planResultList.stream()
                .collect(Collectors.toMap(RepaymentPlanResult::getStagePlanNo, Function.identity()));

        newPlanResultList.forEach(planResult -> {
            if (planResultMap.containsKey(planResult.getTermId())) {
                RepaymentPlanResult existPlanResult = planResultMap.get(planResult.getTermId());
                planResult.getAdjustAmountInfoMap().forEach(((component, adjustAmountInfoBo) -> {
                    if (!ComponentsEnum.AMOUNT.toString().equals(component)) {// AMOUNT成分最后统一处理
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

                if(planResult.getSubAdjustAmountInfoMap() != null) {
                    planResult.getSubAdjustAmountInfoMap().forEach(((component, adjustAmountInfoBo) -> {
                        if(existPlanResult.getSubAdjustAmountInfoBo() != null) {
                            AdjustAmountInfoBo existSubAdjustAmountInfoBo = existPlanResult.getSubAdjustAmountInfoBo().get(SubComponentsEnum.valueOf(component));
                            if (existSubAdjustAmountInfoBo != null) {
                                OrderService.updateAdjustAmountInfo(existSubAdjustAmountInfoBo, adjustAmountInfoBo.getRepayCouponDownValue()
                                        , adjustAmountInfoBo.getReduceValue(), adjustAmountInfoBo.getRepayValue());
                            } else {
                                existSubAdjustAmountInfoBo = BeanCopyUtil.depthCopy(adjustAmountInfoBo, AdjustAmountInfoBo.class);
                                existPlanResult.getSubAdjustAmountInfoBo().put(SubComponentsEnum.valueOf(component), existSubAdjustAmountInfoBo);
                            }
                        }
                    }));
                }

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

    private AdjustAmountInfoBo buildAmountComponent(Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap) {
        Integer preValue = 0, postValue = 0, changeValue = 0, preLeftValue = 0, postLeftValue = 0, changeLeftValue = 0, repayCouponDownValue = 0, repayCouponReverseValue = 0, reduceValue = 0, repayValue = 0;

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

    private List<RepaymentPlanResult> getRepaymentPlanResults(IncomeOrderTrialFeign orderTrialInfo, Map<String, StagePlanInfoBo> origPlanBoMap) {
        return orderTrialInfo.getIncomePlanTrialList().stream().map(incomePlanTrial -> {
            StagePlanInfoBo origStagePlanBo = origPlanBoMap.get(incomePlanTrial.getTermId());
            return getRepaymentPlanResult(incomePlanTrial, origStagePlanBo);
        }).collect(Collectors.toList());
    }

    private RepaymentPlanResult getRepaymentPlanResult(IncomePlanTrialFeign incomePlanTrial, StagePlanInfoBo origStagePlanBo) {
        RepaymentPlanResult planResult = new RepaymentPlanResult();
        planResult.setStagePlanNo(incomePlanTrial.getTermId());
        planResult.setStageNo(origStagePlanBo.getStageNo());
        planResult.setStmtNo(origStagePlanBo.getStmtNo());
        planResult.setAmount(incomePlanTrial.getAmount());
        planResult.setLeftAmount(incomePlanTrial.getLeftAmount());
        planResult.setRepayAmount(incomePlanTrial.getRepayAmount());
        planResult.setPmtDueDate(origStagePlanBo.getRepaymentDate());
        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = Maps.newHashMap();
        incomePlanTrial.getAdjustAmountInfoMap().forEach((key, value) -> {
            AdjustAmountInfoBo amountInfoBo = BeanCopyUtil.depthCopy(value, AdjustAmountInfoBo.class);
            //灵活还款，排除复利和商户费成分（RE不处理，会报错）
            if(!exclusionComponents.contains(key)) {
                adjustAmountInfoBo.put(ComponentsEnum.valueOf(key), amountInfoBo);
            }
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

    public JSONObject buildRepayConfigResp(List<OrderInfoBo> orderBoList) {
        JSONObject repayTrialConfigs = new JSONObject();
        orderBoList.forEach(orderBo -> {
            repayTrialConfigs.put(orderBo.getOrderNo(), orderBo.getRepayTrialOrderConfigs());
        });
        return repayTrialConfigs;
    }

    /**
     * 验证回灌金额和还款金额是否一致
     * 只支持单订单（回灌订单入账 理论上也是单订单）
     */
    private void validateRechargeAmount(RepaymentTrialReqV3 reqV3, List<TrialDeductBo> trialDeducts,
                                        Map<String, RepaymentOrderResult> orderResultMap, Map<String, OrderInfoBo> orderInfoMap) {
        if(reqV3 != null) {
            reqV3.getOrderList().forEach(order ->{
                if(CollectionUtils.isNotEmpty(order.getBankRepayPlans())) {
                    RepaymentOrderResult orderResult = orderResultMap.get(order.getOrderNo());
                    Map<Integer, RepaymentPlanResult> planResultMap = orderResult.getRepaymentPlanResults().stream().collect(Collectors.toMap(RepaymentPlanResult::getStageNo, Function.identity()));
                    OrderInfoBo orderInfoBo = orderInfoMap.get(order.getOrderNo());
                    SparklingTrailStrategyEnum strategyEnum = orderInfoBo.getStrategyEnum();

                    //回灌有实还金额，实际入账金额应该等于实还金额
                    for (BankStagePlan bankRepayPlan : order.getBankRepayPlans()) {
                        RepaymentPlanResult planResult = planResultMap.get(bankRepayPlan.getStageNo());
                        if(planResult != null) {
                            this.validateRechargePlan(bankRepayPlan, planResult.getAdjustAmountInfoBo(), strategyEnum, order.getOrderNo(), orderInfoBo.getBank());
                        }
                    }

                    //全回灌校验总金额
                    if(strategyEnum.equals(SparklingTrailStrategyEnum.ALL_RECHARGE)) {
                        this.validateRechargeAmt(order, trialDeducts, orderInfoBo.getBank());
                    }
                }
            });
        }
    }

    /**
     * 校验分期与回灌实还金额是否一致
     * @param bankRepayPlan
     * @param adjustAmountInfoBo
     * @param strategyEnum
     * @param orderNo
     * @param bank
     */
    private void validateRechargePlan(BankStagePlan bankRepayPlan, Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo,
                                      SparklingTrailStrategyEnum strategyEnum, String orderNo, String bank) {
        for (Map.Entry<ComponentsEnum, BankComponentAmount> entry : bankRepayPlan.getComponentAmountMap().entrySet()) {
            if(ComponentsEnum.AMOUNT.equals(entry.getKey())) {
                continue;
            }
            //本息回灌，只校验本息
            if(strategyEnum.equals(SparklingTrailStrategyEnum.PF_RECHARGE)
                    && !(ComponentsEnum.PRINCIPAL.equals(entry.getKey())
                    || ComponentsEnum.FEE.equals(entry.getKey()))) {
                continue;
            }

            Integer rechargeAmt = entry.getValue().getRepayAmount();
            AdjustAmountInfoBo amountInfoBo = adjustAmountInfoBo.get(entry.getKey());
            //orderResultMap会返回所有成分，理论上不会出现null
            //只对回灌金额大于0的做判断
            if(amountInfoBo !=null && rechargeAmt > 0 && rechargeAmt != amountInfoBo.getRepayValue()) {
                String ext = "成分:".concat(entry.getKey().name())
                        .concat(",回灌实还金额:").concat(String.valueOf(rechargeAmt))
                        .concat(",实际还款金额:").concat(String.valueOf(amountInfoBo.getRepayValue()));
                LogMonitorBo logMonitorBo = LogMonitorBo.builder()
                        .productCd("订单制")
                        .bizKey(LogMonitorKeyEnum.BANK_PLAN_REPAY_AMOUNT_NOT_MATCH.getKey())
                        .desc(LogMonitorKeyEnum.BANK_PLAN_REPAY_AMOUNT_NOT_MATCH.getDesc())
                        .orderNo(orderNo)
                        .bank(bank)
                        .ext(ext)
                        .build();
                LogMonitorUtils.logMonitor(logMonitorBo);
                if(configs.getSparklingConfigs().isRechargeAmtValidateFlag()) {
                    throw new CjjServerException(ErrorCode.BANK_PLAN_REPAY_AMOUNT_NOT_MATCH.getCode(), ErrorCode.BANK_PLAN_REPAY_AMOUNT_NOT_MATCH.getValue());
                }
            }
        }
    }

    /**
     * 全回灌 校验扣款单总金额和回灌实还总金额是否一致
     * @param order
     * @param trialDeducts
     * @param bank
     */
    private void validateRechargeAmt(RepaymentOrderV3 order, List<TrialDeductBo> trialDeducts, String bank) {
        //全回灌金额
        long rechargeAllSum = 0;
        for (BankStagePlan bankRepayPlan : order.getBankRepayPlans()) {
            for (Map.Entry<ComponentsEnum, BankComponentAmount> entry : bankRepayPlan.getComponentAmountMap().entrySet()) {
                if(!entry.getKey().equals(ComponentsEnum.AMOUNT)) {
                    rechargeAllSum += entry.getValue().getRepayAmount();
                }
            }
        }
        //扣款单金额获取
        long repaySum = trialDeducts.stream().mapToInt(TrialDeductBo::getTrialAmount).sum();
        if(repaySum != rechargeAllSum) {
            String ext = "repayAmount:".concat(String.valueOf(repaySum))
                    .concat(",rechargeAllSum:").concat(String.valueOf(rechargeAllSum));
            LogMonitorBo logMonitorBo = LogMonitorBo.builder()
                    .productCd("订单制")
                    .bizKey(LogMonitorKeyEnum.BANK_PLAN_INCOME_AMOUNT_NOT_MATCH.getKey())
                    .desc(LogMonitorKeyEnum.BANK_PLAN_INCOME_AMOUNT_NOT_MATCH.getDesc())
                    .orderNo(order.getOrderNo())
                    .bank(bank)
                    .ext(ext)
                    .build();
            LogMonitorUtils.logMonitor(logMonitorBo);
            if(configs.getSparklingConfigs().isRechargeAmtValidateFlag()) {
                throw new CjjServerException(ErrorCode.BANK_PLAN_INCOME_AMOUNT_NOT_MATCH.getCode(), ErrorCode.BANK_PLAN_INCOME_AMOUNT_NOT_MATCH.getValue());
            }
        }
    }

}
