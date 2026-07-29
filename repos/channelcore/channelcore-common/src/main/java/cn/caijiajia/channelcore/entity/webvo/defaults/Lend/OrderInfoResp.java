
package cn.caijiajia.channelcore.entity.webvo.defaults.Lend;

import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 订单详情
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/24
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderInfoResp {
    /** 数禾UID **/
    private String uid;
    /** 轻重资产类型 (API_ASSET | API_LIGHT) **/
    private String orderType;
    /** 账户号 **/
    private String accountNo;
    /** 放款资方 **/
    private String bank;
    /** 放款资金包 **/
    private String assetId;
    /** 轻重资产类型 (API_ASSET | API_LIGHT) **/
    private String businessType;
    /** 客户可见的订单号（21218603246440293） **/
    private String cusOrderNo;
    /** 逾期天数 **/
    private int exceedDay;
    /** 逾期状态（M0~Mn） **/
    private String exceedStatus;
    /** 月利率(0.02999167) **/
    private BigDecimal feeRate;
    /** 年化费率（35.99） **/
    private BigDecimal annualFeeRate;
    /** 算息方式 **/
    private String feeType;
    /** 罚息利率 **/
    private BigDecimal interestRate;
    /** 滞纳金利率 **/
    private BigDecimal lateFeeRate;
    /** 放款卡ID **/
    private String lendCardId;
    /** 放款状态（LENDING OVERDUE PAY_OFF） **/
    private String lendStatus;
    /** 放款时间 **/
    private Date lendTime;
    /** 内部订单号 **/
    private String orderNo;
    /** 订单期数 **/
    private Integer totalStage;
    /** 当前期数 **/
    private Integer termNo;
    /** 已还期数 **/
    private Integer paidNo;    
    //开始日期
    /** 启息日（待确认） **/
    private Date startDate;
    
    ///////// 订单维度 1
    /** 订单总金额 **/
    private Integer totalAmount;
    /** 订单本金 **/
    private Integer principal;
    /** 订单手续费 **/
    private Integer totalFee;
    /** 订单罚息 **/
    private Integer totalInterest;
    /** 订单滞纳金 **/
    private Integer totalLateFee;
    /** 订单担保费 **/
    private Integer totalGuaranteeFee;
    /** 实际还款时间 **/
    private Date repaidAt;
    /** 应还款日 **/
    private Date repaymentDate;
    ///////// 待还维度 2
    /** 待还总金额 **/
    private Integer leftAmount;
    /** 待还本金 **/
    private Integer leftPrincipal;
    /** 待还手续费 **/
    private Integer leftFee;
    /** 待还罚息 **/
    private Integer leftInterest;
    /** 待还滞纳金**/
    private Integer leftLateFee;
    /** 待还担保费**/
    private Integer leftWarrantyFee;
    /** 待还提前结清违约金**/
    private Integer leftPrepaymentFee;
    /** 调整总金额 **/
    private Integer adjustAmount;
    /** 调整本金 **/
    private Integer adjustPrincipal;
    /** 调整利息 **/
    private Integer adjustFee;
    /** 调整罚息 **/
    private Integer adjustInterest;
    /** 调整滞纳金 **/
    private Integer adjustLateFe;
    /** 调整担保费 **/
    private Integer adjustWarrantyFee;
    /** 调整提前结清手续费 **/
    private Integer adjustPrepaymentFee;
    /** 调整复利 **/
    private Integer adjustCompoundInterest;
    ///////  已还维度 3
    /** 已还总金额 **/
    private Integer paidAmount;
    /** 已还本金 **/
    private Integer paidPrincipal;
    /** 已还手续费 **/
    private Integer paidFee;
    /** 已还罚息 **/
    private Integer paidInterest;
    /** 已还滞纳金 **/
    private Integer paidLateFee;
    /** 已还担保费 **/
    private Integer paidWarrantyFee;
    /** 已还提前结清违约金 **/
    private Integer paidPrepaymentFee;
    /** 订单结清日 **/
    private Date settleDate;
    /** 订单快照 **/
    private String snapShot;
    /** 分期计划明细 **/
    private List<OrderPlanResp> plans;
    private int originalEarlySettleFee;
    private int discountedEarlySettleFee;
    private int earlySettleAmount;
    
    private Date firstInterestDate;
    /**
     * 受让方
     */
    private String soldTo;
    /**
     * 出让时间
     */
    private Date soldTime;
    /**
     * 产品组编码
     */
    private String productGroupCd;
    /**
     * 产品编码
     */
    private String productCd;

    //担保机构
    private String guaranteeCompany;

   //担保机构统一社会信用代码
    private String guaranteeCreditCode;

    
    private Integer totalPrepaymentFee;              //提前结清违约金
    
    
    /**
     * 优惠利息
     */
    private Integer couponFeeDownAmount;
    /**
     * 优惠担保费
     */
    private Integer couponWarrantyFeeDownAmount;
    /**
     * 应还复利
     */
    private Integer totalCompoundInterest;
    /**
     * 剩余应还复利
     */
    private Integer leftCompoundInterest;

    /**
     * 已还复利
     */
    private Integer paidCompoundInterest;

    /**
     * 是否出让结清
     * Y 是
     * N 否
     */
    private String soldPayoff;

    /**
     * 出让后结清时间
     */
    private Date soldPayoffTime;

    /**
     * 支付标识
     */
    private String payFlag;

    /**
     * 是否amc放款
     * Y（是），N（否）
     */
    private String whetherAmc;

    /**
     * amc主体
     */
    private String amcCompany;

    /**
     * 资产管理咨询费
     */
    private Integer totalAmcFee;

    /**
     * 待还资产管理咨询费
     */
    private Integer leftAmcFee;

    /**
     * 已还资产管理咨询费
     */
    private Integer paidAmcFee;

}
