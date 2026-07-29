package cn.caijiajia.loancore.component.processor.adapter.lend;

import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermRechargeBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.mapper.DueDateMapper;
import cn.caijiajia.loancore.component.processor.lend.context.LendContext;
import cn.caijiajia.loancore.function.bo.TermDueDate;
import cn.caijiajia.loancore.function.bo.input.*;
import cn.caijiajia.loancore.function.fee.lend.DueDateFunction;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * <pre>
 * 分期还款日计算适配器
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/11
 */
@Component
public class TermDueDateAdapter {

    /**
     * 计算首期还款日
     *
     * @param lendContext
     * @return
     */
    public List<TermDueDate> calculateTermDueDate(LendContext lendContext) {
        // 1. 计算还款日期数列表
        final LoanBO loan = ObjectUtil.getWithoutNull(lendContext.getLoan());
        List<TermDueDate> termDueDateList = this.calcTermDueDate(loan, lendContext.getLendConfig());
        // 2. 处理回灌场景
        if (Indicator.isTrue(lendContext.getLendConfig().getPrincipalAndInterestRecharge())
                || Indicator.isTrue(lendContext.getLendConfig().getGuaranteeRecharge())) {
            final List<TermRechargeBO> termRechargeList = ObjectUtil.getWithoutNull(loan.getTermRechargeList());
            return this.rechargeTermDueDate(termRechargeList, termDueDateList);
        }
        return termDueDateList;
    }

    /**
     * 首期是否按日计息
     *
     * @param lendContext
     * @param termDueDates
     * @return
     */
    public boolean calculateFirstTermInterestType(LendContext lendContext, List<TermDueDate> termDueDates) {
        // 计算计息方式
        final LendConfig lendConfig = lendContext.getLendConfig();
        // 账单制或首期还款日发生调整了首期需要按日计息
        return isSpecifyFirstDueDate(lendContext.getLoan(), lendConfig);
    }

    /**
     * 指定首期还款日
     *
     * @param loan
     * @param lendConfig
     * @return
     */
    private static boolean isSpecifyFirstDueDate(LoanBO loan, LendConfig lendConfig) {
        return Indicator.isTrue(lendConfig.getSupportStmtRepayDate())// 账期制
                || (
                Indicator.isTrue(lendConfig.getSupportMappingRepayDay())
                        && lendConfig.getLoanDays().contains(loan.getWithdrawDate().getDayOfMonth())
        );// 月末
        // TODO 减一日息
    }

    /**
     * 处理还款日回灌的场景
     *
     * @param termRechargeList 回灌还款计划
     * @param termDueDateList 应回灌还款日
     * @return 处理后的还款计划
     */
    private List<TermDueDate> rechargeTermDueDate(List<TermRechargeBO> termRechargeList, List<TermDueDate> termDueDateList) {
        final Map<Integer, TermRechargeBO> termRechargeMap = ClsCollectionUtil.toMap(
                termRechargeList,
                TermRechargeBO::getTermNo,
                Function.identity()
        );
        termDueDateList.forEach(
                termDueDate ->
                        DueDateMapper.INSTANCE.rechargeTermDueDate(
                                ObjectUtil.getWithoutNull(termRechargeMap.get(termDueDate.getTermNo()), "回灌还款计划缺失"),
                                termDueDate
                        )
        );
        return termDueDateList;
        // TODO: 2024/8/11 校验回灌的还款日和计算的还款日是否一致
    }

    /**
     * 计算还款日期数列表
     *
     * @param loan
     * @param lendConfig
     * @return
     */
    private List<TermDueDate> calcTermDueDate(LoanBO loan, LendConfig lendConfig) {
        // 指定首期还款日
        if (isSpecifyFirstDueDate(loan, lendConfig)) {
            // 1. 计算首期还款日
            final LocalDate firstTermDueDate = this.calcTermFirstRepayDay(loan, lendConfig);
            // 2. 计算还款日期数列表
            final CalcTermDueDate calcTermDueDate = DueDateMapper.INSTANCE.buildCalcTermDueDate(loan, lendConfig, firstTermDueDate);
            return DueDateFunction.calcTermDueDateByFirstDueDate(calcTermDueDate);
        }
        // 计算还款日期数列表
        final CalcTermDueDate calcTermDueDate = DueDateMapper.INSTANCE.buildCalcTermDueDate(loan, lendConfig);
        return DueDateFunction.calcTermDueDate(calcTermDueDate);
    }

    /**
     * 计算首期还款日
     * 1.首期还款日回灌
     * 2 首期还款日账单日
     * 3.计算首期还款日
     * 4.首期还款日月末调整
     *
     * @param loan
     * @param lendConfig
     * @return
     */
    private LocalDate calcTermFirstRepayDay(LoanBO loan, LendConfig lendConfig) {
        // 账单制
        if (Indicator.isTrue(lendConfig.getSupportStmtRepayDate())) {
            // 首期还款日回灌
            if (loan.getRechargeFirstTermDueDate() != null) {
                return loan.getRechargeFirstTermDueDate();
            }
            return this.stmtRepayDate(loan, lendConfig);
        }

        // 默认首期还款日计算
        CalcFirstTermDueDate calcFirstTermDueDate = DueDateMapper.INSTANCE.buildCalcFirstTermDueDate(loan, lendConfig);
        LocalDate firstTermDueDate = DueDateFunction.calcDefaultFirstTermDueDate(calcFirstTermDueDate);
        // 月末调整
        firstTermDueDate = this.mappingRepayDate(loan, lendConfig, firstTermDueDate);
        return this.adjustRepayDate(loan, lendConfig, firstTermDueDate);
    }

    /**
     * 账单日月末调整
     *
     * @param loan
     * @param lendConfig
     * @param localDate
     * @return
     */
    private LocalDate mappingRepayDate(LoanBO loan, LendConfig lendConfig, LocalDate localDate) {
        // 月末调整
        if (Indicator.isTrue(lendConfig.getSupportMappingRepayDay())) {
            final CalcDueDateSetOfMonthEndRule calcDueDateSetOfMonthEndRule = DueDateMapper.INSTANCE.buildCalcRepayDaySetOfMonthEndRule(loan, lendConfig, localDate);
            return DueDateFunction.calcRepayDaySetOfMonthEndRule(calcDueDateSetOfMonthEndRule);
        }
        return localDate;
    }

    /**
     * 账单制首期还款日计算
     *
     * @param loan
     * @param lendConfig
     * @return
     */
    private LocalDate stmtRepayDate(LoanBO loan, LendConfig lendConfig) {
        // 账单制首期还款日
        final CalcStmtRepayDayRule calcStmtRepayDayRule = DueDateMapper.INSTANCE.buildCalcStmtRepayDayRule(loan);
        LocalDate firstTermDueDate = DueDateFunction.calcStmtRepayDayRule(calcStmtRepayDayRule);
        return adjustRepayDate(loan, lendConfig, firstTermDueDate);
    }

    // TODO: 2024/9/1 减一日息待实现
    private LocalDate adjustRepayDate(LoanBO loan, LendConfig lendConfig, LocalDate repayDate) {
        return repayDate;
    }
}
