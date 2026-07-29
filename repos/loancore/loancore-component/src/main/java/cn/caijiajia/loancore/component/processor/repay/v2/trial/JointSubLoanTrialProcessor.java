package cn.caijiajia.loancore.component.processor.repay.v2.trial;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.repay.SubRepayBO;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.JointRepayTrialContext;
import cn.caijiajia.loancore.component.processor.repay.context.RepayTrialContext;
import cn.caijiajia.loancore.function.enums.processor.repay.trial.JointSubRepayTrialProcessorType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * desc: 联合贷子借据试算
 *
 * @author 1+7
 * @date 2025/5/20 4:53 PM
 */
@Component
public class JointSubLoanTrialProcessor extends BaseRepayProcessor<JointRepayTrialContext> {
    @Autowired
    private ProcessorChain processorChain;

    @Override
    protected ExecuteStatus doProcess(JointRepayTrialContext jointContext) {
        SubRepayBO subRepayBO = jointContext.getSubRepayBO();
        // 执行联合贷子借据试算
        RepayTrialContext context = jointSubLoanRepayTrialProcess(jointContext);
        subRepayBO.setSubRepayIncomeResult(context.getRepayIncomeResult());
        subRepayBO.setSubRepayAdjustResult(context.getRepayAdjustResult());
        return ExecuteStatus.CONTINUE;
    }

    private RepayTrialContext jointSubLoanRepayTrialProcess(JointRepayTrialContext jointContext) {
        SubRepayBO subRepayBO = jointContext.getSubRepayBO();
        RepayTrialContext context = new RepayTrialContext();
        context.setOrg(jointContext.getOrg());
        context.setBusinessDate(jointContext.getBusinessDate());
        context.setRepayBO(subRepayBO.getRepayBO());
        context.setLoanMap(subRepayBO.getSubLoanMap());
        context.setTermMap(subRepayBO.getSubTermMap());
        context.setCurrentTermMap(subRepayBO.getSubJointCurrentTermMap());
        context.setLendConfigMap(subRepayBO.getSubLendConfigMap());
        context.setRepayConfigMap(subRepayBO.getSubRepayConfigMap());
        // 执行调用处理器链
        processorChain.doProcess(context, JointSubRepayTrialProcessorType.getProcessorList());
        return context;
    }
}
