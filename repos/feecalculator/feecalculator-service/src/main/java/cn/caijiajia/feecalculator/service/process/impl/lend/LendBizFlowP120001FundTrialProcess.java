package cn.caijiajia.feecalculator.service.process.impl.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialContext;
import cn.caijiajia.feecalculator.service.process.AbstractLendBizFlowService;
import cn.caijiajia.feecalculator.service.v2.loantrial.CalcPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("fundTrialServiceProcess")
@Deprecated
public class LendBizFlowP120001FundTrialProcess extends AbstractLendBizFlowService {

    @Autowired
    private CalcPlanService calcPlanService;

    @Override
    public ProcessResult process(ProcessContext<LoanTrialContext> processContext) {
//        LoanTrialBo loanTrialBo = processContext.getRequestParam().getLoanTrialBo();
//        List<BankStagePlan> bankStagePlanList = calcPlanService.getBankStagePlans(loanTrialBo);
//        loanTrialBo.setBankStagePlans(bankStagePlanList);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return BizFlowNodeEnum.fundTrialServiceProcess.getDesc();
    }
}
