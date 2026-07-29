package cn.caijiajia.channelcore.components.domain.loan;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <pre>
 * 借据变更日志
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/26
 */
@Getter
@Setter
@ToString
public class LoanLogBO {

    /**
     * 渠道uid
     */
    private String channelUid;

    /**
     * 客户uid
     */
    private String uid;

    /**
     * 渠道借据号
     */
    private String channelOrderNo;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 借据变动流水号
     */
    private String eventId;

    /**
     * 关联编号
     */
    private String logUnionId;

    /**
     * 小贷订单调整流水号
     */
    private String adjustId;

    /**
     * 订单调整类型
     */
    private String adjustType;

    /**
     * 订单调整状态
     */
    private String adjustStatus;

    /**
     * 原始订单逾期状态
     */
    private String preOverdueStatus;

    /**
     * 当前订单逾期状态
     */
    private String postOverdueStatus;

    /**
     * 原始贷款状态
     */
    private String preLoanStatus;

    /**
     * 当前贷款状态
     */
    private String postLoanStatus;

    /**
     * 原始订单日切逾期状态
     */
    private String preCutdayExceedStatus;

    /**
     * 当前订单日切逾期状态
     */
    private String postCutdayExceedStatus;

    /**
     * 支付订单编号
     */
    private String orderId;

    /**
     * 原始总本金
     */
    private Integer loanPrin;

    /**
     * 产品业务类型
     */
    private String bizType;

    /**
     * 小贷资方
     */
    private String bank;

    /**
     * 产品 小贷产品
     */
    private String productCd;

    /**
     * 总期数
     */
    private Integer loanTerm;

    /**
     * 放款卡ID
     *
     */
    private String bankCardId;

    /**
     * 借款用途
     */
    private String lendPurpose;

    /**
     * 年化利率-券前
     */
    private BigDecimal riskIntRate;

    /**
     * 年化利率
     */
    private BigDecimal intRate;

    /**
     * 借款日期
     */
    private Date lendingDate;

    /**
     * 订单创建时间
     */
    private Date orderCreateTime;

    /**
     * 小贷资金包
     */
    private String assetId;

    /**
     * 放款机构号
     */
    private String lendFundId;

    /**
     * 订单退款金额
     */
    private BigDecimal refundedAmount;

    /**
     * 退款成功渠道
     */
    private String refundChannel;

    /**
     * 溢缴款余额
     */
    private BigDecimal depositBal;

    /**
     * 订单还款总金额
     */
    private BigDecimal repayAmount;

    /**
     * 还款渠道
     */
    private String channel;

    /**
     * 还款扣款入账流水号
     */
    private String inComeserial;

    /**
     * 还款工单类型
     */
    private String workOrderType;

    /**
     * 逾期天数
     */
    private Integer overdueDays;

    /**
     * 打标批次号
     */
    private String batchNo;

    /**
     * 优惠券信息
     */
    private String coupInfo;

    /**
     * 交易时间
     */
    private Date transDate;

    /**
     * 退款类型
     */
    private String refundType;

    /**
     * 返现信息明细
     */
    private String rebateDetails;

    /**
     * 资方入账时间
     */
    private Date dockingIncomeDate;

    /**
     * 变更分期
     */
    private String adjustTerm;

    /**
     * 是否联合贷款（Y是N否）
     */
    private String isJointLoan;

    /**
     * 是否amc放款：Y（是），N（否）
     */
    private String whetherAmc;

    /**
     * amc主体
     */
    private String amcCompany;

    /**
     * 助贷主体
     */
    private String collaborativeEntity;

    /**
     * 实际年化利率
     */
    private BigDecimal realAnnualFeeRate;

    /**
     * 实际年化利率（无返现）
     */
    private BigDecimal realRateWithoutRebateAmount;

    /**
     * 罚息利率
     */
    private BigDecimal penRate;

    /**
     * 外部综合费率
     */
    private BigDecimal externalComprehensiveRate;
}
