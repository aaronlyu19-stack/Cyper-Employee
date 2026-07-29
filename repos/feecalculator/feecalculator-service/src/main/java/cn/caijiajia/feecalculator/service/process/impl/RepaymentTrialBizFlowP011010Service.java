package cn.caijiajia.feecalculator.service.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.context.RepaymentTrialContext;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeTrialResp;
import cn.caijiajia.feecalculator.service.process.AbstractRepayBizFlowService;
import cn.caijiajia.feecalculator.service.repaytrial.RepayTrialService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @program feecalculator-parent
 * @description:
 * @author: moruihai
 * @create: 2020/05/18 19:54
 */
@Slf4j
@Service("P011010")
public class RepaymentTrialBizFlowP011010Service extends AbstractRepayBizFlowService {
    @Autowired
    private RepayTrialService repayTrialService;

    @Override
    public ProcessResult process(RepaymentTrialContext repayContext) {
        IncomeTrialResp incomeTrialResp = repayTrialService.incomeTrial(repayContext.getIncomeTrialReq());
        repayContext.setIncomeTrialResp(incomeTrialResp);
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.P011010;
    }
}
