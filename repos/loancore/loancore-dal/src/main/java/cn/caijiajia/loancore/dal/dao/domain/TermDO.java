package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class TermDO extends BaseDO {
    private String termId;
    private String org;
    @Deprecated
    private String loanRegId;
    @Deprecated
    private String custId;
    @Deprecated
    private String loanAcctNo;
    private String uid;
    private String stmtNo;
    private String billNo;
    private String productCd;
    private String productSubCd;
    private Integer termNo;
    private LocalDate pmtDueDate;
    private LocalDate graceDate;
    private TermStatus termStatus;
    @Deprecated
    private String ageCd;
    @Deprecated
    private Integer dueBal = 0;
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.ORIG)
    private Integer origSchdPrin;
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.ORIG)
    private Integer origSchdInt;
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.ORIG)
    private Integer origSchdGuarFee;
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.ORIG)
    private Integer origSchdPen;
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.ORIG)
    @Deprecated
    private Integer origSchdComp;
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.ORIG)
    @Deprecated
    private Integer origSchdLateFee;
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.ORIG)
    private Integer origSchdPreFee;
    @Deprecated
    private Integer origLoanAmt;
    private Integer origSchdAmt;
    @Deprecated
    private Integer schdPrin;
    @Deprecated
    private Integer schdInt;
    @Deprecated
    private Integer schdGuaranteeFee;
    @Deprecated
    private Integer schdAmt;
    @Deprecated
    private Integer ctdPrin;
    @Deprecated
    private Integer ctdInt;
    @Deprecated
    private Integer ctdPen;
    @Deprecated
    private Integer ctdComp;
    @Deprecated
    private Integer ctdLateFee;
    @Deprecated
    private Integer ctdGuaranteeFee;
    @Deprecated
    private Integer acruInt;
    private Integer acruPen;
    @Deprecated
    private Integer acruComp;
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.COUPON)
    private Integer coupPrin;
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.COUPON)
    private Integer coupInt;
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.COUPON)
    private Integer coupGuarFee;
    private Integer coupAmt;
    private Integer totInt;
    @Deprecated
    private Integer totPen;
    @Deprecated
    private Integer totComp;
    @Deprecated
    private Integer totLateFee;
    @TermAmountDefinition(componentType = TermComponentType.ACCTING, amountType = ComponentAmountType.SCHD)
    private Integer acctingInt;
    private Integer acctingPen;
    private LocalDate setupDate;
    @Deprecated
    private LocalDate paidOutDate;
    private LocalDateTime paidOutTime;
    @Deprecated
    private BigDecimal intRate;
    @Deprecated
    private BigDecimal penRate;
    @Deprecated
    private BigDecimal compRate;
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.ADJUST)
    private Integer adjPrin;
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.ADJUST)
    private Integer adjInt;
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.ADJUST)
    private Integer adjGuarFee;
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.ADJUST)
    private Integer adjPen;
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.ADJUST)
    @Deprecated
    private Integer adjComp;
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.ADJUST)
    @Deprecated
    private Integer adjLateFee;
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.ADJUST)
    private Integer adjPreFee;
    private Integer adjAmt;
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.SCHD)
    private Integer schdTotalPrin;
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.SCHD)
    private Integer schdTotalInt;
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.SCHD)
    private Integer schdTotalGuarFee;
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.SCHD)
    private Integer schdTotalPen;
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.SCHD)
    @Deprecated
    private Integer schdTotalComp;
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.SCHD)
    @Deprecated
    private Integer schdTotalLateFee;
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.SCHD)
    private Integer schdTotalPreFee;
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.PAID)
    private Integer paidPrin;
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.PAID)
    private Integer paidInt;
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.PAID)
    private Integer paidPen;
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.PAID)
    @Deprecated
    private Integer paidLateFee;
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.PAID)
    @Deprecated
    private Integer paidComp;
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.PAID)
    private Integer paidGuaranteeFee;
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.PAID)
    private Integer paidPreFee;
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidPrin;
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidInt;
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidGuarFee;
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidPen;
    @TermAmountDefinition(componentType = TermComponentType.COMPOUND, amountType = ComponentAmountType.UNPAID)
    @Deprecated
    private Integer unpaidComp;
    @TermAmountDefinition(componentType = TermComponentType.LATE_FEE, amountType = ComponentAmountType.UNPAID)
    @Deprecated
    private Integer unpaidLateFee;
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidPreFee;
    private String deductType;
    private OverDueStage overdueStage;
    private OverDueStage hstMaxOverdueStage;
    private Integer overdueDays;
    private Integer hstMaxOverdueDays;
    private TermDealType termDealType;
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.RETURN)
    private Integer refundInt;
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.RETURN)
    private Integer refundPrin;
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.RETURN)
    private Integer refundGuarFee;
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.OVER_PAY)
    private Integer returnDepositBal;
    private Indicator payFlag;
    private String fund;
    /**
     * 资金包
     */
    private String assetId;
    private Integer schdTotalAmt;
    private Integer paidAmt;
    private Integer unpaidAmt;
    // 上一次计算罚息日期
    private LocalDate lastPenAt;
    // 上一次利息计提日期
    @Deprecated
    private LocalDate lastAcctingAt;
    // 出账日期
    private LocalDate outAccountAt;

    /**
     * 代偿标记
     */
    private CompensateStatus compensated;
    /**
     * 回购标记
     */
    private BuybackStatus buyback;
    /**
     * 是否出账
     */
    private Indicator outAccount;
    /**
     * 结清类型
     */
    private PaidOutType paidOutType;

    /**
     * 归属主体
     */
    private String ownedOrg;

}
