package cn.caijiajia.loancore.component.bo.common;

import cn.caijiajia.loancore.common.type.*;
import lombok.*;

import java.time.LocalDate;

/**
 * <pre>
 * 分期计划业务对象
 * 金额类型: Integer
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/30
 */
@Getter
@Setter
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TermBO {

    /**
     * 借据号
     */
    private String billNo;
    /**
     * 主借据号
     */
    private String mainBillNo;
    /**
     * 期数
     */
    private Integer termNo;
    /**
     * 分期号
     */
    private String termId;
    /**
     * 分期状态
     */
    private TermStatus termStatus;
    /**
     * 应还款日
     */
    private LocalDate pmtDueDate;
    // 出账日期
    private LocalDate outAccountAt;
    /**
     * 宽限日
     */
    private LocalDate graceDate;
    /**
     * 周期天数(本期还款实际占用天数)
     */
    private Integer cycleDays;
    /**
     * 逾期阶段
     */
    private OverDueStage overdueStage;
    /**
     * 逾期天数
     */
    private Integer overdueDays;
    /**
     * 原始总金额
     */
    private Integer originAmount;
    /**
     * 原始应还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.ORIG)
    private Integer originPrincipal;
    /**
     * 原始应还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.ORIG)
    private Integer originInterest;
    /**
     * 原始应还担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.ORIG)
    private Integer originGuaranteeFee;
    /**
     * 原始应还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.ORIG)
    private Integer originPenalty;
    /**
     * 原始应还款提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.ORIG)
    private Integer origSchdPreFee;
    /**
     * 原始应还复利
     */
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.ORIG)
    private Integer origSchdComp;
    /**
     * 原始应还滞纳金
     */
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.ORIG)
    private Integer origSchdLateFee;
    /**
     * 应还总金额
     */
    private Integer amount;
    /**
     * 应还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.SCHD)
    private Integer principal;
    /**
     * 应还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.SCHD)
    private Integer interest;
    /**
     * 应还担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.SCHD)
    private Integer guaranteeFee;
    /**
     * 应还提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.SCHD)
    private Integer preFee;
    /**
     * 应还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.SCHD)
    private Integer penalty;
    /**
     * 滞纳金
     */
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.SCHD)
    private Integer lateFee;
    /**
     * 复利
     */
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.SCHD)
    private Integer compound;
    /**
     * 已还总金额
     */
    private Integer paidAmount;
    /**
     * 已还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.PAID)
    private Integer paidPrincipal;
    /**
     * 已还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.PAID)
    private Integer paidInterest;
    /**
     * 已还担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.PAID)
    private Integer paidGuaranteeFee;
    /**
     * 已还提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.PAID)
    private Integer paidPreFee;
    /**
     * 已还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.PAID)
    private Integer paidPenalty;
    /**
     * 已还复利
     */
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.PAID)
    private Integer paidCompound;
    /**
     * 已还滞纳金
     */
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.PAID)
    private Integer paidLateFee;

    /**
     * 未还总金额
     */
    private Integer unpaidAmount;
    /**
     * 未还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidPrincipal;
    /**
     * 未还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidInterest;
    /**
     * 未还担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidGuaranteeFee;
    /**
     * 未还提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidPreFee;
    /**
     * 未还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidPenalty;
    /**
     * 未还还滞纳金
     */
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidLateFee;
    /**
     * 未还复利
     */
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidCompound;
    /**
     * 优惠利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.COUPON)
    private Integer couponInterest;
    /**
     * 优惠担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.COUPON)
    private Integer couponGuaranteeFee;
    /**
     * 调整本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.ADJUST)
    private Integer adjustPrincipal;
    /**
     * 调整利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.ADJUST)
    private Integer adjustInterest;
    /**
     * 调整担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.ADJUST)
    private Integer adjustGuaranteeFee;
    /**
     * 调整提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.ADJUST)
    private Integer adjustPreFee;
    /**
     * 调整罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.ADJUST)
    private Integer adjustPenalty;
    /**
     * 调整还滞纳金
     */
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.ADJUST)
    private Integer adjustLateFee;
    /**
     * 调整复利
     */
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.ADJUST)
    private Integer adjustCompound;

    /**
     * 原始计提利息
     */
    @TermAmountDefinition(componentType = TermComponentType.ACCTING, amountType = ComponentAmountType.ORIG)
    private Integer originAcctingInterest;

    /**
     * 计提利息
     */
    @TermAmountDefinition(componentType = TermComponentType.ACCTING, amountType = ComponentAmountType.SCHD)
    private Integer acctingInterest;

    /**
     * 原始未计提利息
     */
    @TermAmountDefinition(componentType = TermComponentType.UN_ACCTING, amountType = ComponentAmountType.ORIG)
    private Integer originUnAcctingInterest;

    /**
     * 未计提利息
     */
    @TermAmountDefinition(componentType = TermComponentType.UN_ACCTING, amountType = ComponentAmountType.SCHD)
    private Integer unAcctingInterest;

    /**
     * 计提调整值
     */
    @TermAmountDefinition(componentType = TermComponentType.ACCTING, amountType = ComponentAmountType.ADJUST)
    private Integer adjAcctingInt;
    /**
     * 未计提调整值
     */
    @TermAmountDefinition(componentType = TermComponentType.UN_ACCTING, amountType = ComponentAmountType.ADJUST)
    private Integer adjUnAcctingInt;


    /**
     * 切线内子担保费
     */
    private Integer subGuaranteeFeeIn;
    /**
     * 切线外子担保费
     */
    private Integer subGuaranteeFeeOut;
    /**
     * 期供处理类型
     */
    private TermDealType termDealType;
    /**
     * 累计罚息
     */
    private Integer acruPen;
    /**
     * 剩余未还罚息
     */
    private Integer ctdPen;
    /**
     * 代偿状态
     */
    private CompensateStatus compensated;
    /**
     * 回购状态
     */
    private BuybackStatus buyback;
    /**
     * 是否出账
     */
    private Indicator outAccount;
    /**
     * 应结本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.SCHD_ACL)
    private Integer schdActualPrin;
    /**
     * 应结利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.SCHD_ACL)
    private Integer schdActualInt;
    /**
     * 应结罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.SCHD_ACL)
    private Integer schdActualPen;

    /**
     * 应返现利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.SCHD_REBATE)
    private Integer rebateInterest;

    /**
     * 应返现保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.SCHD_REBATE)
    private Integer rebateGuaranteeFee;

    /**
     * 归属主体
     */
    private String ownedOrg;

    /**
     * 应打标，应代偿应分润
     */
    private ActualLabelEnum dueLabel;
    /**
     * 实打标，实代偿实分润
     */
    private ActualLabelEnum actualLabel;
}
