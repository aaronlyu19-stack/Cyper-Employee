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
public class LoanDO extends BaseDO {
    private String org;
    private String billNo;
    /**
     * 外部借据号
     */
    private String outBillNo;
    private String loanAcctNo;
    private String uid;
    private String custId;
    private String exBizOrderId;
    private String loanRegId;
    private String productCd;
    private String productSubCd;
    private Integer loanTerm;
    private Integer initTerm;
    private Integer loanPrin;
    private Integer loanOrigPrin;
    private String repayMethod;
    private LocalDate withdrawDate;
    @Deprecated
    private Integer withdrawAmt;
    private LocalDate lendingDate;
    private Integer lendingAmt;
    private Integer guaranteeFee;
    private Integer termNo;
    private Integer paidOutTermNo;
    @Deprecated
    private Integer xfrOutPrin;
    private LocalDate pmtDueDate;
    private LocalDate graceDate;
    private LocalDate overDueDate;
    private Integer overDueTerm;
    private Integer overDuePrin;
    private Integer overDueInt;
    private Integer overDuePen;
    private Integer overDueComp;
    private Integer overDueLateFee;
    private Integer overDueGuaranteeFee;
    private Integer overDueAmt;
    private Integer paidPrin;
    private Integer paidInt;
    private Integer paidPen;
    private Integer paidComp;
    private Integer paidLateFee;
    private Integer paidGuaranteeFee;
    private Integer paidAmt;
    @Deprecated
    private Integer totInt;
    @Deprecated
    private Integer totPen;
    @Deprecated
    private Integer totComp;
    @Deprecated
    private Integer totLateFee;
    private LoanStatus loanStatus;
    private String loanStatusHst;
    private FiveTier fiveTier;
    private FiveTier fiveTierAuto;
    private FiveTier fiveTierManual;
    private String ageCd;
    private String ageCdLast;
    private String ageCdMax;
    private String ageCdHst;
    private AgingType agingType;
    private LocalDate nextAgingDate;
    private LocalDate lastAgingDate;
    private LocalDate lastAcctingDate;
    private LoanAction lastLoanAction;
    private LocalDate lastActionDate;
    private String loanActionHst;
    private LocalDate lastRepayDate;
    private LocalDate setupDate;
    private LocalDate expireDate;
    private LocalDate initExpireDate;
    private LocalDate paidOutDate;
    private LocalDateTime paidOutTime;
    private LocalDate compenDate;
    private Integer advRepayPrin;
    private Integer returnAmt;
    private Integer returnCnt;
    private RateCycleType intRatePeriod;
    private BigDecimal intRate;
    private PenCalcAmtType penRadix;
    private RateCycleType penRatePeriod;
    private BigDecimal penRate;
    private RateCycleType compRatePeriod;
    private BigDecimal compRate;
    private String purpose;
    /**
     * 担保类型
     */
    private GuaranteeType guarType;
    /**
     * 主担保机构
     */
    private String guarPartnerCd;
    /**
     * 子担保机构
     */
    @Deprecated
    private String subGuarPartnerCd;
    /**
     * 代偿机构类型
     */
    private String compenPartnerType;
    /**
     * 是否联合贷
     */
    private Indicator isJointLoan;
    private Integer depositBal;
    private String bank;
    private String assetId;
    private Integer currRefundAmt;
    @LoanAmountDefinition(componentType = LoanComponentType.REFUND,amountType = ComponentAmountType.REFUND)
    private Integer schRefundAmt;
    @LoanAmountDefinition(componentType = LoanComponentType.REFUNDED,amountType = ComponentAmountType.REFUNDED)
    private Integer totRefundAmt;
    @LoanAmountDefinition(componentType = LoanComponentType.COMPENSATE_REFUNDED,amountType = ComponentAmountType.REFUNDED)
    private Integer totCompensateRefund;
    private OverDueStage overDueStage;
    private BigDecimal fundCostIntRate;
    private OverDueStage cutOverDueStage;
    private String bankCardId;
    private String businessType;
    private BigDecimal riskIntRate;
    /**
     * 外部综合费率（合作方传入的客户综合成本费率）
     */
    private BigDecimal externalComprehensiveRate;
    private Integer overdueDays;
    private String extOrderType;
    private Integer paidPreFee;
    private String coupInfo;
    private Integer settWavAmt;
    private String fullRefundInd;
    private Integer origSchdAmt;
    private Integer schdTotalAmt;
    private Integer unpaidAmt;
    private String channel;
    private LocalDate lastSettleDate;
    private Integer lastSettlePaidInt;
    private Integer lastSettlePaidGuarFee;
    private String subComponentType;
    private String outerRiskCode;
    /**
     * 助贷主体
     */
    private String collaborativeEntity;
    /**
     * 还款方式参数
     */
    private String repayMethodParameterNo;
    /**
     * 账单日参数
     */
    private String stmtRepayDateParameterNo;
    /**
     * 还款日月末参数
     */
    private String mappingRepayDateParameterNo;
    /**
     * 调整还款日参数
     */
    private String adjustRepayDateParameterNo;
    /**
     * 保费参数
     */
    private String guaranteeParameterNo;
    /**
     * 双保费参数
     */
    private String doubleGuaranteeParameterNo;
    /**
     * 罚息参数
     */
    private String penParameterNo;
    /**
     * 利率参数
     */
    private String rateParameterNo;
    /**
     * 灵活还款参数
     */
    private String freeRepayParameterNo;
    /**
     * 担保模式 ：INDEPENDENT（独立担保），UNION（联合担保）
     */
    private GuaranteeModelEnum guaranteeModel;
    /**
     * 担保类型编码：INDEPENDENT_RE,UNION_RE
     */
    private String guaranteeCode;
    /**
     * 担保公司
     */
    private String guaranteeCompanyCode;
    /**
     * 是否反担保
     */
    private Indicator reverseGuarantee;
    /**
     * 反担保公司
     */
    private String reverseGuaranteeCompany;
    /**
     * 是否再担保
     */
    private Indicator againGuarantee;
    /**
     * 再担保公司
     */
    private String againGuaranteeCompany;
    /**
     * 是否再反担保
     */
    private Indicator againReverseGuarantee;
    /**
     * 再反担保公司
     */
    private String againReverseGuaranteeCompany;
    /**
     * 结清类型
     */
    private PaidOutType paidOutType;

}
