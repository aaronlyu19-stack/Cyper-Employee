package cn.caijiajia.loancore.component.service.repay.income;

import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.RepayIncomeType;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayIncomeBO;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.function.bo.rule.RepayIncomeComponentOrder;
import cn.caijiajia.loancore.function.bo.rule.RepayIncomeRule;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * desc: 还款入账处理，单场景，单扣款单，单订单
 *
 * @author 1+7
 * @date 2024/9/24 11:15 AM
 */
@Component
public class IncomeService {

    /**
     * 还款入账处理
     * @param repayIncome   还款入账
     * @return  本次入账后剩余金额
     */
    public int repayIncome(RepayIncomeBO repayIncome) {
        // 单场景，单扣款单，单订单
        List<TermBO> termBOS = repayIncome.getTermBOS();
        termBOS.sort(Comparator.comparing(TermBO::getTermNo));
        RepayIncomeRule incomeRule = repayIncome.getRepayIncomeRule();
        RepayIncomeType repayIncomeType = incomeRule.getRepayIncomeType();

        List<RepayIncomeComponentOrder> incomeComponentOrders = incomeRule.getIncomeComponentOrders();
        incomeComponentOrders.sort(Comparator.comparing(RepayIncomeComponentOrder::getPriority));
        if (repayIncomeType == RepayIncomeType.TERM) {
            return incomeTermPriority(repayIncome.getLeftRepayAmount(), termBOS, incomeComponentOrders);
        }
        if (repayIncomeType == RepayIncomeType.COMPONENT) {
            return incomeComponentPriority(repayIncome.getLeftRepayAmount(), termBOS, incomeComponentOrders);
        }
        throw new LoanBizException(ErrorResponseEnum.SYS_ERR, "repayIncomeType unexpected");
    }

    private static int incomeTermPriority(int repayAmount, List<TermBO> termBOS, List<RepayIncomeComponentOrder> incomeComponentOrders) {
        int leftRepayAmt = repayAmount;
        for (TermBO termBO : termBOS) {
            for (RepayIncomeComponentOrder incomeComponentOrder : incomeComponentOrders) {
                leftRepayAmt = repayIncome(termBO, incomeComponentOrder,leftRepayAmt);
                ExceptionUtils.checkArgument(leftRepayAmt >= 0, String.format("还款金额错误，%s，还款后剩余金额：%s", termBO.getTermId(), leftRepayAmt));
                if (leftRepayAmt == 0) {
                    break;
                }
            }
        }
        return leftRepayAmt;
    }



    private static int incomeComponentPriority(int repayAmount, List<TermBO> termBOS, List<RepayIncomeComponentOrder> incomeComponentOrders) {
        int leftRepayAmt = repayAmount;
        for (RepayIncomeComponentOrder incomeComponentOrder : incomeComponentOrders) {
            for (TermBO termBO : termBOS) {
                leftRepayAmt = repayIncome(termBO, incomeComponentOrder,leftRepayAmt);
                ExceptionUtils.checkArgument(repayAmount >= 0, String.format("还款金额错误，%s，还款后剩余金额：%s", termBO.getTermId(), repayAmount));
                if (leftRepayAmt == 0) {
                    break;
                }
            }
        }
        return leftRepayAmt;
    }

    /**
     * 还款入账
     * @param termBO                入账分期
     * @param incomeComponentOrder  入账成分
     * @param repayAmount           还款金额
     * @return                      本次还款后剩余金额
     */
    private static int repayIncome(TermBO termBO, RepayIncomeComponentOrder incomeComponentOrder, int repayAmount) {
        int unpaidAmt = LoanAmtReflectionUtil.getTermIntAmt(termBO, incomeComponentOrder.getComponentType(), ComponentAmountType.UNPAID);
        int paidAmt = LoanAmtReflectionUtil.getTermIntAmt(termBO, incomeComponentOrder.getComponentType(), ComponentAmountType.PAID);
        int realRepayAmt = Math.min(unpaidAmt, repayAmount);
        LoanAmtReflectionUtil.updateTerm(termBO, incomeComponentOrder.getComponentType(), ComponentAmountType.PAID, paidAmt + realRepayAmt);
        LoanAmtReflectionUtil.updateTerm(termBO, incomeComponentOrder.getComponentType(), ComponentAmountType.UNPAID, unpaidAmt - realRepayAmt);
        repayAmount -= realRepayAmt;
        return repayAmount;
    }

    /**
     * 还款入账
     *
     * @param termBO               入账分期
     * @param componentType        分期成分
     * @param leftAmount           剩余待入账金额
     * @param componentRepayAmount 成分入账金额
     * @return 剩余待入账金额
     */
    public int repayIncome(TermBO termBO, TermComponentType componentType, int leftAmount, int componentRepayAmount) {
        ExceptionUtils.checkArgument(leftAmount >= componentRepayAmount, "扣款金额小于回灌金额");
        int unpaidAmt = LoanAmtReflectionUtil.getTermIntAmt(termBO, componentType, ComponentAmountType.UNPAID);
        ExceptionUtils.checkArgument(unpaidAmt >= componentRepayAmount, "回灌还款金额大于剩余应还");
        int paidAmt = LoanAmtReflectionUtil.getTermIntAmt(termBO, componentType, ComponentAmountType.PAID);
        LoanAmtReflectionUtil.updateTerm(termBO, componentType, ComponentAmountType.PAID, paidAmt + componentRepayAmount);
        LoanAmtReflectionUtil.updateTerm(termBO, componentType, ComponentAmountType.UNPAID, unpaidAmt - componentRepayAmount);
        return leftAmount - componentRepayAmount;
    }

    /**
     * 还款入账-应结
     *
     * @param termBO               入账分期
     * @param componentType        分期成分
     * @param leftAmount           剩余待入账金额
     * @param componentRepayAmount 成分入账金额
     * @return 剩余待入账金额
     */
    public int repaySchdActualIncome(TermBO termBO, TermComponentType componentType, int leftAmount, int componentRepayAmount) {
        ExceptionUtils.checkArgument(leftAmount >= componentRepayAmount, "扣款金额小于回灌金额");
        int schdActualAmt = LoanAmtReflectionUtil.getTermIntAmt(termBO, componentType, ComponentAmountType.SCHD_ACL);
        LoanAmtReflectionUtil.updateTerm(termBO, componentType, ComponentAmountType.SCHD_ACL, schdActualAmt + componentRepayAmount);
        return leftAmount - componentRepayAmount;
    }
}
