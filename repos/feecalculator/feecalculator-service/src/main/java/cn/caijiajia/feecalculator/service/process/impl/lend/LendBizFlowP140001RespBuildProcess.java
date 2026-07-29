package cn.caijiajia.feecalculator.service.process.impl.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialContext;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.process.AbstractLendBizFlowService;
import cn.caijiajia.feecalculator.service.v2.loantrial.LoanTrialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * sparkling响应处理
 */
@Component("LendBizFlowP140001")
public class LendBizFlowP140001RespBuildProcess extends AbstractLendBizFlowService {
    @Autowired
    private LogMonitorService logMonitorService;
    @Autowired
    private LoanTrialService loanTrialService;
    @Override
    public String getName() {
        return BizFlowNodeEnum.lendResponseBuildServiceProcess.name();
    }

    @Override
    public ProcessResult process(ProcessContext<LoanTrialContext> processContext) {

        LoanTrialContext context = processContext.getRequestParam();
        List<TrialStagePlan> respTrialStagePlans = context.getTrialStagePlans();
        LoanTrialBo loanTrialBo = context.getLoanTrialBo();

        LoanTrialResp loanTrialResp = loanTrialService.buildLoanTrialResp(loanTrialBo, respTrialStagePlans);
        processContext.getRequestParam().setLoanTrialResp(loanTrialResp);
        return createSuccessProcessResult();
    }
}
