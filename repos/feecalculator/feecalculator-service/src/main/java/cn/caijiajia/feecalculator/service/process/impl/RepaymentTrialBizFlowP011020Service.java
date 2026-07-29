package cn.caijiajia.feecalculator.service.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.context.RepaymentTrialContext;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v2.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeDetailByDeduct;
import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeOrderTrial;
import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeTrialRespV2;
import cn.caijiajia.feecalculator.service.process.AbstractRepayBizFlowService;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

/**
 * @program feecalculator-parent
 * @description:
 * @author: moruihai
 * @create: 2020/05/18 19:56
 */
@Slf4j
@Service("P011020")
public class RepaymentTrialBizFlowP011020Service extends AbstractRepayBizFlowService {
    @Override
    public ProcessResult process(RepaymentTrialContext repayContext) {
        IncomeTrialRespV2 incomeTrialRespV2 = BeanCopyUtil.depthCopy(repayContext.getIncomeTrialResp(), IncomeTrialRespV2.class);
        repayContext.setIncomeTrialRespV2(buildResp(incomeTrialRespV2));
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.P011020;
    }

    private IncomeTrialRespV2 buildResp(IncomeTrialRespV2 incomeTrialRespV2){
        int reduceValue = 0;

        for (IncomeDetailByDeduct incomeDetailByDeduct : incomeTrialRespV2.getIncomeDetailByDeducts()){
            if(CollectionUtils.isNotEmpty(incomeDetailByDeduct.getIncomeOrderTrials())){
                for (IncomeOrderTrial incomeOrderTrial : incomeDetailByDeduct.getIncomeOrderTrials()){

                    if(CollectionUtils.isNotEmpty(incomeOrderTrial.getIncomePlanTrial())){
                        int orderReduceAmount = incomeOrderTrial.getIncomePlanTrial().stream().mapToInt(incomePlanTrial -> {
                            if(incomePlanTrial.getAdjustAmountInfoBo() != null){
                                return incomePlanTrial.getAdjustAmountInfoBo()
                                        .get(ComponentsEnum.AMOUNT)
                                        .getReduceValue();
                            }
                            return 0;
                        }).sum();

                        incomeOrderTrial.setReduceValue(orderReduceAmount);

                        reduceValue += orderReduceAmount;
                    }
                }
            }
        }

        incomeTrialRespV2.setReduceValue(reduceValue);

        return incomeTrialRespV2;
    }
}
