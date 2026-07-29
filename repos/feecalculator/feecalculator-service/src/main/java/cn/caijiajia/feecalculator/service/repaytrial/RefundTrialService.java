package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.common.constant.LoanCalcType;
import cn.caijiajia.feecalculator.common.req.repay.RefundTrialOrder;
import cn.caijiajia.feecalculator.common.req.repay.RefundTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendTrialResp;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.resp.repay.RefundTrialOrderResp;
import cn.caijiajia.feecalculator.common.resp.repay.RefundTrialResp;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.RepayStagePlanBo;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialRespV2;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentPlanResult;
import cn.caijiajia.feecalculator.service.repaytrial.impl.EarlySettleByHighestIrr;
import cn.caijiajia.feecalculator.service.v2.repaytrial.RepaymentTrialService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 退款计算
 *
 * @author zhangxin
 * @date 2019-12-10 10:59
 */
@Service
@Slf4j
public class RefundTrialService {

    @Autowired
    private EarlySettleByHighestIrr earlySettleByHighestIrr;
    @Autowired
    private RepaymentTrialService repaymentTrialService;

    /**
     * 退款试算
     *
     * @param refundTrialReq
     * @return
     */
    public RefundTrialResp refundTrial(RefundTrialReq refundTrialReq) {

        List<RefundTrialOrderResp> orderRespList = Lists.newArrayList();

        refundTrialReq.getRepayStageOrders().forEach(refundTrialOrder -> {
            RefundTrialOrderResp orderResp;
            if(refundTrialOrder.getLoanCalcType() != null && LoanCalcType.APR == refundTrialOrder.getLoanCalcType()){
                orderResp = this.refundTrialByApr(refundTrialOrder);
            }else {
                orderResp = this.refundTrialByOrder(refundTrialOrder);
            }
            orderRespList.add(orderResp);
        });

        return RefundTrialResp.builder()
                .repaySerial(refundTrialReq.getRepaySerial())
                .orderRespList(orderRespList)
                .build();
    }

    private RefundTrialOrderResp refundTrialByOrder(RefundTrialOrder refundTrialOrder) {
        Date repayDate = refundTrialOrder.getRepayDate();
        List<OrdersInfo.PlanInfo> sortPlanInfo =  refundTrialOrder.getOriginalStagePlans().stream().sorted(Comparator.comparing(OrdersInfo.PlanInfo::getStageNo)).collect(Collectors.toList());
        refundTrialOrder.setOriginalStagePlans(sortPlanInfo);
        //根据还款日计算开始还款的分期
        int startStage = earlySettleByHighestIrr.getEarlySettleStageNo(refundTrialOrder.getOriginalStagePlans(), repayDate);
        //计算占用天数
        int usedDays = earlySettleByHighestIrr.getUsedDays(refundTrialOrder.getFirstInterestDate(), repayDate, refundTrialOrder.getOriginalStagePlans(), startStage);

        // 订单最大可收息费(不包含本金、罚息、滞纳金等)
        int maxFeeAmount = getMaxFeeAmount(refundTrialOrder, startStage, usedDays);

        //订单已还金额
        int hadRepayAmount = refundTrialOrder.getOriginalStagePlans().stream().mapToInt(OrdersInfo.PlanInfo::getAmount).sum();
        //已还息费
        int hadRepayFee = hadRepayAmount - refundTrialOrder.getPrincipal();

        //不贯穿逾期罚息+滞纳金
        int notThroughInterest = notThroughInterest(refundTrialOrder, startStage);

        //贯穿逾期罚息
        int throughInterest = throughInterest(refundTrialOrder, startStage);

        //已退款金额
        int refundedAmount = ObjectUtils.defaultIfNull(refundTrialOrder.getRefundedAmount(), 0);

        int notThroughInterestRefundAmount = hadRepayFee - refundedAmount - maxFeeAmount - notThroughInterest;

        int throughInterestRefundAmount = hadRepayFee - refundedAmount - maxFeeAmount - throughInterest;

        // 订单最大可收总金额(贯穿罚息)
        int maxLimitAmt = maxFeeAmount + refundTrialOrder.getPrincipal() + throughInterest;

        BigDecimal orderSettleRate = calcRealIrrByDay(refundTrialOrder, throughInterestRefundAmount);

        RefundTrialOrderResp orderResp = new RefundTrialOrderResp();
        orderResp.setOrderNo(refundTrialOrder.getOrderNo());
        orderResp.setNotThroughInterestRefundAmount(Math.max(notThroughInterestRefundAmount, 0));
        orderResp.setThroughInterestRefundAmount(Math.max(throughInterestRefundAmount, 0));
        orderResp.setMaxLimitAmt(maxLimitAmt);
        orderResp.setOrderSettleRate(orderSettleRate);

        return orderResp;
    }

    /**
     * 计算订单实际收益IRR（按日反算）
     *
     * @param refundTrialOrder
     * @param throughInterestRefundAmount 贯穿罚息退款值
     * @return
     */
    private BigDecimal calcRealIrrByDay(RefundTrialOrder refundTrialOrder, int throughInterestRefundAmount) {

        // 订单已还金额(排除罚息)
        int hadRepayAmount = refundTrialOrder.getOriginalStagePlans().stream().mapToInt(e-> IntegerUtil.subtract(e.getInterest(), e.getAmount())).sum();
        // 正常还款分期
        List<OrdersInfo.PlanInfo> normalPlans = refundTrialOrder.getOriginalStagePlans().stream()
                .filter(planInfo -> planInfo.getRepaymentDate().compareTo(refundTrialOrder.getRepayDate()) < 0)
                .collect(Collectors.toList());
        // 正常还款金额
        Map<Date, Integer> planInfoMap = normalPlans.stream()
                .collect(Collectors.toMap(e -> DateUtil.getStartDateTimeOfDay(
                            e.getRepaymentDate()).toDate(), val -> IntegerUtil.subtract(val.getInterest(), val.getAmount())
                        )
                );
        // 存在提前还款
        if (normalPlans.size() != refundTrialOrder.getOriginalStagePlans().size()) {
            // 提前还款金额
            int earlyRepayAmt = hadRepayAmount - normalPlans.stream().mapToInt(OrdersInfo.PlanInfo::getAmount).sum() - Math.max(throughInterestRefundAmount, 0);
            planInfoMap.put(DateUtil.getStartDateTimeOfDay(refundTrialOrder.getRepayDate()).toDate(), earlyRepayAmt);
        }
        return FunctionTools.calcIRRByDay(refundTrialOrder.getPrincipal(), refundTrialOrder.getFirstInterestDate(), planInfoMap);
    }

    /**
     * 不管穿逾期
     *
     * @param refundTrialOrder
     */
    private int notThroughInterest(RefundTrialOrder refundTrialOrder, int startStage) {

        //原始订单开始还款的分期前的所有罚息+滞纳金
        int beforeOriginalInterest = 0;

        for (OrdersInfo.PlanInfo planInfo : refundTrialOrder.getOriginalStagePlans()) {
            if (planInfo.getStageNo() < startStage) {
                beforeOriginalInterest = beforeOriginalInterest + planInfo.getInterest() + planInfo.getLateFee();
            }
        }

        return beforeOriginalInterest;
    }

    /**
     * 贯穿逾期
     *
     * @param refundTrialOrder
     * @param startStage
     * @return
     */
    private int throughInterest(RefundTrialOrder refundTrialOrder, int startStage) {
        // 罚息费率改取借据
        BigDecimal interestRate = ObjectUtils.defaultIfNull(refundTrialOrder.getPenRate(), BigDecimal.valueOf(0.001));
        int totalInterest = 0;
        //按分期实际还款日重新计算罚息
        for (OrdersInfo.PlanInfo planInfo : refundTrialOrder.getOriginalStagePlans()) {
            int days = DateUtil.getDaysBetween(planInfo.getRepaymentDate(), planInfo.getRepaidAt());
            if (days > 90) {
                // 贯穿罚息场景，罚息重算天数超过90，按90天重算
                log.info("分期：{}罚息重算天数:{},超过90天，按90天重算", planInfo.getStagePlanNo(), days);
                days = 90;
            }

            if (days > 0) {
                BigDecimal interest = new BigDecimal(planInfo.getPrincipal()).multiply(interestRate).multiply(new BigDecimal(days)).setScale(0, RoundingMode.HALF_UP);
                totalInterest += interest.intValue();
            }
        }
        return totalInterest;
    }

    int getMaxFeeAmount(RefundTrialOrder refundTrialOrder, int startStage, int usedDays) {
        //按上限费率标准等额本息计算分期计划
        List<LendTrialResp> standardPlanList = earlySettleByHighestIrr.getStandardPlanList(refundTrialOrder.getPrincipal(), refundTrialOrder.getTotalStage(), refundTrialOrder.getFundFeeRateLimit());

        if(ObjectUtils.defaultIfNull(refundTrialOrder.getIsBill(), false)){
            //账期制第一期按日计息重新计算
            OrdersInfo.PlanInfo firstPlan = refundTrialOrder.getOriginalStagePlans().get(0);
            //退款试算，算头算尾，reTrialFirstPlan方法算头不算尾，这里把起息日减一天
            Date firstInterestDate = new DateTime(refundTrialOrder.getFirstInterestDate()).minusDays(1).toDate();
            standardPlanList = earlySettleByHighestIrr.reTrialFirstPlan(firstInterestDate, refundTrialOrder.getPrincipal()
                    , refundTrialOrder.getFundFeeRateLimit(), standardPlanList, firstPlan);
        }

        //占用本金
        int totalPrincipal = standardPlanList.stream().filter(planInfo -> planInfo.getStage() >= startStage).mapToInt(LendTrialResp::getPrincipal).sum();

        //提前结清分期之前的分期息费金额
        int beforeStandardAmount = standardPlanList.stream().filter(planInfo -> planInfo.getStage() < startStage).mapToInt(planInfo -> planInfo.getFee() + planInfo.getWarrantyFee()).sum();

        int feeByDay = FunctionTools.calcFeeByDay(totalPrincipal, refundTrialOrder.getFundFeeRateLimit(), usedDays);

        //上限息费,不包含罚息滞纳金
        int maxFeeAmount = beforeStandardAmount + feeByDay;

        //如果结清日期为订单最后一期的还款日，挡板=beforeStandardAmount + 最后一期费用
        OrdersInfo.PlanInfo lastPlan = refundTrialOrder.getOriginalStagePlans().get(refundTrialOrder.getOriginalStagePlans().size() - 1);

        if (startStage == lastPlan.getStageNo() && DateUtil.getDaysBetween(refundTrialOrder.getRepayDate(), lastPlan.getRepaymentDate()) == 0) {

            maxFeeAmount = standardPlanList.stream().mapToInt(planInfo -> planInfo.getFee() + planInfo.getWarrantyFee()).sum();
        }
        return maxFeeAmount;
    }

    /**
     * apr退款试算
     * @param refundTrialOrder
     * @return
     */
    public RefundTrialOrderResp refundTrialByApr(RefundTrialOrder refundTrialOrder) {
        List<OrdersInfo.PlanInfo> sortPlanInfo =  refundTrialOrder.getOriginalStagePlans().stream().sorted(Comparator.comparing(OrdersInfo.PlanInfo::getStageNo)).collect(Collectors.toList());
        refundTrialOrder.setOriginalStagePlans(sortPlanInfo);
        //根据还款日计算开始还款的分期
        int earlySettleStage = earlySettleByHighestIrr.getEarlySettleStageNo(refundTrialOrder.getOriginalStagePlans(), refundTrialOrder.getRepayDate());

        if(earlySettleStage > refundTrialOrder.getTotalStage()) {
            earlySettleStage = refundTrialOrder.getTotalStage();
        }

        BigDecimal monthFeeRate = refundTrialOrder.getFundFeeRateLimit().divide(new BigDecimal(12), 15, RoundingMode.HALF_UP);

        //apr挡板金额
        int maxAmount = new BigDecimal(refundTrialOrder.getPrincipal())
                .multiply(monthFeeRate)
                .multiply(new BigDecimal(earlySettleStage))
                .setScale(0, RoundingMode.HALF_UP)
                .intValue();

        //订单已还金额
        int hadRepayAmount = refundTrialOrder.getOriginalStagePlans()
                .stream()
                .mapToInt(OrdersInfo.PlanInfo::getAmount)
                .sum();
        int hadRepayInterest = refundTrialOrder.getOriginalStagePlans()
                .stream()
                .mapToInt(planInfo -> ObjectUtils.defaultIfNull(planInfo.getInterest(), 0) + ObjectUtils.defaultIfNull(planInfo.getLateFee(), 0)
                ).sum();
        //已还息费
        int hadRepayFee = hadRepayAmount - refundTrialOrder.getPrincipal() - hadRepayInterest;

        //已退款金额
        int refundedAmount = ObjectUtils.defaultIfNull(refundTrialOrder.getRefundedAmount(), 0);

        int refundAmount = Math.max(hadRepayFee - maxAmount - refundedAmount, 0);

        // 订单最大可收金额
        int maxLimitAmt = maxAmount + refundTrialOrder.getPrincipal();
        BigDecimal orderSettleRate = calcRealIrrByDay(refundTrialOrder, refundAmount);

        return RefundTrialOrderResp.builder()
                .orderNo(refundTrialOrder.getOrderNo())
                .notThroughInterestRefundAmount(refundAmount)
                .throughInterestRefundAmount(refundAmount)
                .orderSettleRate(orderSettleRate)
                .maxLimitAmt(maxLimitAmt)
                .build();

    }


    public void calcRefundAmt(List<OrderInfoBo> orderList,Date repayDate, Map<String, RepaymentOrderResult> orderResultMap,boolean isBill) {
        try {
            //构建退款请求
            RefundTrialReqV2 refundTrialReqV2 = buildRefundTrialReq(orderList, repayDate, orderResultMap, isBill);
            if(CollectionUtil.isNotEmpty(refundTrialReqV2.getRepayStageOrders())) {
                RefundTrialRespV2 refundTrialResp = repaymentTrialService.refundTrial(refundTrialReqV2);
                refundTrialResp.getOrderRespList().forEach(refundOrder->{
                    RepaymentOrderResult orderResult = orderResultMap.get(refundOrder.getOrderNo());
                    if(orderResult != null) {
                        orderResult.setRefundAmount(refundOrder.getRefundAmount());
                        orderResult.setOrderLimitAmt(refundOrder.getMaxLimitAmt());
                        orderResult.setOrderSettleRate(refundOrder.getOrderSettleRate());
                    }
                });
            }
        } catch (Exception e) {
            log.error("【还款试算V4】计算退款挡板相关数据异常：", e);
        }
    }

    /**
     * 还款试算V3接口bizflow流程构建退款试算请求
     *
     * @param orderResults 订单试算结果 - 获取还款试算订单信息
     * @param isBill
     * @return
     */
    public RefundTrialReqV2 buildRefundTrialReq(List<OrderInfoBo> orderList, Date repayDate, Map<String, RepaymentOrderResult> orderResults, boolean isBill) {
        List<RefundTrialOrderV2> repayStageOrders = new ArrayList<>();
        Map<String, OrderInfoBo> orderInfoBoMap = orderList.stream().collect(Collectors.toMap(OrderInfoBo::getOrderNo, Function.identity()));

        for (Map.Entry<String, RepaymentOrderResult> orderResult : orderResults.entrySet()) {
            RepaymentOrderResult result = orderResult.getValue();
            RefundTrialOrderV2 refundTrialOrderV2 = new RefundTrialOrderV2();
            OrderInfoBo orderInfoBo = orderInfoBoMap.get(result.getOrderNo());
            if (orderInfoBo == null) {
                continue;
            }
            //全部结清订单才计算refundAmt
            boolean isAllPayOffFlag = getAllPayOffFlag(result.getRepaymentPlanResults(), orderInfoBo);
            if (isAllPayOffFlag) {
                //1.基于原始分期信息构建所有分期明细
                Map<String, RepayStagePlanBo> stagePlanBoMap = orderInfoBo.getOriginalStagePlanList().stream().map(original -> {
                    RepayStagePlanBo repayStagePlanBo = new RepayStagePlanBo();
                    repayStagePlanBo.setStageNo(original.getStageNo());
                    repayStagePlanBo.setStagePlanNo(original.getStagePlanNo());
                    repayStagePlanBo.setRepaidAt(getRepaidAt(original.getRepaidAt(), repayDate));
                    repayStagePlanBo.setRepaymentDate(original.getRepaymentDate());
                    buildComponentAmount(original.getAdjustAmountInfoBo(), repayStagePlanBo);
                    return repayStagePlanBo;
                }).collect(Collectors.toMap(RepayStagePlanBo::getStagePlanNo, Function.identity()));

                //2.基于试算结果覆盖最新试算后金额
                result.getRepaymentPlanResults().forEach(trialPlan->{
                    RepayStagePlanBo repayStagePlanBo = stagePlanBoMap.get(trialPlan.getStagePlanNo());
                    Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = trialPlan.getAdjustAmountInfoBo();
                    buildComponentAmount(adjustAmountInfoBoMap, repayStagePlanBo);
                    stagePlanBoMap.put(trialPlan.getStagePlanNo(), repayStagePlanBo);
                });

                refundTrialOrderV2.setOriginalStagePlans(new ArrayList<>(stagePlanBoMap.values()));

                refundTrialOrderV2.setSettleConfigs(orderInfoBo.getSettleConfigs());
                refundTrialOrderV2.setCalculatorVersion(orderInfoBo.getCalculatorVersion());
                refundTrialOrderV2.setAnnualFeeRate(orderInfoBo.getAnnualFeeRate());
                refundTrialOrderV2.setBank(orderInfoBo.getBank());
                refundTrialOrderV2.setAssetId(orderInfoBo.getAssetId());
                refundTrialOrderV2.setFirstInterestDate(orderInfoBo.getFirstInterestDate());
                refundTrialOrderV2.setIsBill(isBill);
                refundTrialOrderV2.setOrderNo(orderInfoBo.getOrderNo());
                refundTrialOrderV2.setPrincipal(orderInfoBo.getPrincipal());
                refundTrialOrderV2.setProductCd(orderInfoBo.getProductCd());
                refundTrialOrderV2.setRepayDate(repayDate);
                refundTrialOrderV2.setTotalStage(orderInfoBo.getTotalStage());
                repayStageOrders.add(refundTrialOrderV2);
            }
        }
        RefundTrialReqV2 refundTrialReqV2 = new RefundTrialReqV2();
        refundTrialReqV2.setRepayStageOrders(repayStageOrders);
        return refundTrialReqV2;
    }

    /**
     * 获取结清时间
     * repaidAt为空 - 结清时间取当前时间
     * @param repaidAt - 原始分期列表中的结清时间
     * @param nowDate - 当前时间
     * @return
     */
    private Date getRepaidAt(Date repaidAt, Date nowDate) {
        if(repaidAt == null) {
            return nowDate;
        }
        return repaidAt;
    }

    /**
     * 各成分金额赋值
     * @param adjustAmountInfoBo
     * @param repayStagePlanBo
     */
    private void buildComponentAmount(Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo,
                                      RepayStagePlanBo repayStagePlanBo) {
        if(adjustAmountInfoBo == null) {
            return ;
        }
        repayStagePlanBo.setPrincipal(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.PRINCIPAL)));
        repayStagePlanBo.setLeftPrincipal(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.PRINCIPAL)));
        repayStagePlanBo.setFee(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.FEE)));
        repayStagePlanBo.setLeftFee(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.FEE)));
        repayStagePlanBo.setWarrantyFee(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.WARRANTY_FEE)));
        repayStagePlanBo.setLeftWarrantyFee(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.WARRANTY_FEE)));
        repayStagePlanBo.setAmcFee(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.AMC_FEE)));
        repayStagePlanBo.setLeftAmcFee(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.AMC_FEE)));
        repayStagePlanBo.setInterest(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.INTEREST)));
        repayStagePlanBo.setLeftInterest(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.INTEREST)));
        repayStagePlanBo.setLateFee(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.LATE_FEE)));
        repayStagePlanBo.setLeftLateFee(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.LATE_FEE)));
        repayStagePlanBo.setPrepaymentFee(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.EARLY_SETTLE_FEE)));
        repayStagePlanBo.setLeftPrepaymentFee(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.EARLY_SETTLE_FEE)));
        repayStagePlanBo.setCompoundInterest(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.COMPOUND_INTEREST)));
        repayStagePlanBo.setLeftCompoundInterest(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.COMPOUND_INTEREST)));
        //AMOUNT金额由各成分汇总
        repayStagePlanBo.setAmount(repayStagePlanBo.getPrincipal()+repayStagePlanBo.getFee()+repayStagePlanBo.getWarrantyFee()+
                repayStagePlanBo.getAmcFee()+
                repayStagePlanBo.getInterest()+repayStagePlanBo.getLateFee()+repayStagePlanBo.getPrepaymentFee()+repayStagePlanBo.getCompoundInterest());
        repayStagePlanBo.setLeftAmount(repayStagePlanBo.getLeftPrincipal()+repayStagePlanBo.getLeftFee()+repayStagePlanBo.getLeftWarrantyFee()+
                repayStagePlanBo.getLeftAmcFee()+
                repayStagePlanBo.getLeftInterest()+repayStagePlanBo.getLeftLateFee()+repayStagePlanBo.getLeftPrepaymentFee()+repayStagePlanBo.getLeftCompoundInterest());
    }

    /**
     * 获取成分的未还金额
     * @param adjustAmountInfoBo
     * @return
     */
    private static Integer getComponentLeftAmount(AdjustAmountInfoBo adjustAmountInfoBo) {
        if(adjustAmountInfoBo != null) {
            return adjustAmountInfoBo.getPostLeftValue();
        }
        return 0;
    }
    /**
     * 获取成分的应还金额
     * @param adjustAmountInfoBo
     * @return
     */
    private Integer getComponentAmount(AdjustAmountInfoBo adjustAmountInfoBo) {
        if(adjustAmountInfoBo != null) {
            return adjustAmountInfoBo.getPostValue();
        }
        return 0;
    }

    /**
     * 订单是否全结清标示
     * 判断条件：1.是否包含最后一期 2.是否结清
     * @param repaymentPlanResults 当前还款试算的分期（可能不包含最后一期，需判断）
     * @return
     */
    private boolean getAllPayOffFlag(List<RepaymentPlanResult> repaymentPlanResults, OrderInfoBo orderInfoBo){
        //最后一期
        StagePlanInfoBo lastPlan = orderInfoBo.getOriginalStagePlanList().get(orderInfoBo.getTotalStage() - 1);

        //还款的分期
        List<Integer> repayStageNos = repaymentPlanResults
                .stream()
                .map(RepaymentPlanResult::getStageNo)
                .collect(Collectors.toList());

        //还款分期包含最后一期
        if (!repayStageNos.contains(lastPlan.getStageNo())) {
            return false;
        }

        //是否还有剩余金额未还清
        int leftAmount = repaymentPlanResults.stream().mapToInt(RepaymentPlanResult::getLeftAmount).reduce(0,Integer::sum);
        if(leftAmount == 0) {
            return true;
        }
        return false;
    }
}
