package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow;

import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.preconditions.CjjClientPreconditions;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.ComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.OverPay;
import cn.caijiajia.feecalculator.common.v3.bo.TrialDeductBo;
import cn.caijiajia.feecalculator.common.v3.req.TrialDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.OrderService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2021-01-28 15:52
 */
@Slf4j
@Service
public class DeductService {

    @Autowired
    private Configs configs;
    @Autowired
    private LogMonitorService logMonitorService;

    /**
     * 未传入试算单时，内部构造试算单
     * @param repaymentTrialBo
     */
    public void buildTrialDeduct(BizFlowRepaymentTrialBo repaymentTrialBo) {
        TrialTypeEnum trialType = repaymentTrialBo.getTrialType();
        if (trialType == TrialTypeEnum.BY_ORDER || repaymentTrialBo.getTrialType() == TrialTypeEnum.BY_BILL) {
            int orderTotalLeftAmount = orderTotalLeftAmount(repaymentTrialBo.getOrderList());
            //订单还款金额增强逻辑
            orderTotalLeftAmount = this.enhanceOrderAmount(repaymentTrialBo, orderTotalLeftAmount);
            repaymentTrialBo.setRepayAmount(orderTotalLeftAmount);

            List<TrialDeductBo> trialDeducts = buildDeductInfos(orderTotalLeftAmount, repaymentTrialBo.getOverPay());

            repaymentTrialBo.setTrialDeducts(trialDeducts);
        } else if (repaymentTrialBo.getTrialType() == TrialTypeEnum.BY_AMOUNT) {
            if(repaymentTrialBo.getRepayAmount() == null) {
                throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "还款金额不能为空");
            }

            //扣款单没有入账主成分,默认入所有成分(如ZXBANK)
            if(CollectionUtils.isNotEmpty(repaymentTrialBo.getTrialDeducts())) {
                repaymentTrialBo.getTrialDeducts().forEach(deduct->{
                    if(CollectionUtils.isEmpty(deduct.getTrialComponents())) {
                        deduct.setTrialComponents(Lists.newArrayList(ComponentsEnum.PRINCIPAL, ComponentsEnum.FEE
                                , ComponentsEnum.WARRANTY_FEE, ComponentsEnum.INTEREST, ComponentsEnum.LATE_FEE
                                , ComponentsEnum.EARLY_SETTLE_FEE, ComponentsEnum.COMPOUND_INTEREST));
                        deduct.setTrialSubComponents(Lists.newArrayList(SubComponentsEnum.WARRANTY_FEE_IN, SubComponentsEnum.WARRANTY_FEE_OUT));
                    }
                });
            }

            //未传入试算单时，内部构造试算单
            if (CollectionUtils.isEmpty(repaymentTrialBo.getTrialDeducts())) {
                List<TrialDeductBo> trialDeducts = buildDeductInfos(repaymentTrialBo.getRepayAmount(), repaymentTrialBo.getOverPay());
                repaymentTrialBo.setTrialDeducts(trialDeducts);
            }
        }
    }

    /**
     * 订单还款金额增强逻辑
     * byOrder/byBill
     * @param repaymentTrialBo
     * @param orderTotalLeftAmount
     */
    public int enhanceOrderAmount(BizFlowRepaymentTrialBo repaymentTrialBo, int orderTotalLeftAmount) {
        int otherAmount = 0;
        for (OrderInfoBo infoBo : repaymentTrialBo.getOrderList()) {
            repaymentTrialBo.setRepayAmount(orderTotalLeftAmount);
            if (EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY.equals(infoBo.getRepayTrialOrderConfigs().getEarlySettleFeeRule())){
                log.info("订单:{},提前结清计算规则{}, 跳过订单还款金额增强逻辑", infoBo.getOrderNo(), EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY.name());
                continue;
            }
            if(configs.getRepayTrialByOrderAmountSwitch()) {
                otherAmount += Constants.BY_ORDER_VARIABLE_AMOUNT;
                orderTotalLeftAmount += Constants.BY_ORDER_VARIABLE_AMOUNT;
                repaymentTrialBo.setRepayAmount(orderTotalLeftAmount);
                log.info("订单:{},资方:{},资金包:{},原始金额:{},累加金额:{},累加变量金额:{}", infoBo.getOrderNo(), infoBo.getBank(), infoBo.getAssetId(), orderTotalLeftAmount - otherAmount, otherAmount, Constants.BY_ORDER_VARIABLE_AMOUNT);
                return orderTotalLeftAmount;
            }
        }
        return orderTotalLeftAmount;
    }

    /**
     * 获取还款溢缴款金额 - 溢缴款大于还款金额时，只取指定还款金额
     *
     * @param overPay
     * @param repayAmount
     * @return
     */
    private int getOverPayAmount(OverPay overPay, int repayAmount) {
        if (overPay != null && overPay.getAvailableAmount() > 0) {
            if (overPay.getAvailableAmount() > repayAmount) {
                return repayAmount;
            }
            return overPay.getAvailableAmount();
        }
        return 0;
    }

    private TrialDeductBo buildTrialDeduct(int trialAmount, TrialDeductTypeEnum trialDeductType, int order) {
        TrialDeductBo trialDeduct = new TrialDeductBo();
        trialDeduct.setBizSerial(UUID.randomUUID().toString());
        trialDeduct.setTrialAmount(trialAmount);
        trialDeduct.setType(trialDeductType);
        trialDeduct.setTrialComponents(Lists.newArrayList(ComponentsEnum.PRINCIPAL, ComponentsEnum.FEE
                , ComponentsEnum.WARRANTY_FEE, ComponentsEnum.INTEREST, ComponentsEnum.LATE_FEE
                , ComponentsEnum.EARLY_SETTLE_FEE, ComponentsEnum.COMPOUND_INTEREST));
        trialDeduct.setTrialSubComponents(Lists.newArrayList(SubComponentsEnum.WARRANTY_FEE_IN, SubComponentsEnum.WARRANTY_FEE_OUT));
        trialDeduct.setOrder(order);

        return trialDeduct;
    }

    private int orderTotalLeftAmount(List<OrderInfoBo> orderList) {
        Integer totalLeftAmount = 0;
        for (OrderInfoBo orderBo : orderList) {
            for (StagePlanInfoBo stagePlanBo : orderBo.getRepayStagePlanList()) {
                int leftAmount = stagePlanBo.getComponentAmountMap()
                        .values()
                        .stream()
                        .mapToInt(ComponentAmount::getLeftAmount)
                        .sum();
                //与订单构建分期校验重合
                /*if (leftAmount <= 0) {
                    throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), String.format("还款分期:%s,已结清,无需还款试算", stagePlanBo.getStagePlanNo()));
                }*/

                totalLeftAmount += leftAmount;
            }
        }
        return totalLeftAmount;
    }

    public Map<String, List<StagePlanInfoBo>> deductDistributionByPlan(List<TrialDeductBo> trialDeducts, List<StagePlanInfoBo> repayPlanBoList
            , Map<String, OrderInfoBo> originalOrderMap) {

        Map<String, List<StagePlanInfoBo>> deductPlan = Maps.newHashMap();

        trialDeducts.forEach(trialDeductBo -> {
            List<StagePlanInfoBo> deductRepayPlan = repayAmountDistributionToPlan(trialDeductBo, repayPlanBoList, originalOrderMap);
            deductPlan.put(trialDeductBo.getBizSerial(), deductRepayPlan);
        });

        return deductPlan;
    }

    private List<StagePlanInfoBo> repayAmountDistributionToPlan(TrialDeductBo trialDeductBo, List<StagePlanInfoBo> repayPlanBoList
            , Map<String, OrderInfoBo> originalOrderMap) {
        int repayAmount = trialDeductBo.getTrialAmount();
        //还款成分
        List<ComponentsEnum> repayComponents = trialDeductBo.getTrialComponents();

        List<StagePlanInfoBo> deductRepayPlan = Lists.newArrayList();

        for (StagePlanInfoBo stagePlanBo : repayPlanBoList) {
            if (repayAmount == 0) {
                break;
            }
            repayComponents = repayComponentSort(repayComponents, originalOrderMap.get(stagePlanBo.getOrderNo()).getRepayTrialOrderConfigs().getIncomeOrder());

            //调账成分明细
            Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = stagePlanBo.getAdjustAmountInfoBo();
            //余额成分入账分期明细
            Map<ComponentsEnum, AdjustAmountInfoBo> incomeAdjustAmountInfoMap = Maps.newHashMap();

            for (ComponentsEnum componentsEnum : repayComponents) {
                AdjustAmountInfoBo componentAmountInfo = adjustAmountInfoBoMap.get(componentsEnum);

                if (componentAmountInfo == null) {
                    continue;
                }

                if (repayAmount == 0 && !componentHadChange(componentAmountInfo)) {
                    continue;
                }
                //当前分期对应成分剩余金额
                int componentLeftAmount = Math.max(componentAmountInfo.getPostLeftValue(), 0);
                //分期成分本次入账金额
                int componentIncomeAmount = Math.min(componentLeftAmount, repayAmount);
                //减少入账总金额
                repayAmount -= componentIncomeAmount;
                if (componentIncomeAmount > 0 || adjustAmountInfoBoMap.get(ComponentsEnum.PRINCIPAL).getPostLeftValue() == 0) {
                    AdjustAmountInfoBo amountInfoBo = OrderService.buildAdjustAmountInfo(componentAmountInfo
                            , 0, 0, componentIncomeAmount);
                    if (componentHadChange(amountInfoBo)) {
                        incomeAdjustAmountInfoMap.put(componentsEnum, amountInfoBo);
                        //调账、优惠券减免入账只记录一次
                        cleanReduceComponent(componentAmountInfo);
                    }
                }

            }

            adjustAmountInfoBoMap.forEach((component, amountInfoBo) -> {
                if(!incomeAdjustAmountInfoMap.containsKey(component)) {
                    if (componentHadChange(amountInfoBo)) {
                        incomeAdjustAmountInfoMap.put(component, amountInfoBo);
                        //调账、优惠券减免入账只记录一次
                        cleanReduceComponent(amountInfoBo);
                    }
                }
            });


            if (incomeAdjustAmountInfoMap.isEmpty()) {
                continue;
            }


            StagePlanInfoBo repayPlanResult = new StagePlanInfoBo();
            repayPlanResult.setStagePlanNo(stagePlanBo.getStagePlanNo());
            repayPlanResult.setStageNo(stagePlanBo.getStageNo());
            repayPlanResult.setOrderNo(stagePlanBo.getOrderNo());
            repayPlanResult.setStmtNo(stagePlanBo.getStmtNo());
            repayPlanResult.setAdjustAmountInfoBo(incomeAdjustAmountInfoMap);
            deductRepayPlan.add(repayPlanResult);
        }

        return deductRepayPlan;
    }

    public List<RepaymentDetailByDeduct> buildRepaymentDetail(List<TrialDeductBo> trialDeducts, Map<String, List<StagePlanInfoBo>> deductRepayPlan
            , Map<String, OrderInfoBo> originalOrderMap){

        List<RepaymentDetailByDeduct> repayDetails = Lists.newArrayList();

        trialDeducts.forEach(trialDeductBo -> {
            RepaymentDetailByDeduct detailByDeduct = buildDetailByDeduct(trialDeductBo, deductRepayPlan.get(trialDeductBo.getBizSerial()), originalOrderMap);
            repayDetails.add(detailByDeduct);
        });
        return repayDetails;
    }

    public void filterByInputPlan(Map<String, OrderInfoBo> originalOrderMap, List<RepaymentDetailByDeduct> repayDetails) {
        // 试算阶段只返回本次还款提交分期的明细
        repayDetails.forEach(repaymentDetail -> repaymentDetail.getRepaymentOrderInfos().forEach(incomeOrderTrialFeign -> {
            OrderInfoBo infoBo = originalOrderMap.get(incomeOrderTrialFeign.getBillNo());
            List<IncomePlanTrialFeign> incomePlanTrialFeigns = incomeOrderTrialFeign.getIncomePlanTrialList().stream().filter(incomePlanTrialFeign -> infoBo.getRepayStagePlanNos().contains(incomePlanTrialFeign.getTermId())).collect(Collectors.toList());
            incomeOrderTrialFeign.setIncomePlanTrialList(incomePlanTrialFeigns);
        }));
    }

    private RepaymentDetailByDeduct buildDetailByDeduct(TrialDeductBo deductBo, List<StagePlanInfoBo> incomePlanList
            , Map<String, OrderInfoBo> originalOrderMap) {

        // 监控确认/非入账场景分期返回
        if(CollectionUtils.isEmpty(incomePlanList)) {
            return RepaymentDetailByDeduct.builder()
                    .bizSerial(deductBo.getBizSerial())
                    .type(deductBo.getType())
                    .couponUseAmount(0)
                    .repaymentOrderInfos(new ArrayList<>())
                    .incomeOrder(deductBo.getOrder())
                    .build();
        }

        //按订单号聚合
        List<IncomeOrderTrialFeign> integrateOrderInfos = buildIncomeOrderInfo(incomePlanList, originalOrderMap);
        return buildRepaymentDetailByDeduct(deductBo, integrateOrderInfos);
    }

    private List<IncomeOrderTrialFeign> buildIncomeOrderInfo(List<StagePlanInfoBo> incomePlanList, Map<String, OrderInfoBo> originalOrderMap) {

        Map<String, List<StagePlanInfoBo>> incomeOrderMap = incomePlanList.stream()
                .collect(Collectors.groupingBy(StagePlanInfoBo::getOrderNo));

        List<IncomeOrderTrialFeign> orderTrialFeignList = Lists.newArrayList();
        incomeOrderMap.forEach((orderNo, planList) -> {
            planList.sort(Comparator.comparing(StagePlanInfoBo::getStageNo));
            IncomeOrderTrialFeign incomeOrderTrialFeign = buildIncomeOrderFeign(orderNo, planList, originalOrderMap.get(orderNo));
            orderTrialFeignList.add(incomeOrderTrialFeign);
        });

        return orderTrialFeignList;
    }

    private IncomeOrderTrialFeign buildIncomeOrderFeign(String orderNo, List<StagePlanInfoBo> planList, OrderInfoBo originalOrderBo) {
        Map<String, StagePlanInfoBo> originalPlanMap = originalOrderBo.getOriginalStagePlanList()
                .stream()
                .collect(Collectors.toMap(StagePlanInfoBo::getStagePlanNo, Function.identity()));

        // 入账明细
        List<IncomePlanTrialFeign> incomePlanTrialFeignList = planList.stream()
                .map(planInfoBo -> transferIncomePlanTrialFeign(originalPlanMap, planInfoBo)).collect(Collectors.toList());

        return buildIncomeOrderTrialFeign(orderNo, incomePlanTrialFeignList, originalOrderBo);
    }

    private static IncomePlanTrialFeign transferIncomePlanTrialFeign(Map<String, StagePlanInfoBo> originalPlanMap, StagePlanInfoBo planInfoBo) {
        Map<String, AdjustAmountInfoBoFeign> incomeAdjustAmountInfoMap = Maps.newHashMap();
        Map<String, AdjustAmountInfoBoFeign> subIncomeAdjustAmountInfoMap = Maps.newHashMap();
        planInfoBo.getAdjustAmountInfoBo().forEach((key, value) -> {
            AdjustAmountInfoBoFeign amountInfoBoFeign = BeanCopyUtil.depthCopy(value, AdjustAmountInfoBoFeign.class);
            incomeAdjustAmountInfoMap.put(key.toString(), amountInfoBoFeign);
        });

        if (planInfoBo.getSubAdjustAmountInfoBo() != null) {
            planInfoBo.getSubAdjustAmountInfoBo().forEach((key, value) -> {
                AdjustAmountInfoBoFeign amountInfoBoFeign = BeanCopyUtil.depthCopy(value, AdjustAmountInfoBoFeign.class);
                subIncomeAdjustAmountInfoMap.put(key.toString(), amountInfoBoFeign);
            });
        }
        return buildIncomePlanTrialFeign(originalPlanMap.get(planInfoBo.getStagePlanNo()), planInfoBo.getRepayScene(), incomeAdjustAmountInfoMap, subIncomeAdjustAmountInfoMap);
    }

    private static IncomePlanTrialFeign buildIncomePlanTrialFeign(StagePlanInfoBo stagePlanBo, RepaySceneEnum repayScene, Map<String, AdjustAmountInfoBoFeign> incomeAdjustAmountInfoMap, Map<String, AdjustAmountInfoBoFeign> subIncomeAdjustAmountInfoMap) {
        IncomePlanTrialFeign incomePlanTrialFeign = new IncomePlanTrialFeign();
        incomePlanTrialFeign.setTermId(stagePlanBo.getStagePlanNo());
        incomePlanTrialFeign.setTermNo(stagePlanBo.getStageNo().toString());
        incomePlanTrialFeign.setStmtNo(stagePlanBo.getStmtNo());
        incomePlanTrialFeign.setRepayScene(repayScene != null ? repayScene.name() : null);

        incomePlanTrialFeign.setAdjustAmountInfoMap(incomeAdjustAmountInfoMap);

        AdjustAmountInfoBoFeign subWarrantyIn = subIncomeAdjustAmountInfoMap.get(SubComponentsEnum.WARRANTY_FEE_IN.toString());
        AdjustAmountInfoBoFeign subWarrantyOut = subIncomeAdjustAmountInfoMap.get(SubComponentsEnum.WARRANTY_FEE_OUT.toString());
        if(!empty(subWarrantyIn) || !empty(subWarrantyOut)) {
            incomePlanTrialFeign.setSubAdjustAmountInfoMap(subIncomeAdjustAmountInfoMap);
        }
        AdjustAmountInfoBoFeign amountComponentAdjustInfo = incomeAdjustAmountInfoMap.get(ComponentsEnum.AMOUNT.toString());
        incomePlanTrialFeign.setAmount(amountComponentAdjustInfo.getPostValue());
        incomePlanTrialFeign.setLeftAmount(amountComponentAdjustInfo.getPostLeftValue());
        incomePlanTrialFeign.setRepayAmount(amountComponentAdjustInfo.getRepayValue());
        return incomePlanTrialFeign;
    }

    /**
     * 变动成分为空判断
     * @param adjustAmountInfoBoFeign
     * @return
     */
    public static boolean empty(AdjustAmountInfoBoFeign adjustAmountInfoBoFeign){
        if(adjustAmountInfoBoFeign == null) {
            return true;
        }
        return adjustAmountInfoBoFeign.getPreValue() == 0 && adjustAmountInfoBoFeign.getPostValue() == 0 && adjustAmountInfoBoFeign.getChangeValue() ==0
                && adjustAmountInfoBoFeign.getPreLeftValue() ==0 && adjustAmountInfoBoFeign.getPostLeftValue() ==0 && adjustAmountInfoBoFeign.getChangeLeftValue() ==0
                && adjustAmountInfoBoFeign.getRepayCouponDownValue() ==0 && adjustAmountInfoBoFeign.getRepayCouponReverseValue() ==0
                && adjustAmountInfoBoFeign.getPreRebateValue() ==0 && adjustAmountInfoBoFeign.getPostRebateValue() == 0 && adjustAmountInfoBoFeign.getChangeRebateValue() ==0
                && adjustAmountInfoBoFeign.getReduceValue() ==0 && adjustAmountInfoBoFeign.getRepayValue() == 0;
    }


    private IncomeOrderTrialFeign buildIncomeOrderTrialFeign(String orderNo, List<IncomePlanTrialFeign> incomePlanTrialList, OrderInfoBo orderBo) {
        IncomeOrderTrialFeign incomeOrderTrialFeign = new IncomeOrderTrialFeign();
        incomeOrderTrialFeign.setBillNo(orderNo);
        incomeOrderTrialFeign.setLoanTerm(orderBo.getTotalStage());
        incomeOrderTrialFeign.setStmtNo(incomePlanTrialList.get(0).getStmtNo());
        incomeOrderTrialFeign.setIncomePlanTrialList(incomePlanTrialList);

        int orderAmount = 0, orderLeftAmount = 0, orderRepayAmount = 0, orderReduceAmount = 0;

        for (IncomePlanTrialFeign incomePlanTrialFeign : incomePlanTrialList) {
            orderAmount += incomePlanTrialFeign.getAmount();
            orderLeftAmount += incomePlanTrialFeign.getLeftAmount();
            orderRepayAmount += incomePlanTrialFeign.getRepayAmount();
            orderReduceAmount += incomePlanTrialFeign.getAdjustAmountInfoMap()
                    .get(ComponentsEnum.AMOUNT.toString())
                    .getReduceValue();
        }

        List<Integer> repayPlanNos = orderBo.getRepayStagePlanList()
                .stream()
                .map(StagePlanInfoBo::getStageNo)
                .collect(Collectors.toList());
        List<StagePlanInfoBo> notRepayPlans = orderBo.getOriginalStagePlanList()
                .stream()
                .filter(stagePlanBo -> !repayPlanNos.contains(stagePlanBo.getStageNo()))
                .collect(Collectors.toList());
        for (StagePlanInfoBo stagePlanBo : notRepayPlans) {
            orderAmount += stagePlanBo.getComponentAmountMap()
                    .values()
                    .stream()
                    .mapToInt(ComponentAmount::getAmount)
                    .sum();
            orderLeftAmount += stagePlanBo.getComponentAmountMap()
                    .values()
                    .stream()
                    .mapToInt(ComponentAmount::getLeftAmount)
                    .sum();
        }

        incomeOrderTrialFeign.setAmount(orderAmount);
        incomeOrderTrialFeign.setLeftAmount(orderLeftAmount);
        incomeOrderTrialFeign.setRepayAmount(orderRepayAmount);
        incomeOrderTrialFeign.setEarlySettleAmount(orderReduceAmount);
        return incomeOrderTrialFeign;
    }

    private void cleanReduceComponent(AdjustAmountInfoBo amountInfoBo) {
        amountInfoBo.setRepayCouponDownValue(0);
        amountInfoBo.setRepayCouponReverseValue(0);
        amountInfoBo.setReduceValue(0);
        amountInfoBo.setRepayValue(0);
    }


    /**
     * 成分是否有变动
     */
    private boolean componentHadChange(AdjustAmountInfoBo infoBo) {
        if (infoBo.getRepayCouponDownValue() == 0 && infoBo.getRepayCouponReverseValue() == 0
                && infoBo.getReduceValue() == 0 && infoBo.getRepayValue() == 0) {
            return false;
        }

        return true;
    }


    private List<ComponentsEnum> repayComponentSort(List<ComponentsEnum> repayComponents, List<OrderedItem<ComponentsEnum>> incomeOrder) {
        List<ComponentsEnum> incomeComponentOrder = incomeOrder.stream()
                .sorted(Comparator.comparing(OrderedItem::getOrder))
                .collect(Collectors.toList())
                .stream()
                .map(OrderedItem::getElement)
                .collect(Collectors.toList());

        List<ComponentsEnum> repayComponentOrder = Lists.newArrayList();

        incomeComponentOrder.forEach(componentsEnum -> {
            if (repayComponents.contains(componentsEnum)) {
                repayComponentOrder.add(componentsEnum);
            }
        });

        return repayComponentOrder;
    }


    private RepaymentDetailByDeduct buildRepaymentDetailByDeduct(TrialDeductBo trialDeductBo, List<IncomeOrderTrialFeign> incomeOrderInfos) {
        int couponUseAmount = 0;
        for (IncomeOrderTrialFeign orderTrialFeign : incomeOrderInfos) {
            for (IncomePlanTrialFeign planTrialFeign : orderTrialFeign.getIncomePlanTrialList()) {
                couponUseAmount += planTrialFeign.getAdjustAmountInfoMap().get(ComponentsEnum.AMOUNT.toString()).getRepayCouponDownValue();
            }
        }

        return RepaymentDetailByDeduct.builder()
                .bizSerial(trialDeductBo.getBizSerial())
                .type(trialDeductBo.getType())
                .couponUseAmount(couponUseAmount)
                .repaymentOrderInfos(incomeOrderInfos)
                .incomeOrder(trialDeductBo.getOrder())
                .build();
    }

    /**
     * 获取试算单数据
     * @param repayBizFlowContext
     * @return
     */
    public List<TrialDeductBo> buildTrialDeduct(List<OrderInfoBo> origOrderBos, List<TrialDeduct> reqTrialDeducts, Integer reqRepayAmt, TrialTypeEnum trialType, OverPay overPay) {
        List<TrialDeductBo> trialDeducts = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(reqTrialDeducts)) {
            trialDeducts = BeanCopyUtil.listDepthCopy(reqTrialDeducts, TrialDeductBo.class);
        } else {
            // 模拟构建试算单
            int repayApplyAmt = getRepayApplyAmt(trialType, origOrderBos, reqRepayAmt);
            trialDeducts = buildDeductInfos(repayApplyAmt, overPay);
        }
        //扣款单没有入账主成分,默认入所有成分(如 振兴)
        trialDeducts.forEach(deduct -> {
            if (CollectionUtils.isEmpty(deduct.getTrialComponents())) {
                deduct.setTrialComponents(Constants.ALL_COMPONENTS_ENUMS);
                deduct.setTrialSubComponents(Constants.ALL_SUB_WARRANTY_COMPONENTS_ENUMS);
            }
        });
        return trialDeducts;
    }

    private int getRepayApplyAmt(TrialTypeEnum trialType, List<OrderInfoBo> origOrderBos, Integer repayAmt) {
        // 模拟构建试算单
        int repayApplyAmt = 0;
        if (trialType == TrialTypeEnum.BY_ORDER || trialType == TrialTypeEnum.BY_BILL) {
            //  根据订单信息等模拟还款发起金额
            repayApplyAmt = getRepayApplyAmount(origOrderBos);
        } else if (trialType == TrialTypeEnum.BY_AMOUNT) {
            CjjClientPreconditions.notNull(repayAmt, "还款金额不能为空");
            repayApplyAmt = repayAmt;
        }
        return repayApplyAmt;
    }

    private int getRepayApplyAmount(List<OrderInfoBo> origOrderBos) {
        // 全量订单信息
        int orderTotalLeftAmount = origOrderBos.stream()
                .mapToInt(orderBo ->
                        orderBo.getRepayStagePlanList().stream()
                                .mapToInt(stagePlanBo ->
                                        stagePlanBo.getComponentAmountMap().values().stream()
                                                .mapToInt(ComponentAmount::getLeftAmount).sum()
                                ).sum()
                ).sum();
        boolean noContainFreeRepay = origOrderBos.stream().noneMatch(OrderInfoService::isFreeRepay);
        //订单还款金额增强逻辑(处理部分资方提前结清应收金额比常规金额还多场景，eg:海尔、中原); 灵活还款订单不
        if(configs.getRepayTrialByOrderAmountSwitch() && noContainFreeRepay) {
            orderTotalLeftAmount += Constants.BY_ORDER_VARIABLE_AMOUNT;
        }
        return orderTotalLeftAmount;
    }

    private static List<OrderInfoBo> transferOrderInfoList(Map<RepaySceneEnum, List<OrderInfoBo>> orderInfoMapByScene) {
        List<OrderInfoBo> allOrderInfos = Lists.newArrayList();
        List<OrderInfoBo> orderByScene = orderInfoMapByScene.values().stream().flatMap(Collection::stream).collect(Collectors.toList());
        for (OrderInfoBo orderInfo : orderByScene) {
            OrderInfoBo existOrder = allOrderInfos.stream().filter(orderBo -> orderBo.getOrderNo().equals(orderInfo.getOrderNo())).findFirst().orElse(null);
            if (existOrder == null) {
                allOrderInfos.add(orderInfo);
            } else {
                existOrder.getRepayStagePlanList().addAll(orderInfo.getRepayStagePlanList());
            }
        }
        return allOrderInfos;
    }

    /**
     * 模拟构建扣款单
     *
     * @param orderTotalLeftAmount
     * @param overPay              溢缴款信息，无溢缴款时传空
     * @return
     */
    private List<TrialDeductBo> buildDeductInfos(int orderTotalLeftAmount, OverPay overPay) {
        List<TrialDeductBo> trialDeducts = Lists.newArrayList();
        //溢缴款单
        int overPayAmount = getOverPayAmount(overPay, orderTotalLeftAmount);
        if (overPayAmount > 0) {
            TrialDeductBo overPayDeduct = buildTrialDeduct(overPayAmount, TrialDeductTypeEnum.OVER_PAY, 0);
            trialDeducts.add(overPayDeduct);
        }

        //构建银行卡单
        if (orderTotalLeftAmount - overPayAmount > 0) {
            TrialDeductBo trialDeduct = buildTrialDeduct(orderTotalLeftAmount - overPayAmount, TrialDeductTypeEnum.CASH_PAY, 1);
            trialDeducts.add(trialDeduct);
        }
        return trialDeducts;
    }
}
