package cn.caijiajia.loancore.component.service.repay.income.impl;

import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.PackageRepayIncomeBO;
import cn.caijiajia.loancore.component.bo.repay.RepayIncomeBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.service.repay.income.IPackageRepayIncomeService;
import cn.caijiajia.loancore.component.service.repay.income.IncomeService;
import cn.caijiajia.loancore.component.service.repay.trial.RepayIncomeImplType;
import cn.caijiajia.loancore.config.parameter.bean.RepayOrderParameter;
import cn.caijiajia.loancore.function.bo.rule.RepayIncomeRule;
import com.google.common.collect.Lists;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/25 3:28 PM
 */
@Service
@Setter
public class NormalIncomeServiceImpl implements IPackageRepayIncomeService {
    @Autowired
    private IncomeService incomeService;
    @Override
    public int repayIncome(PackageRepayIncomeBO incomeBO) {
        // 获取所有分期，按分期号分组
        Map<String, TermBO> allTermMap = incomeBO.getTermMap().values().stream().flatMap(List::stream).collect(Collectors.toMap(TermBO::getTermId, t -> t));
        // 本次还款全部分期，按到期日排序
        List<TermBO> repayTermBOList = incomeBO.getRepayLoanBOList().stream().map(RepayLoanBO::getRepayTermList).flatMap(List::stream).map(t -> allTermMap.get(t.getTermId()))
                .sorted(Comparator.comparing(TermBO::getPmtDueDate))
                .collect(Collectors.toList());
        int leftRepayAmt = incomeBO.getLeftRepayAmt();
        Map<String, RepayOrderParameter> repayOrderParameterMap = getRepayOrderParameterConfig(incomeBO, false);

        for (TermBO termBO : repayTermBOList) {
            RepayIncomeRule repayIncomeRule = getRepayIncomeRule(termBO.getOverdueStage().name(), repayOrderParameterMap.get(termBO.getBillNo()));
            RepayIncomeBO repayIncome = RepayIncomeBO.builder()
                    .billNo(termBO.getBillNo())
                    .repayIncomeRule(repayIncomeRule)
                    .termBOS(Lists.newArrayList(termBO))
                    .leftRepayAmount(leftRepayAmt)
                    .build();
            leftRepayAmt = incomeService.repayIncome(repayIncome);
            if (leftRepayAmt <= 0) {
                break;
            }
        }
        return leftRepayAmt;
    }


    @Override
    public RepayIncomeImplType incomeType() {
        return RepayIncomeImplType.NORMAL;
    }
}
