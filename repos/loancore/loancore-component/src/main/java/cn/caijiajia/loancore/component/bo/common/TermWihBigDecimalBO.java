package cn.caijiajia.loancore.component.bo.common;

import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.TermAmountDefinition;
import cn.caijiajia.loancore.common.type.TermComponentType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * <pre>
 * 分期计划业务对象
 * 金额类型: BigDecimal
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/30
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class TermWihBigDecimalBO {

    /**
     * 借据号
     */
    private String billNo;
    /**
     * 期数
     */
    private Integer termNo;
    /**
     * 分期号
     */
    private String termId;
    /**
     * 每期应还款日
     */
    private LocalDate pmtDueDate;
    /**
     * 周期天数(本期还款实际占用天数)
     */
    private Integer cycleDays;
    /**
     * 原始应还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.ORIG)
    private BigDecimal originPrincipal;
    /**
     * 原始应还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.ORIG)
    private BigDecimal originInterest;
    /**
     * 原始应还担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.ORIG)
    private BigDecimal originGuaranteeFee;
    /**
     * 原始应还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.ORIG)
    private BigDecimal originPenalty;
    /**
     * 原始应还款提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.ORIG)
    private BigDecimal origSchdPreFee;
    /**
     * 原始应还复利
     */
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.ORIG)
    private BigDecimal origSchdComp;
    /**
     * 原始应还滞纳金
     */
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.ORIG)
    private BigDecimal origSchdLateFee;
    /**
     * 应还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.SCHD)
    private BigDecimal principal;
    /**
     * 应还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.SCHD)
    private BigDecimal interest;
    /**
     * 应还担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.SCHD)
    private BigDecimal guaranteeFee;

    /**
     * 应还提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.SCHD)
    private BigDecimal preFee;
    /**
     * 应还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.SCHD)
    private BigDecimal penalty;
    /**
     * 滞纳金
     */
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.SCHD)
    private BigDecimal lateFee;
    /**
     * 复利
     */
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.SCHD)
    private BigDecimal compound;

    /**
     * 已还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.PAID)
    private BigDecimal paidPrincipal;
    /**
     * 已还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.PAID)
    private BigDecimal paidInterest;
    /**
     * 已还担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.PAID)
    private BigDecimal paidGuaranteeFee;
    /**
     * 已还提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.PAID)
    private Integer paidPreFee;
    /**
     * 已还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.PAID)
    private BigDecimal paidPenalty;
    /**
     * 已还复利
     */
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.PAID)
    private BigDecimal paidCompound;
    /**
     * 已还滞纳金
     */
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.PAID)
    private BigDecimal paidLateFee;
    /**
     * 未还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.UNPAID)
    private BigDecimal unpaidPrincipal;
    /**
     * 未还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.UNPAID)
    private BigDecimal unpaidInterest;
    /**
     * 未还担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.UNPAID)
    private BigDecimal unpaidGuaranteeFee;
    /**
     * 未还提前结清手续
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.UNPAID)
    private BigDecimal unpaidPreFee;
    /**
     * 未还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.UNPAID)
    private BigDecimal unpaidPenalty;
    /**
     * 未还还滞纳金
     */
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.UNPAID)
    private BigDecimal unpaidLateFee;
    /**
     * 未还复利
     */
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.UNPAID)
    private BigDecimal unpaidCompound;

    /**
     * 优惠利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.COUPON)
    private BigDecimal couponInterest;
    /**
     * 优惠担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.COUPON)
    private BigDecimal couponGuaranteeFee;
    /**
     * 调整本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.ADJUST)
    private BigDecimal adjustPrincipal;
    /**
     * 调整利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.ADJUST)
    private BigDecimal adjustInterest;
    /**
     * 调整担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.ADJUST)
    private BigDecimal adjustGuaranteeFee;
    /**
     * 调整提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.ADJUST)
    private BigDecimal adjustPreFee;
    /**
     * 调整罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.ADJUST)
    private BigDecimal adjustPenalty;
    /**
     * 调整还滞纳金
     */
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.ADJUST)
    private BigDecimal adjustLateFee;
    /**
     * 调整复利
     */
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.ADJUST)
    private BigDecimal adjustCompound;

    /**
     * 原始计提利息
     */
    @TermAmountDefinition(componentType = TermComponentType.ACCTING, amountType = ComponentAmountType.ORIG)
    private BigDecimal originAcctingInterest;

    /**
     * 计提利息
     */
    @TermAmountDefinition(componentType = TermComponentType.ACCTING, amountType = ComponentAmountType.SCHD)
    private BigDecimal acctingInterest;

    /**
     * 原始未计提利息
     */
    @TermAmountDefinition(componentType = TermComponentType.UN_ACCTING, amountType = ComponentAmountType.ORIG)
    private BigDecimal originUnAcctingInterest;

    /**
     * 未计提利息
     */
    @TermAmountDefinition(componentType = TermComponentType.UN_ACCTING, amountType = ComponentAmountType.SCHD)
    private BigDecimal unAcctingInterest;

    /**
     * 未计提利息调整
     */
    @TermAmountDefinition(componentType = TermComponentType.UN_ACCTING, amountType = ComponentAmountType.ADJUST)
    private BigDecimal adjUnAcctingInt;

    /**
     * 应返现利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.SCHD_REBATE)
    private BigDecimal rebateInterest;

    /**
     * 应返现保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.SCHD_REBATE)
    private BigDecimal rebateGuaranteeFee;

    /**
     * 切线内子担保费
     */
    private BigDecimal subGuaranteeFeeIn;
    /**
     * 切线外子担保费
     */
    private BigDecimal subGuaranteeFeeOut;

}
