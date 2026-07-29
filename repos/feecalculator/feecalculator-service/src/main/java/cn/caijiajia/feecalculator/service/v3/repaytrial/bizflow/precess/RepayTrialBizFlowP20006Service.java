package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.PlanStatusEnum;
import cn.caijiajia.feecalculator.common.constant.RepayTxnModel;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BillRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.feecalculator.common.v3.resp.*;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.OrderService;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2021-01-21 14:17
 */
@Service("P20006")
public class RepayTrialBizFlowP20006Service extends BaseBillRepayTrialBizFlowProcess {

    public static final String COUPON_NONE = "NONE";

    @Autowired
    private OrderInfoService orderInfoService;
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    protected ProcessResult process(BillRepayBizFlowContext repayBizFlowContext) {
        long stTim = System.currentTimeMillis();
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayBizFlowContext.getRepaymentTrialRespV3();

        BizFlowRepaymentTrialBo repaymentTrialBo = repayBizFlowContext.getRepaymentTrialBo();

        Map<String, RepaymentOrderResult> orderResultMap = buildOrderResult(repaymentTrialRespV3.getRepaymentDetailByDeducts()
                , repaymentTrialBo.getOrderList(), repayBizFlowContext.getRepayCoupon(),repaymentTrialBo.getRepayDate());
        // 入账明细赋值结息时间、还款模式字段
        RepayTrialBizFlowP10005Service.setRepayModelAndSettleFeeDate(repaymentTrialRespV3.getRepaymentDetailByDeducts(), orderResultMap);

        //构造订单还款配置
        JSONObject repayConfig = buildRepayConfigResp(repaymentTrialBo.getOrderList());
        repaymentTrialRespV3.setOrderResultMap(orderResultMap);
        repaymentTrialRespV3.setRepayTrialConfigsMap(repayConfig);


        List<CouponRepaymentTrialResp> couponRepaymentTrialResps = repayBizFlowContext.getCouponRepaymentTrialResps() == null
                ? Lists.newArrayList() : repayBizFlowContext.getCouponRepaymentTrialResps();

        CouponRepaymentTrialResp couponRepaymentTrialResp = CouponRepaymentTrialResp.builder()
                .coupon(repayBizFlowContext.getRepayCoupon())
                .repaymentTrialRespV3(repaymentTrialRespV3)
                .build();

        couponRepaymentTrialResps.add(couponRepaymentTrialResp);

        repayBizFlowContext.setCouponRepaymentTrialResps(couponRepaymentTrialResps);

        //bizflow耗时监控
        logMonitorService.bizflowLogMonitor(LogMonitorKeyEnum.REPAY_TRIAL_BIZFLOW_TIME_CONSUME, "P20006-构造试算响应", stTim);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "P20006-构造试算响应";
    }

    /**
     * 构造订单终态结果
     */
    public Map<String, RepaymentOrderResult> buildOrderResult(List<RepaymentDetailByDeduct> repaymentDetails
            , List<OrderInfoBo> repayOrder, RepayCoupon repayCoupon, Date repayDate) {
        Map<String, RepaymentOrderResult> orderResultMap = Maps.newHashMap();

        Map<String, OrderInfoBo> orderBoMap = repayOrder.stream()
                .collect(Collectors.toMap(OrderInfoBo::getOrderNo, Function.identity(), (oldValue, newValue) -> newValue));

        repaymentDetails.forEach(deductDetail -> {
            List<IncomeOrderTrialFeign> repaymentOrderInfos = deductDetail.getRepaymentOrderInfos();

            if (CollectionUtils.isNotEmpty(repaymentOrderInfos)) {
                repaymentOrderInfos.forEach(orderTrialInfo -> {
                    OrderInfoBo orderBo = orderBoMap.get(orderTrialInfo.getBillNo());
                    if (!orderResultMap.containsKey(orderTrialInfo.getBillNo())) {
                        Map<String, StagePlanInfoBo> planBoMap = orderBo.getOriginalStagePlanList()
                                .stream()
                                .collect(Collectors.toMap(StagePlanInfoBo::getStagePlanNo, Function.identity()));

                        List<RepaymentPlanResult> repaymentPlanResults = getRepaymentPlanResults(orderTrialInfo, planBoMap);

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

        orderResultMap.values().forEach(orderResult -> {
            int repayAmount = 0, couponReduceAmount = 0, rebateAmount =0;
            for (RepaymentPlanResult planResult : orderResult.getRepaymentPlanResults()) {
                AdjustAmountInfoBo amountInfoBo = planResult.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT);
                repayAmount += planResult.getRepayAmount();

                //还款券统计该优惠金额
                if(repayCoupon != null && !COUPON_NONE.equals(repayCoupon.getCouponType().name())) {
                    couponReduceAmount += amountInfoBo.getRepayCouponDownValue();
                }

                if (amountInfoBo.getPostLeftValue() != 0) {
                    planResult.setPlanStatus(PlanStatusEnum.LENDING);
                } else if (amountInfoBo.getPreValue() == amountInfoBo.getPreLeftValue()) {
                    //一次性结清
                    planResult.setPlanStatus(PlanStatusEnum.ONCE_PAY_OFF);
                } else {
                    planResult.setPlanStatus(PlanStatusEnum.PAY_OFF);
                }

                //统计返现总金额
                for(AdjustAmountInfoBo adjustAmountInfoBo : planResult.getAdjustAmountInfoBo().values()) {
                    rebateAmount += adjustAmountInfoBo.getPostRebateValue();
                }
            }

            orderResult.setRebateValue(rebateAmount);
            orderResult.setRepayAmount(repayAmount);
            orderResult.setCouponReduceValue(couponReduceAmount);
            OrderInfoBo orderInfoBo = orderBoMap.get(orderResult.getOrderNo());
            Date settleFeeDate = orderInfoService.calcSettleFeeDate(orderResult.getRepaymentPlanResults(), orderInfoBo, repayDate);
            orderResult.setSettleFeeDate(settleFeeDate);

            // 重算还款模式
            RepayTxnModel.RepayResult repayResult = calcRepayResult(orderResult, orderInfoBo);
            RepayTxnModel repayTxnModel = RepayTxnModel.transferTxnModel(orderInfoBo.getRepayPeriod(), orderInfoBo.getRepayCount(), repayResult);
            orderResult.setRepayTxnModel(repayTxnModel);
        });

        return orderResultMap;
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

    private List<RepaymentPlanResult> getRepaymentPlanResults(IncomeOrderTrialFeign orderTrialInfo, Map<String, StagePlanInfoBo> planBoMap) {
        List<RepaymentPlanResult> repaymentPlanResults = Lists.newArrayList();

        orderTrialInfo.getIncomePlanTrialList().forEach(incomePlanTrial -> {
            StagePlanInfoBo stagePlanBo = planBoMap.get(incomePlanTrial.getTermId());

            RepaymentPlanResult planResult = getRepaymentPlanResult(incomePlanTrial, stagePlanBo);

            repaymentPlanResults.add(planResult);
        });
        return repaymentPlanResults;
    }

    private RepaymentPlanResult getRepaymentPlanResult(IncomePlanTrialFeign incomePlanTrial, StagePlanInfoBo stagePlanBo) {
        RepaymentPlanResult planResult = new RepaymentPlanResult();
        planResult.setStagePlanNo(incomePlanTrial.getTermId());
        planResult.setStageNo(stagePlanBo.getStageNo());
        planResult.setStmtNo(stagePlanBo.getStmtNo());
        planResult.setAmount(incomePlanTrial.getAmount());
        planResult.setLeftAmount(incomePlanTrial.getLeftAmount());
        planResult.setRepayAmount(incomePlanTrial.getRepayAmount());

        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = Maps.newHashMap();
        incomePlanTrial.getAdjustAmountInfoMap().forEach((key, value) -> {
            AdjustAmountInfoBo amountInfoBo = BeanCopyUtil.depthCopy(value, AdjustAmountInfoBo.class);
            adjustAmountInfoBo.put(ComponentsEnum.valueOf(key), amountInfoBo);
        });
        planResult.setAdjustAmountInfoBo(adjustAmountInfoBo);
        return planResult;
    }

    public JSONObject buildRepayConfigResp(List<OrderInfoBo> orderBoList) {
        JSONObject repayTrialConfigs = new JSONObject();
        orderBoList.forEach(orderBo -> {
            repayTrialConfigs.put(orderBo.getOrderNo(), orderBo.getRepayTrialOrderConfigs());
        });
        return repayTrialConfigs;
    }
}
