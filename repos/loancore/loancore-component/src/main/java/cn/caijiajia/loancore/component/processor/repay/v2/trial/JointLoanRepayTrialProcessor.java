package cn.caijiajia.loancore.component.processor.repay.v2.trial;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.JointRepayTrialContext;
import cn.caijiajia.loancore.component.processor.repay.context.RepayTrialContextV2;
import cn.caijiajia.loancore.function.enums.processor.repay.trial.JointRepayTrialProcessorType;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc: 联合贷借据试算
 *
 * @author 1+7
 * @date 2025/5/20 3:37 PM
 */
@Component
public class JointLoanRepayTrialProcessor extends BaseRepayProcessor<RepayTrialContextV2> {
    @Autowired
    private ProcessorChain processorChain;
    @Override
    protected ExecuteStatus doProcess(RepayTrialContextV2 contextV2) {
        if (!contextV2.getBillMapByLoanType().containsKey(LoanTypeEnum.JOINT_LOAN_MAIN)) {
            return ExecuteStatus.CONTINUE;
        }

        // 执行联合贷借据还款试算
        JointRepayTrialContext jointContext = jointRepayTrialProcess(contextV2);

        // 主、子入账明细
        Map<String, List<LoanChangeBO>> mainRepayIncomeResult = jointContext.getRepayIncomeResult();;
        Map<String, List<LoanChangeBO>> repayIncomeResult = ObjectUtils.defaultIfNull(contextV2.getRepayIncomeResult(), Maps.newHashMap());
        repayIncomeResult.putAll(mainRepayIncomeResult);
        contextV2.setRepayIncomeResult(repayIncomeResult);
        contextV2.setSubRepayBO(jointContext.getSubRepayBO());
        return ExecuteStatus.CONTINUE;
    }

    private JointRepayTrialContext jointRepayTrialProcess(RepayTrialContextV2 contextV2) {
        List<String> jointBillNos = contextV2.getBillMapByLoanType().get(LoanTypeEnum.JOINT_LOAN_MAIN);

        RepayBO repayBO = contextV2.getRepayBO();
        RepayBO jointRepayBO = RepayMapper.INSTANCE.copy(repayBO);
        // 扣款单信息共用一个
        jointRepayBO.setRepayDeductList(repayBO.getRepayDeductList());
        List<RepayLoanBO> jointRepayLoanList = jointRepayBO.getRepayLoanList().stream()
                .filter(repayLoanBO -> jointBillNos.contains(repayLoanBO.getBillNo())).collect(Collectors.toList());
        jointRepayBO.setRepayLoanList(jointRepayLoanList);
        JointRepayTrialContext jointContext = new JointRepayTrialContext();
        jointContext.setOrg(contextV2.getOrg());
        jointContext.setBusinessDate(contextV2.getBusinessDate());
        jointContext.setRepayBO(jointRepayBO);
        Map<String, LoanBO> jointLoanMap = contextV2.getLoanMap().entrySet().stream()
                        .filter(entry -> jointBillNos.contains(entry.getKey()))
                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        Map<String, List<TermBO>> jointTermMap = contextV2.getTermMap().entrySet().stream()
                        .filter(entry -> jointBillNos.contains(entry.getKey()))
                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        Map<String, List<TermBO>> jointCurrentTermMap = contextV2.getCurrentTermMap().entrySet().stream()
                        .filter(entry -> jointBillNos.contains(entry.getKey()))
                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        jointContext.setLoanMap(jointLoanMap);
        jointContext.setTermMap(jointTermMap);
        jointContext.setCurrentTermMap(jointCurrentTermMap);
        jointContext.setLendConfigMap(contextV2.getLendConfigMap());
        jointContext.setRepayConfigMap(contextV2.getRepayConfigMap());
        // 执行调用处理器链
        processorChain.doProcess(jointContext, JointRepayTrialProcessorType.getProcessorList());
        return jointContext;
    }
}
