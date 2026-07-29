package cn.caijiajia.loancore.component.service.repay.income.impl;

import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.PackageRepayIncomeBO;
import cn.caijiajia.loancore.component.bo.repay.RepayIncomeBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.service.repay.income.IPackageRepayIncomeService;
import cn.caijiajia.loancore.component.service.repay.income.IncomeService;
import cn.caijiajia.loancore.component.service.repay.trial.RepayIncomeImplType;
import cn.caijiajia.loancore.config.parameter.bean.RepayOrderParameter;
import cn.caijiajia.loancore.function.bo.rule.RepayIncomeRule;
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
 * @date 2024/9/24 6:19 PM
 */
@Service
public class EarlySettleIncomeServiceImpl implements IPackageRepayIncomeService {
    @Autowired
    private IncomeService incomeService;
    @Override
    public int repayIncome(PackageRepayIncomeBO incomeBO) {
        Map<String, LoanBO> loanMap = incomeBO.getLoanMap();
        Map<String, List<TermBO>> termMap = incomeBO.getTermMap();
        List<String> repayBillNos = incomeBO.getRepayLoanBOList().stream().map(RepayLoanBO::getBillNo).collect(Collectors.toList());
        List<LoanBO> repayLoanBOS = repayBillNos.stream().map(loanMap::get).sorted(Comparator.comparing(LoanBO::getWithdrawDate)).collect(Collectors.toList());
        int leftRepayAmt = incomeBO.getLeftRepayAmt();

        Map<String, RepayOrderParameter> repayOrderParameterMap = getRepayOrderParameterConfig(incomeBO, true);
        for (LoanBO repayLoan : repayLoanBOS) {
            RepayIncomeRule repayIncomeRule = getRepayIncomeRule(OverDueStage.M0.name(), repayOrderParameterMap.get(repayLoan.getBillNo()));
            RepayIncomeBO repayIncome = RepayIncomeBO.builder()
                    .billNo(repayLoan.getBillNo())
                    .repayIncomeRule(repayIncomeRule)
                    .termBOS(termMap.get(repayLoan.getBillNo()))
                    .leftRepayAmount(leftRepayAmt)
                    .build();
            leftRepayAmt = incomeService.repayIncome(repayIncome);
        }
        return leftRepayAmt;
    }

    @Override
    public RepayIncomeImplType incomeType() {
        return RepayIncomeImplType.EARLY_SETTLE;
    }
}
