package cn.sunline.cls.base.facility.infrastructure.shared.model;

import cn.sunline.cls.infrastructure.model.bo.BClsLoanDef;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.LoanFeeMethod;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.shared.DataTypeUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.UniqueConstraint;
import javax.persistence.Version;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import cn.sunline.common.annotation.LogicalName;

/**
 * @author kite-maven-plugin
 * 借据定义表
 */
@SuppressWarnings("serial")
@Entity
@LogicalName("借据定义表")
@DynamicInsert(true)
@DynamicUpdate(true)
@Table(name = "cls_loan_def", uniqueConstraints = {@UniqueConstraint(columnNames = {"agent_partner_cd", "ex_biz_order_id"})})
public class ClsLoanDefWithAssignedId implements Serializable {

    @Id
    @LogicalName("ID")
    @Column(name = "id", nullable = false)
    private Long id;

    @LogicalName("机构编号")
    @Column(name = "org", nullable = false, length = 12)
    private String org;

    @LogicalName("渠道协作方")
    @Column(name = "agent_partner_cd", nullable = true, length = 32)
    private String agentPartnerCd;

    @LogicalName("外部业务订单号")
    @Column(name = "ex_biz_order_id", nullable = false, length = 64)
    private String exBizOrderId;

    @LogicalName("客户编号")
    @Column(name = "cust_id", nullable = false, length = 36)
    private String custId;

    @LogicalName("客户唯一标识")
    @Column(name = "uid", nullable = true, length = 36)
    private String uid;

    @LogicalName("借款账户编号")
    @Column(name = "loan_acct_no", nullable = false, length = 32)
    private String loanAcctNo;

    @LogicalName("借据编号")
    @Column(name = "bill_no", nullable = true, length = 45)
    private String billNo;

    @LogicalName("贷款登记编号")
    @Column(name = "loan_reg_id", nullable = false, length = 32)
    private String loanRegId;

    @LogicalName("产品组代码")
    @Column(name = "product_group_cd", nullable = false, length = 32)
    private String productGroupCd;

    @LogicalName("产品代码")
    @Column(name = "product_cd", nullable = false, length = 32)
    private String productCd;

    @LogicalName("子产品代码")
    @Column(name = "product_sub_cd", nullable = false, length = 80)
    private String productSubCd;

    @LogicalName("贷款期数")
    @Column(name = "loan_term", nullable = false)
    private Integer loanTerm;

    @LogicalName("周期间隔")
    @Column(name = "cycle_interval", nullable = false)
    private Integer cycleInterval;

    @LogicalName("提款金额")
    @Column(name = "withdraw_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal withdrawAmt;

    @Enumerated(EnumType.STRING)
    @LogicalName("还款方式")
    @Column(name = "repay_method", nullable = false)
    private RepayMethod repayMethod;

    @Enumerated(EnumType.STRING)
    @LogicalName("基准利率单位")
    @Column(name = "int_rate_period", nullable = false)
    private RatePeriod intRatePeriod;

    @LogicalName("协议利率")
    @Column(name = "int_rate", nullable = false, precision = 12, scale = 8)
    private BigDecimal intRate;

    @LogicalName("客户浮动利率")
    @Column(name = "float_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal floatRate;

    @Enumerated(EnumType.STRING)
    @LogicalName("罚息计息基数")
    @Column(name = "pen_radix", nullable = false)
    private BucketRadix penRadix;

    @Enumerated(EnumType.STRING)
    @LogicalName("罚息利率单位")
    @Column(name = "pen_rate_period", nullable = false)
    private RatePeriod penRatePeriod;

    @LogicalName("罚息利率")
    @Column(name = "pen_rate", nullable = false, precision = 12, scale = 8)
    private BigDecimal penRate;

    @LogicalName("二档罚息利率")
    @Column(name = "pen_up_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal penUpRate;

    @LogicalName("挪用罚息利率")
    @Column(name = "pen_purpose_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal penPurposeRate;

    @Enumerated(EnumType.STRING)
    @LogicalName("复利利率单位")
    @Column(name = "comp_rate_period", nullable = true)
    private RatePeriod compRatePeriod;

    @LogicalName("复利利率")
    @Column(name = "comp_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal compRate;

    @Enumerated(EnumType.STRING)
    @LogicalName("贷款服务费收取方式")
    @Column(name = "loan_serv_fee_method", nullable = true)
    private LoanFeeMethod loanServFeeMethod;

    @Enumerated(EnumType.STRING)
    @LogicalName("贷款服务费基数")
    @Column(name = "loan_serv_fee_radix", nullable = true)
    private BucketRadix loanServFeeRadix;

    @LogicalName("贷款服务费率")
    @Column(name = "loan_serv_fee_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal loanServFeeRate;

    @LogicalName("贷款服务附加费")
    @Column(name = "loan_serv_fee_val", nullable = true, precision = 19, scale = 0)
    private BigDecimal loanServFeeVal;

    @Enumerated(EnumType.STRING)
    @LogicalName("分期服务费收取方式")
    @Column(name = "term_serv_fee_method", nullable = true)
    private LoanFeeMethod termServFeeMethod;

    @Enumerated(EnumType.STRING)
    @LogicalName("分期服务费基数")
    @Column(name = "term_serv_fee_radix", nullable = true)
    private BucketRadix termServFeeRadix;

    @LogicalName("分期服务费率")
    @Column(name = "term_serv_fee_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal termServFeeRate;

    @LogicalName("分期服务附加费")
    @Column(name = "term_serv_fee_val", nullable = true, precision = 19, scale = 0)
    private BigDecimal termServFeeVal;

    @Enumerated(EnumType.STRING)
    @LogicalName("担保费收取方式")
    @Column(name = "guarantee_fee_method", nullable = true)
    private LoanFeeMethod guaranteeFeeMethod;

    @Enumerated(EnumType.STRING)
    @LogicalName("担保费基数")
    @Column(name = "guarantee_fee_radix", nullable = true)
    private BucketRadix guaranteeFeeRadix;

    @LogicalName("担保费率")
    @Column(name = "guarantee_fee_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal guaranteeFeeRate;

    @LogicalName("担保费附加费")
    @Column(name = "guarantee_fee_val", nullable = true, precision = 19, scale = 0)
    private BigDecimal guaranteeFeeVal;

    @LogicalName("附属信息")
    @Column(name = "attach_info", nullable = true, length = 4000)
    private String attachInfo;

    @Enumerated(EnumType.STRING)
    @LogicalName("是否联合贷款")
    @Column(name = "is_joint_loan", nullable = false)
    private Indicator isJointLoan;

    @LogicalName("贷款用途")
    @Column(name = "purpose", nullable = true, length = 8)
    private String purpose;

    @LogicalName("客户风险定价")
    @Column(name = "risk_int_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal riskIntRate;

    @LogicalName("资金方靠档利率")
    @Column(name = "fund_dep_int_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal fundDepIntRate;

    @LogicalName("资金方成本利率")
    @Column(name = "fund_cost_int_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal fundCostIntRate;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("创建时间")
    @Column(name = "created_at", nullable = false)
    private Date createdAt;

    @LogicalName("创建人")
    @Column(name = "created_by", nullable = false, length = 32)
    private String createdBy;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("更新时间")
    @Column(name = "updated_at", nullable = false)
    private Date updatedAt;

    @LogicalName("更新人")
    @Column(name = "updated_by", nullable = false, length = 32)
    private String updatedBy;

    @LogicalName("乐观锁版本号")
    @Column(name = "jpa_version", nullable = false)
    @Version
    private Integer jpaVersion;

    /**
     * <p>ID</p>
     */
    public Long getId() {
        return id;
    }

    /**
     * <p>ID</p>
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * <p>机构编号</p>
     */
    public String getOrg() {
        return org;
    }

    /**
     * <p>机构编号</p>
     */
    public void setOrg(String org) {
        this.org = org;
    }

    /**
     * <p>渠道协作方</p>
     */
    public String getAgentPartnerCd() {
        return agentPartnerCd;
    }

    /**
     * <p>渠道协作方</p>
     */
    public void setAgentPartnerCd(String agentPartnerCd) {
        this.agentPartnerCd = agentPartnerCd;
    }

    /**
     * <p>外部业务订单号</p>
     */
    public String getExBizOrderId() {
        return exBizOrderId;
    }

    /**
     * <p>外部业务订单号</p>
     */
    public void setExBizOrderId(String exBizOrderId) {
        this.exBizOrderId = exBizOrderId;
    }

    /**
     * <p>客户编号</p>
     */
    public String getCustId() {
        return custId;
    }

    /**
     * <p>客户编号</p>
     */
    public void setCustId(String custId) {
        this.custId = custId;
    }

    /**
     * <p>客户唯一标识</p>
     */
    public String getUid() {
        return uid;
    }

    /**
     * <p>客户唯一标识</p>
     */
    public void setUid(String uid) {
        this.uid = uid;
    }

    /**
     * <p>借款账户编号</p>
     * <p>借款账户编号</p>
     */
    public String getLoanAcctNo() {
        return loanAcctNo;
    }

    /**
     * <p>借款账户编号</p>
     * <p>借款账户编号</p>
     */
    public void setLoanAcctNo(String loanAcctNo) {
        this.loanAcctNo = loanAcctNo;
    }

    /**
     * <p>借据编号</p>
     */
    public String getBillNo() {
        return billNo;
    }

    /**
     * <p>借据编号</p>
     */
    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    /**
     * <p>贷款登记编号</p>
     */
    public String getLoanRegId() {
        return loanRegId;
    }

    /**
     * <p>贷款登记编号</p>
     */
    public void setLoanRegId(String loanRegId) {
        this.loanRegId = loanRegId;
    }

    /**
     * <p>产品组代码</p>
     */
    public String getProductGroupCd() {
        return productGroupCd;
    }

    /**
     * <p>产品组代码</p>
     */
    public void setProductGroupCd(String productGroupCd) {
        this.productGroupCd = productGroupCd;
    }

    /**
     * <p>产品代码</p>
     */
    public String getProductCd() {
        return productCd;
    }

    /**
     * <p>产品代码</p>
     */
    public void setProductCd(String productCd) {
        this.productCd = productCd;
    }

    /**
     * <p>子产品代码</p>
     */
    public String getProductSubCd() {
        return productSubCd;
    }

    /**
     * <p>子产品代码</p>
     */
    public void setProductSubCd(String productSubCd) {
        this.productSubCd = productSubCd;
    }

    /**
     * <p>贷款期数</p>
     */
    public Integer getLoanTerm() {
        return loanTerm;
    }

    /**
     * <p>贷款期数</p>
     */
    public void setLoanTerm(Integer loanTerm) {
        this.loanTerm = loanTerm;
    }

    /**
     * <p>周期间隔</p>
     */
    public Integer getCycleInterval() {
        return cycleInterval;
    }

    /**
     * <p>周期间隔</p>
     */
    public void setCycleInterval(Integer cycleInterval) {
        this.cycleInterval = cycleInterval;
    }

    /**
     * <p>提款金额</p>
     */
    public BigDecimal getWithdrawAmt() {
        return withdrawAmt;
    }

    /**
     * <p>提款金额</p>
     */
    public void setWithdrawAmt(BigDecimal withdrawAmt) {
        this.withdrawAmt = withdrawAmt;
    }

    /**
     * <p>还款方式</p>
     */
    public RepayMethod getRepayMethod() {
        return repayMethod;
    }

    /**
     * <p>还款方式</p>
     */
    public void setRepayMethod(RepayMethod repayMethod) {
        this.repayMethod = repayMethod;
    }

    /**
     * <p>基准利率单位</p>
     */
    public RatePeriod getIntRatePeriod() {
        return intRatePeriod;
    }

    /**
     * <p>基准利率单位</p>
     */
    public void setIntRatePeriod(RatePeriod intRatePeriod) {
        this.intRatePeriod = intRatePeriod;
    }

    /**
     * <p>协议利率</p>
     */
    public BigDecimal getIntRate() {
        return intRate;
    }

    /**
     * <p>协议利率</p>
     */
    public void setIntRate(BigDecimal intRate) {
        this.intRate = intRate;
    }

    /**
     * <p>客户浮动利率</p>
     * <p>浮动利率为1则不浮动</p>
     */
    public BigDecimal getFloatRate() {
        return floatRate;
    }

    /**
     * <p>客户浮动利率</p>
     * <p>浮动利率为1则不浮动</p>
     */
    public void setFloatRate(BigDecimal floatRate) {
        this.floatRate = floatRate;
    }

    /**
     * <p>罚息计息基数</p>
     */
    public BucketRadix getPenRadix() {
        return penRadix;
    }

    /**
     * <p>罚息计息基数</p>
     */
    public void setPenRadix(BucketRadix penRadix) {
        this.penRadix = penRadix;
    }

    /**
     * <p>罚息利率单位</p>
     */
    public RatePeriod getPenRatePeriod() {
        return penRatePeriod;
    }

    /**
     * <p>罚息利率单位</p>
     */
    public void setPenRatePeriod(RatePeriod penRatePeriod) {
        this.penRatePeriod = penRatePeriod;
    }

    /**
     * <p>罚息利率</p>
     */
    public BigDecimal getPenRate() {
        return penRate;
    }

    /**
     * <p>罚息利率</p>
     */
    public void setPenRate(BigDecimal penRate) {
        this.penRate = penRate;
    }

    /**
     * <p>二档罚息利率</p>
     */
    public BigDecimal getPenUpRate() {
        return penUpRate;
    }

    /**
     * <p>二档罚息利率</p>
     */
    public void setPenUpRate(BigDecimal penUpRate) {
        this.penUpRate = penUpRate;
    }

    /**
     * <p>挪用罚息利率</p>
     */
    public BigDecimal getPenPurposeRate() {
        return penPurposeRate;
    }

    /**
     * <p>挪用罚息利率</p>
     */
    public void setPenPurposeRate(BigDecimal penPurposeRate) {
        this.penPurposeRate = penPurposeRate;
    }

    /**
     * <p>复利利率单位</p>
     */
    public RatePeriod getCompRatePeriod() {
        return compRatePeriod;
    }

    /**
     * <p>复利利率单位</p>
     */
    public void setCompRatePeriod(RatePeriod compRatePeriod) {
        this.compRatePeriod = compRatePeriod;
    }

    /**
     * <p>复利利率</p>
     */
    public BigDecimal getCompRate() {
        return compRate;
    }

    /**
     * <p>复利利率</p>
     */
    public void setCompRate(BigDecimal compRate) {
        this.compRate = compRate;
    }

    /**
     * <p>贷款服务费收取方式</p>
     */
    public LoanFeeMethod getLoanServFeeMethod() {
        return loanServFeeMethod;
    }

    /**
     * <p>贷款服务费收取方式</p>
     */
    public void setLoanServFeeMethod(LoanFeeMethod loanServFeeMethod) {
        this.loanServFeeMethod = loanServFeeMethod;
    }

    /**
     * <p>贷款服务费基数</p>
     */
    public BucketRadix getLoanServFeeRadix() {
        return loanServFeeRadix;
    }

    /**
     * <p>贷款服务费基数</p>
     */
    public void setLoanServFeeRadix(BucketRadix loanServFeeRadix) {
        this.loanServFeeRadix = loanServFeeRadix;
    }

    /**
     * <p>贷款服务费率</p>
     */
    public BigDecimal getLoanServFeeRate() {
        return loanServFeeRate;
    }

    /**
     * <p>贷款服务费率</p>
     */
    public void setLoanServFeeRate(BigDecimal loanServFeeRate) {
        this.loanServFeeRate = loanServFeeRate;
    }

    /**
     * <p>贷款服务附加费</p>
     */
    public BigDecimal getLoanServFeeVal() {
        return loanServFeeVal;
    }

    /**
     * <p>贷款服务附加费</p>
     */
    public void setLoanServFeeVal(BigDecimal loanServFeeVal) {
        this.loanServFeeVal = loanServFeeVal;
    }

    /**
     * <p>分期服务费收取方式</p>
     */
    public LoanFeeMethod getTermServFeeMethod() {
        return termServFeeMethod;
    }

    /**
     * <p>分期服务费收取方式</p>
     */
    public void setTermServFeeMethod(LoanFeeMethod termServFeeMethod) {
        this.termServFeeMethod = termServFeeMethod;
    }

    /**
     * <p>分期服务费基数</p>
     */
    public BucketRadix getTermServFeeRadix() {
        return termServFeeRadix;
    }

    /**
     * <p>分期服务费基数</p>
     */
    public void setTermServFeeRadix(BucketRadix termServFeeRadix) {
        this.termServFeeRadix = termServFeeRadix;
    }

    /**
     * <p>分期服务费率</p>
     */
    public BigDecimal getTermServFeeRate() {
        return termServFeeRate;
    }

    /**
     * <p>分期服务费率</p>
     */
    public void setTermServFeeRate(BigDecimal termServFeeRate) {
        this.termServFeeRate = termServFeeRate;
    }

    /**
     * <p>分期服务附加费</p>
     */
    public BigDecimal getTermServFeeVal() {
        return termServFeeVal;
    }

    /**
     * <p>分期服务附加费</p>
     */
    public void setTermServFeeVal(BigDecimal termServFeeVal) {
        this.termServFeeVal = termServFeeVal;
    }

    /**
     * <p>担保费收取方式</p>
     */
    public LoanFeeMethod getGuaranteeFeeMethod() {
        return guaranteeFeeMethod;
    }

    /**
     * <p>担保费收取方式</p>
     */
    public void setGuaranteeFeeMethod(LoanFeeMethod guaranteeFeeMethod) {
        this.guaranteeFeeMethod = guaranteeFeeMethod;
    }

    /**
     * <p>担保费基数</p>
     */
    public BucketRadix getGuaranteeFeeRadix() {
        return guaranteeFeeRadix;
    }

    /**
     * <p>担保费基数</p>
     */
    public void setGuaranteeFeeRadix(BucketRadix guaranteeFeeRadix) {
        this.guaranteeFeeRadix = guaranteeFeeRadix;
    }

    /**
     * <p>担保费率</p>
     */
    public BigDecimal getGuaranteeFeeRate() {
        return guaranteeFeeRate;
    }

    /**
     * <p>担保费率</p>
     */
    public void setGuaranteeFeeRate(BigDecimal guaranteeFeeRate) {
        this.guaranteeFeeRate = guaranteeFeeRate;
    }

    /**
     * <p>担保费附加费</p>
     */
    public BigDecimal getGuaranteeFeeVal() {
        return guaranteeFeeVal;
    }

    /**
     * <p>担保费附加费</p>
     */
    public void setGuaranteeFeeVal(BigDecimal guaranteeFeeVal) {
        this.guaranteeFeeVal = guaranteeFeeVal;
    }

    /**
     * <p>附属信息</p>
     */
    public String getAttachInfo() {
        return attachInfo;
    }

    /**
     * <p>附属信息</p>
     */
    public void setAttachInfo(String attachInfo) {
        this.attachInfo = attachInfo;
    }

    /**
     * <p>是否联合贷款</p>
     */
    public Indicator getIsJointLoan() {
        return isJointLoan;
    }

    /**
     * <p>是否联合贷款</p>
     */
    public void setIsJointLoan(Indicator isJointLoan) {
        this.isJointLoan = isJointLoan;
    }

    /**
     * <p>贷款用途</p>
     */
    public String getPurpose() {
        return purpose;
    }

    /**
     * <p>贷款用途</p>
     */
    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    /**
     * <p>客户风险定价</p>
     */
    public BigDecimal getRiskIntRate() {
        return riskIntRate;
    }

    /**
     * <p>客户风险定价</p>
     */
    public void setRiskIntRate(BigDecimal riskIntRate) {
        this.riskIntRate = riskIntRate;
    }

    /**
     * <p>资金方靠档利率</p>
     */
    public BigDecimal getFundDepIntRate() {
        return fundDepIntRate;
    }

    /**
     * <p>资金方靠档利率</p>
     */
    public void setFundDepIntRate(BigDecimal fundDepIntRate) {
        this.fundDepIntRate = fundDepIntRate;
    }

    /**
     * <p>资金方成本利率</p>
     */
    public BigDecimal getFundCostIntRate() {
        return fundCostIntRate;
    }

    /**
     * <p>资金方成本利率</p>
     */
    public void setFundCostIntRate(BigDecimal fundCostIntRate) {
        this.fundCostIntRate = fundCostIntRate;
    }

    /**
     * <p>创建时间</p>
     */
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * <p>创建时间</p>
     */
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * <p>创建人</p>
     */
    public String getCreatedBy() {
        return createdBy;
    }

    /**
     * <p>创建人</p>
     */
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * <p>更新时间</p>
     */
    public Date getUpdatedAt() {
        return updatedAt;
    }

    /**
     * <p>更新时间</p>
     */
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * <p>更新人</p>
     */
    public String getUpdatedBy() {
        return updatedBy;
    }

    /**
     * <p>更新人</p>
     */
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    /**
     * <p>乐观锁版本号</p>
     */
    public Integer getJpaVersion() {
        return jpaVersion;
    }

    /**
     * <p>乐观锁版本号</p>
     */
    public void setJpaVersion(Integer jpaVersion) {
        this.jpaVersion = jpaVersion;
    }

}