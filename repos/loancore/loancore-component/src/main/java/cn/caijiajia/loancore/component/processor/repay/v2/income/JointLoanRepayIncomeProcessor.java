package cn.caijiajia.loancore.component.processor.repay.v2.income;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.JointRepayIncomeContext;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContextV2;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqDO;
import cn.caijiajia.loancore.function.enums.processor.repay.income.JointRepayIncomeProcessorType;
import cn.caijiajia.loancore.repository.dto.RepayDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc: 联合贷借据还款入账
 *
 * @author 1+7
 * @date 2025/5/20 3:37 PM
 */
@Component
public class JointLoanRepayIncomeProcessor extends BaseRepayProcessor<RepayIncomeContextV2> {
    @Autowired
    private ProcessorChain processorChain;

    @Override
    protected ExecuteStatus doProcess(RepayIncomeContextV2 contextV2) {
        if (!contextV2.getBillMapByLoanType().containsKey(LoanTypeEnum.JOINT_LOAN_MAIN)) {
            return ExecuteStatus.CONTINUE;
        }
        List<String> jointBillNos = contextV2.getBillMapByLoanType().get(LoanTypeEnum.JOINT_LOAN_MAIN);

        // 执行联合贷借据还款流程
        JointRepayIncomeContext jointContext = jointRepayIncomeProcess(contextV2, jointBillNos);

        contextV2.setBillNoGroupBySub(jointContext.getBillNoGroupBySub());
        contextV2.setSubRepayDTO(jointContext.getSubRepayDTO());
        RepayDTO repayResult = RepayUtilService.mergeRepayDTO(contextV2.getRepayDTO(), jointContext.getRepayDTO());
        contextV2.setRepayDTO(repayResult);
        return ExecuteStatus.CONTINUE;
    }

    private static void mergeMainLedgerSeq(Map<String, LedgerSeqDO> origLedgerSeqDOMap,Map<String, LedgerSeqDO> ledgerSeqDOMap) {
        origLedgerSeqDOMap.putAll(ledgerSeqDOMap);
    }

    private JointRepayIncomeContext jointRepayIncomeProcess(RepayIncomeContextV2 contextV2, List<String> jointBillNos) {
        RepayBO jointRepayBO = RepayMapper.INSTANCE.copy(contextV2.getRepayBO());
        List<RepayLoanBO> jointRepayLoanList = jointRepayBO.getRepayLoanList().stream()
                .filter(repayLoanBO -> jointBillNos.contains(repayLoanBO.getBillNo())).collect(Collectors.toList());
        jointRepayBO.setRepayLoanList(jointRepayLoanList);
        // 扣款单信息共用一个
        jointRepayBO.setRepayDeductList(contextV2.getRepayBO().getRepayDeductList());

        JointRepayIncomeContext jointContext = new JointRepayIncomeContext();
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
        jointContext.setLoanEventMappingConfigMap(contextV2.getLoanEventMappingConfigMap());

        // 执行调用处理器链
        processorChain.doProcess(jointContext, JointRepayIncomeProcessorType.getProcessorList());
        return jointContext;
    }
}
