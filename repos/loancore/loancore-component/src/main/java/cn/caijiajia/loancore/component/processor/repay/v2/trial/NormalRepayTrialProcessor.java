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
import cn.caijiajia.loancore.component.processor.repay.context.RepayTrialContext;
import cn.caijiajia.loancore.component.processor.repay.context.RepayTrialContextV2;
import cn.caijiajia.loancore.function.enums.processor.repay.trial.NormalRepayTrialProcessorType;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.ObjectUtils;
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
public class NormalRepayTrialProcessor extends BaseRepayProcessor<RepayTrialContextV2> {
    @Autowired
    private ProcessorChain processorChain;

    @Override
    protected ExecuteStatus doProcess(RepayTrialContextV2 contextV2) {
        if (!contextV2.getBillMapByLoanType().containsKey(LoanTypeEnum.NORMAL)) {
            return ExecuteStatus.CONTINUE;
        }
        RepayTrialContext normalContext = normalRepayTrialProcess(contextV2);

        Map<String, List<LoanChangeBO>> repayIncomeResult = ObjectUtils.defaultIfNull(contextV2.getRepayIncomeResult(), Maps.newHashMap());
        normalContext.getRepayIncomeResult().forEach((key, value) -> {
            if (repayIncomeResult.containsKey(key)) {
                repayIncomeResult.get(key).addAll(value);
            } else {
                repayIncomeResult.put(key, value);
            }
        });
        contextV2.setRepayIncomeResult(repayIncomeResult);
        return ExecuteStatus.CONTINUE;
    }

    private RepayTrialContext normalRepayTrialProcess(RepayTrialContextV2 contextV2) {
        List<String> normalBillNos = contextV2.getBillMapByLoanType().get(LoanTypeEnum.NORMAL);

        RepayBO repayBO = contextV2.getRepayBO();
        RepayBO normalRepayBO = RepayMapper.INSTANCE.copy(repayBO);
        // 扣款单信息共用一个
        normalRepayBO.setRepayDeductList(repayBO.getRepayDeductList());
        List<RepayLoanBO> normalRepayLoanList = normalRepayBO.getRepayLoanList().stream()
                .filter(repayLoanBO -> normalBillNos.contains(repayLoanBO.getBillNo())).collect(Collectors.toList());
        normalRepayBO.setRepayLoanList(normalRepayLoanList);
        RepayTrialContext normalContext = new RepayTrialContext();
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
        // 执行调用处理器链
        processorChain.doProcess(normalContext, NormalRepayTrialProcessorType.getProcessorList());
        return normalContext;
    }
}
