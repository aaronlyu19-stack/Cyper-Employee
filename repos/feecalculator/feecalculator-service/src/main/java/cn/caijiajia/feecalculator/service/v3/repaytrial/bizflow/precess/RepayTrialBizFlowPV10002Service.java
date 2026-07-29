package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.PlanStatusEnum;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentPlanResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialVirtuallyRespV3;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service("PV10002")
public class RepayTrialBizFlowPV10002Service extends BaseOrderRepayTrialBizFlowProcess {

    @Override
    public String getName() {
        return "PV10002-构造响应";
    }

    @Override
    protected ProcessResult process(OrderRepayBizFlowContext repayBizFlowContext) {
        RepaymentTrialVirtuallyRespV3 virtuallyRespV3 = new RepaymentTrialVirtuallyRespV3();
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayBizFlowContext.getRepaymentTrialRespV3();
        //构建订单明细
        Map<String, RepaymentOrderResult> orderResultMap = repaymentTrialRespV3.getOrderResultMap();
        Map<String, List<StagePlanInfoBo>> exceedPlanMap = repayBizFlowContext.getExceedPlanMap();
        orderResultMap.forEach((orderNo, orderResult)->{
            List<StagePlanInfoBo> exceedPlans = exceedPlanMap.get(orderNo);
            //逾期分期聚合
            if(CollectionUtils.isNotEmpty(exceedPlans)) {
                aggrExceedPlanResult(exceedPlans, orderResult);
            }
        });
        virtuallyRespV3.setOrderResultMap(orderResultMap);
        virtuallyRespV3.setRepayTrialConfigsMap(repaymentTrialRespV3.getRepayTrialConfigsMap());
        repayBizFlowContext.setVirtuallyRespV3(virtuallyRespV3);
        return createSuccessProcessResult();
    }

    /**
     * 逾期非逾期分期聚合
     * @param exceedPlans
     * @param orderResult
     */
    private void aggrExceedPlanResult(List<StagePlanInfoBo> exceedPlans, RepaymentOrderResult orderResult) {
        List<RepaymentPlanResult> repaymentPlanResults = orderResult.getRepaymentPlanResults();
        for (StagePlanInfoBo exceedPlan : exceedPlans) {
            RepaymentPlanResult planResult = getRepaymentPlanResult(exceedPlan);
            orderResult.setRepayAmount(orderResult.getRepayAmount() + planResult.getRepayAmount());
            orderResult.setRealTotPrincipal(orderResult.getRealTotPrincipal() + getRealRepayAmount(ComponentsEnum.PRINCIPAL, planResult));
            orderResult.setRealTotFee(orderResult.getRealTotFee() + getRealRepayAmount(ComponentsEnum.FEE, planResult));
            orderResult.setRealTotWarrantyFee(orderResult.getRealTotWarrantyFee() + getRealRepayAmount(ComponentsEnum.WARRANTY_FEE, planResult));
            orderResult.setRealTotAmcFee(orderResult.getRealTotAmcFee() + getRealRepayAmount(ComponentsEnum.AMC_FEE, planResult));
            repaymentPlanResults.add(planResult);
        }
        //按照分期号排序
        List<RepaymentPlanResult> sortPlanResults = repaymentPlanResults.stream().sorted(Comparator.comparing(RepaymentPlanResult::getStageNo)).collect(Collectors.toList());
        orderResult.setRepaymentPlanResults(sortPlanResults);
    }

    /**
     * 获取成分实际还款金额
     * @return
     */
    private Integer getRealRepayAmount(ComponentsEnum componentsEnum, RepaymentPlanResult planResult) {
        AdjustAmountInfoBo adjustAmountInfoBo = planResult.getAdjustAmountInfoBo().get(componentsEnum);
        if(adjustAmountInfoBo != null) {
            return adjustAmountInfoBo.getRepayValue();
        }
        return 0;
    }

    private RepaymentPlanResult getRepaymentPlanResult(StagePlanInfoBo stagePlanBo) {
        RepaymentPlanResult planResult = new RepaymentPlanResult();
        planResult.setStagePlanNo(stagePlanBo.getStagePlanNo());
        planResult.setStageNo(stagePlanBo.getStageNo());
        planResult.setStmtNo(stagePlanBo.getStmtNo());
        planResult.setLeftAmount(0);
        planResult.setPmtDueDate(stagePlanBo.getRepaymentDate());
        planResult.setPlanStatus(PlanStatusEnum.ONCE_PAY_OFF);
        int amount = 0;
        int repayAmount = 0;
        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = new HashMap<>();
        for (Map.Entry<ComponentsEnum, AdjustAmountInfoBo> entry : stagePlanBo.getAdjustAmountInfoBo().entrySet()) {
            AdjustAmountInfoBo adjustAmountInfoBo = entry.getValue();
            amount += adjustAmountInfoBo.getPostValue();
            repayAmount += adjustAmountInfoBo.getPostLeftValue();
            //成分变动
            AdjustAmountInfoBo updAmountInfo = updateAdjustAmountInfo(adjustAmountInfoBo);
            adjustAmountInfoBoMap.put(entry.getKey(), updAmountInfo);
        }
        planResult.setAdjustAmountInfoBo(adjustAmountInfoBoMap);

        if(stagePlanBo.getSubAdjustAmountInfoBo() != null) {
            Map<SubComponentsEnum, AdjustAmountInfoBo> subAdjustAmountInfoBo = new HashMap<>();
            stagePlanBo.getSubAdjustAmountInfoBo()
                    .forEach((subComponentsEnum, adjustAmountInfoBo) -> {
                        AdjustAmountInfoBo updSubAmountInfo = updateAdjustAmountInfo(adjustAmountInfoBo);
                        subAdjustAmountInfoBo.put(subComponentsEnum, updSubAmountInfo); });
            planResult.setSubAdjustAmountInfoBo(subAdjustAmountInfoBo);
        }

        planResult.setAmount(amount);
        planResult.setRepayAmount(repayAmount);
        return planResult;
    }

    /**
     * 逾期分期,明细变动
     * @param adjustAmountInfoBo
     * @return
     */
    private AdjustAmountInfoBo updateAdjustAmountInfo(AdjustAmountInfoBo adjustAmountInfoBo) {
        adjustAmountInfoBo.setPostValue(0);
        adjustAmountInfoBo.setChangeValue(adjustAmountInfoBo.getPostValue() - adjustAmountInfoBo.getPreValue());

        adjustAmountInfoBo.setPostLeftValue(0);
        adjustAmountInfoBo.setChangeLeftValue(adjustAmountInfoBo.getPostLeftValue() - adjustAmountInfoBo.getPreLeftValue());

        adjustAmountInfoBo.setPostRebateValue(0);
        adjustAmountInfoBo.setChangeRebateValue(adjustAmountInfoBo.getPostRebateValue() - adjustAmountInfoBo.getPreRebateValue());

        adjustAmountInfoBo.setReduceValue(0);
        adjustAmountInfoBo.setRepayCouponDownValue(0);
        adjustAmountInfoBo.setRepayValue(adjustAmountInfoBo.getPreLeftValue() - adjustAmountInfoBo.getPostLeftValue());
        return adjustAmountInfoBo;
    }














}
