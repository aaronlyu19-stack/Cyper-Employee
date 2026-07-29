package cn.caijiajia.loancore.component.processor.lend.joint;

import cn.caijiajia.loancore.common.bean.JointSubLoanTrial;
import cn.caijiajia.loancore.common.resp.JointSubTermTrial;
import cn.caijiajia.loancore.common.resp.LendTrialResp;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.mapper.LendMapper;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.JointLendTrialContext;
import cn.caijiajia.loancore.component.processor.lend.context.LendTrialContext;
import cn.caijiajia.loancore.function.enums.processor.lend.JointSubLendTrialProcessorType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;


/**
 * desc:联合贷子借据计划试算
 *
 * @author 1+7
 * @date 2025/5/9 2:10 PM
 */
@Component
public class JointSubLendTrialProcessor extends BaseLendProcessor<JointLendTrialContext> {
    @Autowired
    private ProcessorChain processorChain;
    @Override
    protected ExecuteStatus doProcess(JointLendTrialContext jointContext) {
        jointContext.getSubLoanTrials().forEach(subLoanTrial -> {
            LendTrialContext context = jointLendTrialProcess(jointContext, subLoanTrial);
            LendTrialResp lendTrialResp = context.getResult();
            List<JointSubTermTrial> jointSubTermTrials = LendMapper.INSTANCE.covertTermTrialList(lendTrialResp.getLoan().getTermList());
            subLoanTrial.setJointSubTermTrials(jointSubTermTrials);
        });
        return ExecuteStatus.CONTINUE;
    }

    private LendTrialContext jointLendTrialProcess(JointLendTrialContext jointContext, JointSubLoanTrial subLoanTrial) {
        LoanBO loanBO = jointContext.getLoan();
        LoanBO subLoanBO = LendMapper.INSTANCE.copy(loanBO);
        subLoanBO.setAssetId(subLoanTrial.getSubAssetId());
        subLoanBO.setWithdrawAmt(subLoanTrial.getPrincipal());
        LendTrialContext context = new LendTrialContext();
        context.setLoan(subLoanBO);
        context.setLendConfig(jointContext.getLendConfig());
        processorChain.doProcess(context, JointSubLendTrialProcessorType.getProcessorList());
        return context;
    }
}
