package cn.caijiajia.loancore.component.service.repay.income.impl;

import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.*;
import cn.caijiajia.loancore.component.service.repay.income.IPackageRepayIncomeService;
import cn.caijiajia.loancore.component.service.repay.income.IncomeService;
import cn.caijiajia.loancore.component.service.repay.trial.RepayIncomeImplType;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.config.parameter.bean.RepayOrderParameter;
import cn.caijiajia.loancore.function.bo.rule.RepayIncomeRule;
import com.google.common.collect.Lists;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 还款回灌入账
 */
@Service
@Setter
public class RechargeIncomeServiceImpl implements IPackageRepayIncomeService {
    @Autowired
    private IncomeService incomeService;

    @Override
    public int repayIncome(PackageRepayIncomeBO incomeBO) {
        int leftRepayAmt = incomeBO.getLeftRepayAmt();
        // 获取所有分期，按分期号分组
        Map<String, TermBO> allTermMap = incomeBO.getTermMap().values().stream().flatMap(List::stream).collect(Collectors.toMap(TermBO::getTermId, t -> t));
        for (RepayLoanBO loanBO : incomeBO.getRepayLoanBOList()) {
            Map<Integer, RepayTermRechargeBO> rechargeMap = loanBO.getRepayTermRechargeList().stream()
                    .collect(Collectors.toMap(RepayTermRechargeBO::getTermNo, Function.identity()));
            for (RepayTermBO repayTermBO : loanBO.getRepayTermList()) {
                if (leftRepayAmt <= 0) {
                    break;
                }
                RepayTermRechargeBO repayTermRechargeBO = rechargeMap.get(repayTermBO.getTermNo());
                TermBO termBO = allTermMap.get(repayTermBO.getTermId());
                for (TermComponentType amountType : TermComponentType.getTermSumComponent()) {
                    int componentRepayAmount = LoanAmtReflectionUtil.getTermIntAmt(repayTermRechargeBO, amountType, ComponentAmountType.PAID);
                    if(componentRepayAmount > 0) {
                        leftRepayAmt = incomeService.repayIncome(termBO, amountType, leftRepayAmt, componentRepayAmount);
                    }
                }
            }
        }
        return leftRepayAmt;
    }


    @Override
    public RepayIncomeImplType incomeType() {
        return RepayIncomeImplType.RECHARGE;
    }
}
