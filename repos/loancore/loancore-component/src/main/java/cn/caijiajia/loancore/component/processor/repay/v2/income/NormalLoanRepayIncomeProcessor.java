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
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContextV2;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.function.enums.processor.repay.income.NormalRepayIncomeProcessorType;
import cn.caijiajia.loancore.repository.dto.RepayDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/20 4:53 PM
 */
@Component
public class NormalLoanRepayIncomeProcessor extends BaseRepayProcessor<RepayIncomeContextV2> {
    @Autowired
    private ProcessorChain processorChain;

    @Override
    protected ExecuteStatus doProcess(RepayIncomeContextV2 contextV2) {
        if (!contextV2.getBillMapByLoanType().containsKey(LoanTypeEnum.NORMAL)) {
            return ExecuteStatus.CONTINUE;
        }
        // 执行常规订单还款入账流程
        RepayIncomeContextV2 normalContext = normalRepayIncomeProcess(contextV2);

        RepayDTO repayResult = RepayUtilService.mergeRepayDTO(contextV2.getRepayDTO(), normalContext.getRepayDTO());
        contextV2.setRepayDTO(repayResult);
        return ExecuteStatus.CONTINUE;
    }

    private RepayIncomeContextV2 normalRepayIncomeProcess(RepayIncomeContextV2 contextV2) {
        List<String> normalBillNos = contextV2.getBillMapByLoanType().get(LoanTypeEnum.NORMAL);

        RepayBO repayBO = contextV2.getRepayBO();
        RepayBO normalRepayBO = RepayMapper.INSTANCE.copy(repayBO);
        List<RepayLoanBO> normalRepayLoanList = normalRepayBO.getRepayLoanList().stream()
                .filter(repayLoanBO -> normalBillNos.contains(repayLoanBO.getBillNo())).collect(Collectors.toList());
        normalRepayBO.setRepayLoanList(normalRepayLoanList);
        // 扣款单信息共用一个
        normalRepayBO.setRepayDeductList(repayBO.getRepayDeductList());
        RepayIncomeContextV2 normalContext = new RepayIncomeContextV2();
        normalContext.setOrg(contextV2.getOrg());
        normalContext.setBusinessDate(contextV2.getBusinessDate());
        normalContext.setRepayBO(normalRepayBO);
        Map<String, LoanBO> normalLoanMap = contextV2.getLoanMap().entrySet().stream()
                .filter(entry -> normalBillNos.contains(entry.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        Map<String, List<TermBO>> normalTermMap = contextV2.getTermMap().entrySet().stream()
                .filter(entry -> normalBillNos.contains(entry.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        Map<String, List<TermBO>> normalCurrentTermMap = contextV2.getCurrentTermMap().entrySet().stream()
                .filter(entry -> normalBillNos.contains(entry.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        normalContext.setLoanMap(normalLoanMap);
        normalContext.setTermMap(normalTermMap);
        normalContext.setCurrentTermMap(normalCurrentTermMap);
        normalContext.setLendConfigMap(contextV2.getLendConfigMap());
        normalContext.setRepayConfigMap(contextV2.getRepayConfigMap());
        normalContext.setLoanEventMappingConfigMap(contextV2.getLoanEventMappingConfigMap());
        // 执行调用处理器链
        processorChain.doProcess(normalContext, NormalRepayIncomeProcessorType.getProcessorList());
        return normalContext;
    }
}
