package cn.caijiajia.fundcore.bo.repay;

import java.util.concurrent.atomic.AtomicInteger;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : majunchi 
 * create at:  2022/11/15  14:33
 * @description: 核心还款计划BO
 * */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoanRepayPlanInfoBo {

    /** 期次 */
    private String orderNo;
    /** 期次 */
    private String term;
    /** 应还日*/
    private String dueRpyDate;
    /** 结清日期 */
    private String settleDate;
    /** 应还总额 */
    private String dueTotalAmt;
    /**
     * 应还本金
     */
    private String duePrincipal;

    /**
     * 应还利息
     */
    private String dueInterest;

    /**
     * 应还保费
     */
    private String dueCharge;

    /**
     * 应还罚息
     */
    private String duePenalty;

    /**
     * 应还违约金（逾期）
     */
    private String dueBreachOverdue;

    /**
     * 应还违约金（提前结清）
     */
    private String dueBreachEarlySettle;

    /** 实还总额*/
    private String actualTotalAmt;
    /**
     * 实还本金
     */
    private String actualPrincipal;

    /**
     * 实还利息
     */
    private String actualInterest;

    /**
     * 实还保费
     */
    private String actualCharge;

    /**
     * 实还罚息
     */
    private String actualPenalty;

    /**
     * 实还违约金（逾期）
     */
    private String actualBreachOverdue;

    /**
     * 实还违约金（提前结清）
     */
    private String actualBreachEarlySettle;
    /** 未还总额 */
    private String unpaidTotalAmt;
    /**
     * 未还本金
     */
    private String unpaidPrincipal;

    /**
     * 未还利息
     */
    private String unpaidInterest;

    /**
     * 未还保费
     */
    private String unpaidCharge;

    /**
     * 未还罚息
     */
    private String unpaidPenalty;

    /**
     * 未还违约金（逾期）
     */
    private String unpaidBreachOverdue;

    /**
     * 未还违约金（提前结清）
     */
    private String unpaidBreachEarlySettle;

    /** 减免金额*/
    private String reduAmount;

    /** 期次状态 00  正常 01 逾期 02 结清 **/
    private String termStatus;

    /**
     * 1.订单号
     * 2.期数
     * 3.应还日
     * 4.实还日
     * 5.应还总金额
     * 6.当前应还总本金
     * 7.当前应还总利息
     * 8.当前应还总担保费
     * 9.当前应还罚息
     * 10.当前应还总滞纳金
     * 11.当前应还提前结清手续费
     * 12.实还总金额
     * 13.当前实还总本金
     * 14.当前实还总利息
     * 15.当前实还总担保费
     * 16.当前实还罚息
     * 17.当前实还滞纳金
     * 18.当前实还提前结清手续费
     * 19.未还总金额
     * 20.当前未还总本金
     * 21.当前未还总利息
     * 22.当前未还总担保费
     * 23.当前未还罚息
     * 24.当前未还滞纳金
     * 25.当前未还提前结清手续费
     * 26.应还减免总额
     * 27.期次状态( ('U'未到期'O'逾期'S'结清''T''逾期'))
     * @param line
     * @return
     */
    public static LoanRepayPlanInfoBo convertRepayPlan(String[] line) {

        LoanRepayPlanInfoBo loanRepayPlanInfoBo = LoanRepayPlanInfoBo.builder().build();
        if (line.length < 27) {
            return null;
        }
        AtomicInteger atomicString = new AtomicInteger();
        loanRepayPlanInfoBo.setOrderNo(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setTerm(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setDueRpyDate(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setSettleDate(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setDueTotalAmt(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setDuePrincipal(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setDueInterest(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setDueCharge(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setDuePenalty(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setDueBreachOverdue(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setDueBreachEarlySettle(line[atomicString.getAndIncrement()]);

        loanRepayPlanInfoBo.setActualTotalAmt(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setActualPrincipal(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setActualInterest(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setActualCharge(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setActualPenalty(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setActualBreachOverdue(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setActualBreachEarlySettle(line[atomicString.getAndIncrement()]);

        loanRepayPlanInfoBo.setUnpaidTotalAmt(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setUnpaidPrincipal(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setUnpaidInterest(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setUnpaidCharge(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setUnpaidPenalty(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setUnpaidBreachOverdue(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setUnpaidBreachEarlySettle(line[atomicString.getAndIncrement()]);

        loanRepayPlanInfoBo.setReduAmount(line[atomicString.getAndIncrement()]);
        loanRepayPlanInfoBo.setTermStatus(line[atomicString.getAndIncrement()]);
        return loanRepayPlanInfoBo;
    }
}
