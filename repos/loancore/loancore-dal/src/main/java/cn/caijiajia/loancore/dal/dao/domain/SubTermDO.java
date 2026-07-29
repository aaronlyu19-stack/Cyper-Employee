package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 子分期
 *
 * @author zfl
 * @date 2025/5/13 14:12
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SubTermDO extends BaseDO {
    /**
     * 借据期供编号
     */
    private String termId;
    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 借据编号
     */
    private String subBillNo;
    /**
     * 主借据编号
     */
    private String mainBillNo;
    /**
     * 期数
     */
    private Integer termNo;
    /**
     * 到期还款日
     */
    private LocalDate pmtDueDate;
    /**
     * 宽限日
     */
    private LocalDate graceDate;
    /**
     * 期供状态
     */
    private TermStatus termStatus;
    /**
     * 放款原始本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.ORIG)
    private Integer origSchdPrin;
    /**
     * 放款原始利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.ORIG)
    private Integer origSchdInt;
    /**
     * 放款原始担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.ORIG)
    private Integer origSchdGuarFee;
    /**
     * 原始罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.ORIG)
    private Integer origSchdPen;
    /**
     * 原始提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.ORIG)
    private Integer origSchdPreFee;
    /**
     * 放款原始总应收
     */
    private Integer origSchdAmt;

    /**
     * 累计罚息
     */
    private Integer acruPen;

    /**
     * 应还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.SCHD)
    private Integer schdTotalPrin;
    /**
     * 应还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.SCHD)
    private Integer schdTotalInt;
    /**
     * 应还担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.SCHD)
    private Integer schdTotalGuarFee;
    /**
     * 应还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.SCHD)
    private Integer schdTotalPen;
    /**
     * 应还提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.SCHD)
    private Integer schdTotalPreFee;
    /**
     * 应还总金额
     */
    private Integer schdTotalAmt;
    /**
     * 优惠本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.COUPON)
    private Integer coupPrin;
    /**
     * 优惠利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.COUPON)
    private Integer coupInt;
    /**
     * 优惠担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.COUPON)
    private Integer coupGuarFee;
    /**
     * 优惠金额
     */
    private Integer coupAmt;
    /**
     * 本金调整金额
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.ADJUST)
    private Integer adjPrin;
    /**
     * 利息调整金额
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.ADJUST)
    private Integer adjInt;
    /**
     * 担保费调整金额
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.ADJUST)
    private Integer adjGuarFee;
    /**
     * 罚息调整金额
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.ADJUST)
    private Integer adjPen;
    /**
     * 调整提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.ADJUST)
    private Integer adjPreFee;
    /**
     * 调整总金额
     */
    private Integer adjAmt;
    /**
     * 已还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.PAID)
    private Integer paidPrin;
    /**
     * 已还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.PAID)
    private Integer paidInt;
    /**
     * 已还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.PAID)
    private Integer paidPen;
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
     * 已还金额
     */
    private Integer paidAmt;
    /**
     * 未还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidPrin;
    /**
     * 未还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidInt;
    /**
     * 未还担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidGuarFee;
    /**
     * 未还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidPen;
    /**
     * 未还提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidPreFee;
    /**
     * 未还总金额
     */
    private Integer unpaidAmt;
    /**
     * 结清时间
     */
    private LocalDateTime paidOutTime;
    /**
     * 计提利息
     */
    @TermAmountDefinition(componentType = TermComponentType.ACCTING, amountType = ComponentAmountType.SCHD)
    private Integer acctingInt;
    /**
     * 计提罚息
     */
    private Integer acctingPen;
    /**
     * 退货利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.RETURN)
    private Integer refundInt;
    /**
     * 退货本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.RETURN)
    private Integer refundPrin;
    /**
     * 当期退货担保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.RETURN)
    private Integer refundGuarFee;
    /**
     * 退货溢缴款
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.OVER_PAY)
    private Integer returnDepositBal;
    /**
     * 扣款中标识
     */
    private Indicator deductFlag;
    /**
     * 是否出账
     */
    private Indicator outAccount;
    /**
     * 是否代偿
     */
    private CompensateStatus compensated;
    /**
     * 资金方
     */
    private String bank;
    /**
     * 资产编码
     */
    private String assetId;
    /**
     * 出账日期
     */
    private LocalDate outAccountAt;
}
