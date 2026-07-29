package cn.caijiajia.loancore.component.processor.repay.v2.income;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.repay.SubRepayBO;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.JointRepayIncomeContext;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContextV2;
import cn.caijiajia.loancore.function.enums.processor.repay.income.JointSubRepayIncomeProcessorType;
import cn.caijiajia.loancore.repository.dto.SubRepayDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:联合贷子借据还款流程
 *
 * @author 1+7
 * @date 2025/5/20 4:53 PM
 */
@Component
public class JointSubLoanRepayProcessor extends BaseRepayProcessor<JointRepayIncomeContext> {
    @Autowired
    private ProcessorChain processorChain;
    @Override
    protected ExecuteStatus doProcess(JointRepayIncomeContext jointContext) {
        SubRepayBO subRepayBO = jointContext.getSubRepayBO();
        // 执行联合贷子借据入账流程
        RepayIncomeContextV2 context = jointRepayIncomeProcess(jointContext);
        subRepayBO.setSubRepayIncomeResult(context.getRepayIncomeResult());
        subRepayBO.setSubRepayAdjustResult(context.getRepayAdjustResult());

        // key:subBillNo,val:mainBillNo
        Map<String,String> billNoGroupBySub = subRepayBO.getSubLoanMap().values().stream().collect(Collectors.toMap(LoanBO::getBillNo, LoanBO::getMainBillNo));
        jointContext.setBillNoGroupBySub(billNoGroupBySub);

        SubRepayDTO subRepayDTO = context.getSubRepayDTO();
        jointContext.setSubRepayDTO(subRepayDTO);
        return ExecuteStatus.CONTINUE;
    }

    private RepayIncomeContextV2 jointRepayIncomeProcess(JointRepayIncomeContext jointContext) {
        SubRepayBO subRepayBO = jointContext.getSubRepayBO();
        RepayIncomeContextV2 context = new RepayIncomeContextV2();
        context.setOrg(jointContext.getOrg());
        context.setBusinessDate(jointContext.getBusinessDate());
        context.setRepayBO(subRepayBO.getRepayBO());
        context.setLoanMap(subRepayBO.getSubLoanMap());
        context.setTermMap(subRepayBO.getSubTermMap());
        context.setCurrentTermMap(subRepayBO.getSubJointCurrentTermMap());
        context.setLendConfigMap(subRepayBO.getSubLendConfigMap());
        context.setRepayConfigMap(subRepayBO.getSubRepayConfigMap());
        context.setLoanEventMappingConfigMap(jointContext.getLoanEventMappingConfigMap());
        // 执行调用处理器链
        processorChain.doProcess(context, JointSubRepayIncomeProcessorType.getProcessorList());
        return context;
    }

}
