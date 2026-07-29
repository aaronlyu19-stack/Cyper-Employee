package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.PlanStatusEnum;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bo.NegotiateRepaymentStagePlan;
import cn.caijiajia.feecalculator.common.v3.resp.NegotiateRepaymentPlanResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.sunline.feignclient.model.tfc.IncomeNegotiatePlanTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 协商还款订单试算结果处理
 *
 * @author 1+7
 * @date 2023/12/8 下午3:42
 */
@Service("P100051")
public class RepayTrialBizFlowP100051Service  extends BaseOrderRepayTrialBizFlowProcess {

    @Override
    protected ProcessResult process(OrderRepayBizFlowContext repayBizFlowContext) {
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayBizFlowContext.getRepaymentTrialRespV3();
        Map<String, OrderInfoBo> orderBoMap = repayBizFlowContext.getRepaymentTrialBo().getOrderList().stream()
                .collect(Collectors.toMap(OrderInfoBo::getOrderNo, Function.identity(), (oldValue, newValue) -> newValue));
        List<RepaymentDetailByDeduct> repaymentDetailByDeducts = repaymentTrialRespV3.getRepaymentDetailByDeducts();
        Map<String, List<NegotiateRepaymentPlanResult>> planResultMapByBillNo = initPlanResult(orderBoMap);
        repaymentDetailByDeducts.stream()
                .sorted(Comparator.comparing(RepaymentDetailByDeduct::getIncomeOrder))
                .forEach(repaymentDetailByDeduct -> {
                    List<IncomeOrderTrialFeign> incomeOrderTrialFeigns = repaymentDetailByDeduct.getRepaymentOrderInfos();
                    incomeOrderTrialFeigns.stream()
                            .filter(incomeOrderTrialFeign -> orderBoMap.get(incomeOrderTrialFeign.getBillNo()).isNegotiateOrder())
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

    private static Map<String, List<NegotiateRepaymentPlanResult>> initPlanResult(Map<String, OrderInfoBo> orderBoMap) {
        return orderBoMap.entrySet().stream()
                .filter(entry -> entry.getValue().isNegotiateOrder())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().getNegotiateRepaymentStagePlanList().stream()
                                .map(e -> NegotiateRepaymentPlanResult.builder()
                                        .amount(e.getSchdTotalAmt())
                                        .leftAmount(e.getUnPaidAmt())
                                        .repayAmount(e.getPaidAmt())
                                        .stageNo(e.getTermNo())
                                        .planStatus(e.getUnPaidAmt() == 0 ? PlanStatusEnum.PAY_OFF.name() : PlanStatusEnum.LENDING.name())
                                        .build())
                                .collect(Collectors.toList())
                ));
    }

    @Override
    public String getName() {
        return "P100051-构造协商还款相关试算响应";
    }

}
