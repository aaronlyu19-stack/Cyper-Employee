package cn.caijiajia.feecalculator.service.v4.order;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.PlanStatusEnum;
import cn.caijiajia.feecalculator.common.v3.bo.NegotiateRepaymentStagePlan;
import cn.caijiajia.feecalculator.common.v3.resp.NegotiateRepaymentPlanResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.common.v4.bo.OrderRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.v4.BaseRepayTrialBizFlowProcess;
import cn.caijiajia.feecalculator.service.v4.RepayProcessBeanNameV4;
import cn.sunline.feignclient.model.tfc.IncomeNegotiatePlanTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 协商还款订单试算结果处理
 *
 * @author 1+7
 * @date 2023/12/8 下午3:42
 */
@Service("order70001NegotiateIncome")
public class OrderRepayProcess70001NegotiateIncome extends BaseRepayTrialBizFlowProcess<OrderRepayBizFlowContextV4> {

    @Override
    protected ProcessResult process(ProcessContext<OrderRepayBizFlowContextV4> contextV4ProcessContext, OrderRepayBizFlowContextV4 repayBizFlowContext) {
        if (MapUtils.isEmpty(repayBizFlowContext.getNegatePlanMap())) {
            return createSuccessProcessResult();
        }
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayBizFlowContext.getRepaymentTrialRespV3();
        List<RepaymentDetailByDeduct> repaymentDetailByDeducts = repaymentTrialRespV3.getRepaymentDetailByDeducts();
        Map<String, List<NegotiateRepaymentPlanResult>> planResultMapByBillNo = initPlanResult(repayBizFlowContext.getNegatePlanMap());
        repaymentDetailByDeducts.stream()
                .sorted(Comparator.comparing(RepaymentDetailByDeduct::getIncomeOrder))
                .forEach(repaymentDetailByDeduct -> {
                    List<IncomeOrderTrialFeign> incomeOrderTrialFeigns = repaymentDetailByDeduct.getRepaymentOrderInfos();
                    incomeOrderTrialFeigns.stream()
                            .filter(incomeOrderTrialFeign -> planResultMapByBillNo.containsKey(incomeOrderTrialFeign.getBillNo()))
                            .forEach(incomeOrderTrialFeign -> {
                                List<NegotiateRepaymentPlanResult> negotiateRepaymentPlanResults = planResultMapByBillNo.get(incomeOrderTrialFeign.getBillNo());
                                int repayAmt = incomeOrderTrialFeign.getRepayAmount();
                                List<IncomeNegotiatePlanTrialFeign> negotiatePlanTrialFeigns = Lists.newArrayList();
                                for (NegotiateRepaymentPlanResult negotiatePlan : negotiateRepaymentPlanResults) {
                                    // 本分期实还金额
                                    int realRepayAmt = Math.min(negotiatePlan.getLeftAmount(), repayAmt);

                                    updateNegotiatePlanResult(negotiatePlan, realRepayAmt);

                                    IncomeNegotiatePlanTrialFeign negotiatePlanTrialFeign = buildIncomeNegotiatePlanDetail(negotiatePlan, realRepayAmt);
                                    negotiatePlanTrialFeigns.add(negotiatePlanTrialFeign);

                                    repayAmt -= realRepayAmt;
                                }
                                incomeOrderTrialFeign.setIncomeNegotiatePlanTrialList(negotiatePlanTrialFeigns);
                            });
                });
        repaymentTrialRespV3.getOrderResultMap().values().forEach(repaymentOrderResult -> {
            List<NegotiateRepaymentPlanResult> negotiatePlanResults = planResultMapByBillNo.get(repaymentOrderResult.getOrderNo());
            repaymentOrderResult.setNegotiatePlanResults(negotiatePlanResults);
        });
        return createSuccessProcessResult();
    }

    private static void updateNegotiatePlanResult(NegotiateRepaymentPlanResult negotiatePlan, int realRepayAmt) {
        negotiatePlan.setLeftAmount(negotiatePlan.getLeftAmount() - realRepayAmt);
        negotiatePlan.setRepayAmount(negotiatePlan.getRepayAmount() + realRepayAmt);
        negotiatePlan.setPlanStatus(negotiatePlan.getLeftAmount() == 0 ?PlanStatusEnum.PAY_OFF.name() : PlanStatusEnum.LENDING.name());
    }

    private static IncomeNegotiatePlanTrialFeign buildIncomeNegotiatePlanDetail(NegotiateRepaymentPlanResult negotiatePlan, int realRepayAmt) {
        IncomeNegotiatePlanTrialFeign negotiatePlanTrialFeign = new IncomeNegotiatePlanTrialFeign();
        negotiatePlanTrialFeign.setTermNo(negotiatePlan.getStageNo());
        negotiatePlanTrialFeign.setAmount(negotiatePlan.getAmount());
        negotiatePlanTrialFeign.setLeftAmount(negotiatePlan.getLeftAmount());
        negotiatePlanTrialFeign.setRepayAmount(realRepayAmt);
        return negotiatePlanTrialFeign;
    }

    private static Map<String, List<NegotiateRepaymentPlanResult>> initPlanResult(Map<String,List<NegotiateRepaymentStagePlan>> negatePlanMap) {
        return negatePlanMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream().map(e -> NegotiateRepaymentPlanResult.builder()
                        .amount(e.getSchdTotalAmt())
                        .leftAmount(e.getUnPaidAmt())
                        .repayAmount(e.getPaidAmt())
                        .stageNo(e.getTermNo())
                        .planStatus(e.getUnPaidAmt() == 0 ? PlanStatusEnum.PAY_OFF.name() : PlanStatusEnum.LENDING.name())
                        .build()
                ).collect(Collectors.toList()),
                (v1, v2) -> v2));
    }

    @Override
    public String getName() {
        return RepayProcessBeanNameV4.ORDER_70001_NEGOTIATE_INCOME.getDesc();
    }

}
