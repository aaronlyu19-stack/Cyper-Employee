package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.v3.bo.ComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.common.v3.bo.StagePlanBo;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.RepayTrialTypeEnum;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.TrialDeductsService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-04-14.
 */
@Service
public class OrderTrialDeductsServiceImpl implements TrialDeductsService {

    public static final String TRIAL_DEDUDT = "trialDeducts";

    @Override
    public String getRepayTrialType() {
        return RepayTrialTypeEnum.INNER_COMPUTE.name().concat("_").concat(TRIAL_DEDUDT);
    }

    @Override
    public int orderTotalLeftAmount(OrderBo orderBo) {
        int totalLeftAmount = 0;
        List<Integer> repayPlanNos = orderBo.getRepayStagePlanList()
                .stream()
                .map(StagePlanBo::getStageNo)
                .collect(Collectors.toList());
        List<StagePlanBo> repayPlans = orderBo.getOriginalStagePlanList()
                .stream()
                .filter(stagePlanBo -> repayPlanNos.contains(stagePlanBo.getStageNo()))
                .collect(Collectors.toList());

        for (StagePlanBo stagePlanBo : repayPlans) {
            int leftAmount = stagePlanBo.getComponentAmountMap()
                    .values()
                    .stream()
                    .mapToInt(ComponentAmount::getLeftAmount)
                    .sum();
            if (leftAmount <= 0) {
                throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), String.format("还款分期:%s,已结清,无需还款试算", stagePlanBo.getStagePlanNo()));
            }

            totalLeftAmount += leftAmount;
        }
        return totalLeftAmount;
    }
}
