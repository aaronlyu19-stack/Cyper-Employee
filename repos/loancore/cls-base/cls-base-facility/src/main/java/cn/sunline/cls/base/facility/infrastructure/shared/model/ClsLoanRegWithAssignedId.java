package cn.sunline.cls.base.facility.infrastructure.shared.model;

import cn.sunline.cls.infrastructure.model.bo.BClsLoanReg;
import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.cls.param.enums.LoanType;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.shared.DataTypeUtils;
import cn.sunline.common.shared.HasMapping;
import cn.sunline.dbs.shared.PrimaryKey;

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
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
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
 * 借据登记表
 */
@SuppressWarnings("serial")
@Entity
@LogicalName("借据登记表")
@DynamicInsert(true)
@DynamicUpdate(true)
@Table(name = "cls_loan_reg", uniqueConstraints = {@UniqueConstraint(columnNames = {"loan_reg_id"})})
public class ClsLoanRegWithAssignedId implements Serializable {

    @Id
    @LogicalName("ID")
    @Column(name = "id", nullable = false)
    private Long id;

    @LogicalName("机构编号")
    @Column(name = "org", nullable = false, length = 12)
    private String org;

    @LogicalName("贷款登记编号")
    @Column(name = "loan_reg_id", nullable = false, length = 32)
    private String loanRegId;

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

    @LogicalName("订单编号")
    @Column(name = "order_id", nullable = true, length = 64)
    private String orderId;

    @LogicalName("产品组代码")
    @Column(name = "product_group_cd", nullable = false, length = 32)
    private String productGroupCd;

    @LogicalName("产品代码")
    @Column(name = "product_cd", nullable = false, length = 32)
    private String productCd;

    @LogicalName("子产品代码")
    @Column(name = "product_sub_cd", nullable = false, length = 80)
    private String productSubCd;

    @LogicalName("业务类型")
    @Column(name = "business_type", nullable = true, length = 45)
    private String businessType;

    @Enumerated(EnumType.STRING)
    @LogicalName("贷款类型")
    @Column(name = "loan_type", nullable = true)
    private LoanType loanType;

    @LogicalName("贷款本金")
    @Column(name = "loan_prin", nullable = false, precision = 19, scale = 0)
    private BigDecimal loanPrin;

    @LogicalName("放款金额")
    @Column(name = "lending_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal lendingAmt;

    @LogicalName("提款金额")
    @Column(name = "withdraw_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal withdrawAmt;

    @Enumerated(EnumType.STRING)
    @LogicalName("还款方式")
    @Column(name = "repay_method", nullable = false)
    private RepayMethod repayMethod;

    @Enumerated(EnumType.STRING)
    @LogicalName("行动类型")
    @Column(name = "loan_action", nullable = false)
    private LoanAction loanAction;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("行动日期")
    @Column(name = "action_date", nullable = false)
    private Date actionDate;

    @LogicalName("手续费金额")
    @Column(name = "txn_fee_amt", nullable = false, precision = 19, scale = 0)
    private BigDecimal txnFeeAmt;

    @Enumerated(EnumType.STRING)
    @LogicalName("贷款登记状态")
    @Column(name = "loan_reg_status", nullable = false)
    private LoanRegStatus loanRegStatus;

    @LogicalName("附属信息")
    @Column(name = "attach_info", nullable = true, length = 4000)
    private String attachInfo;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("业务日期")
    @Column(name = "setup_date", nullable = false)
    private Date setupDate;

    @LogicalName("资金方")
    @Column(name = "bank", nullable = true, length = 45)
    private String bank;

    @LogicalName("资产")
    @Column(name = "asset_id", nullable = true, length = 45)
    private String assetId;

    @LogicalName("放款机构")
    @Column(name = "lend_fund_id", nullable = true, length = 45)
    private String lendFundId;

    @Enumerated(EnumType.STRING)
    @LogicalName("是否需要审核")
    @Column(name = "is_need_audit", nullable = false)
    private Indicator isNeedAudit;

    @LogicalName("审核人编号")
    @Column(name = "audit_user_id", nullable = true, length = 32)
    private String auditUserId;

    @LogicalName("审核人姓名")
    @Column(name = "audit_user_name", nullable = true, length = 64)
    private String auditUserName;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("审核时间")
    @Column(name = "audit_time", nullable = true)
    private Date auditTime;

    @Enumerated(EnumType.STRING)
    @LogicalName("审核结果")
    @Column(name = "audit_result", nullable = true)
    private AuditResult auditResult;

    @LogicalName("审核备注")
    @Column(name = "audit_memo", nullable = true, length = 400)
    private String auditMemo;

    @LogicalName("操作人编号")
    @Column(name = "opt_user_id", nullable = true, length = 32)
    private String optUserId;

    @LogicalName("操作人姓名")
    @Column(name = "opt_user_name", nullable = true, length = 64)
    private String optUserName;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("操作时间")
    @Column(name = "opt_time", nullable = true)
    private Date optTime;

    @LogicalName("操作原因")
    @Column(name = "opt_reason", nullable = true, length = 32)
    private String optReason;

    @LogicalName("操作备注")
    @Column(name = "opt_memo", nullable = true, length = 400)
    private String optMemo;

    @LogicalName("对客订单编号")
    @Column(name = "cus_order_no", nullable = true, length = 45)
    private String cusOrderNo;

    @LogicalName("借款卡ID")
    @Column(name = "bank_card_id", nullable = true, length = 50)
    private String bankCardId;

    @LogicalName("渠道")
    @Column(name = "channel", nullable = true, length = 20)
    private String channel;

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
     * <p>订单编号</p>
     */
    public String getOrderId() {
        return orderId;
    }

    /**
     * <p>订单编号</p>
     */
    public void setOrderId(String orderId) {
        this.orderId = orderId;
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
     * <p>业务类型</p>
     */
    public String getBusinessType() {
        return businessType;
    }

    /**
     * <p>业务类型</p>
     */
    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    /**
     * <p>贷款类型</p>
     */
    public LoanType getLoanType() {
        return loanType;
    }

    /**
     * <p>贷款类型</p>
     */
    public void setLoanType(LoanType loanType) {
        this.loanType = loanType;
    }

    /**
     * <p>贷款本金</p>
     */
    public BigDecimal getLoanPrin() {
        return loanPrin;
    }

    /**
     * <p>贷款本金</p>
     */
    public void setLoanPrin(BigDecimal loanPrin) {
        this.loanPrin = loanPrin;
    }

    /**
     * <p>放款金额</p>
     */
    public BigDecimal getLendingAmt() {
        return lendingAmt;
    }

    /**
     * <p>放款金额</p>
     */
    public void setLendingAmt(BigDecimal lendingAmt) {
        this.lendingAmt = lendingAmt;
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
     * <p>行动类型</p>
     */
    public LoanAction getLoanAction() {
        return loanAction;
    }

    /**
     * <p>行动类型</p>
     */
    public void setLoanAction(LoanAction loanAction) {
        this.loanAction = loanAction;
    }

    /**
     * <p>行动日期</p>
     */
    public Date getActionDate() {
        return actionDate;
    }

    /**
     * <p>行动日期</p>
     */
    public void setActionDate(Date actionDate) {
        this.actionDate = actionDate;
    }

    /**
     * <p>手续费金额</p>
     */
    public BigDecimal getTxnFeeAmt() {
        return txnFeeAmt;
    }

    /**
     * <p>手续费金额</p>
     */
    public void setTxnFeeAmt(BigDecimal txnFeeAmt) {
        this.txnFeeAmt = txnFeeAmt;
    }

    /**
     * <p>贷款登记状态</p>
     */
    public LoanRegStatus getLoanRegStatus() {
        return loanRegStatus;
    }

    /**
     * <p>贷款登记状态</p>
     */
    public void setLoanRegStatus(LoanRegStatus loanRegStatus) {
        this.loanRegStatus = loanRegStatus;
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
     * <p>业务日期</p>
     */
    public Date getSetupDate() {
        return setupDate;
    }

    /**
     * <p>业务日期</p>
     */
    public void setSetupDate(Date setupDate) {
        this.setupDate = setupDate;
    }

    /**
     * <p>资金方</p>
     */
    public String getBank() {
        return bank;
    }

    /**
     * <p>资金方</p>
     */
    public void setBank(String bank) {
        this.bank = bank;
    }

    /**
     * <p>资产</p>
     */
    public String getAssetId() {
        return assetId;
    }

    /**
     * <p>资产</p>
     */
    public void setAssetId(String assetId) {
        this.assetId = assetId;
    }

    /**
     * <p>放款机构</p>
     */
    public String getLendFundId() {
        return lendFundId;
    }

    /**
     * <p>放款机构</p>
     */
    public void setLendFundId(String lendFundId) {
        this.lendFundId = lendFundId;
    }

    /**
     * <p>是否需要审核</p>
     */
    public Indicator getIsNeedAudit() {
        return isNeedAudit;
    }

    /**
     * <p>是否需要审核</p>
     */
    public void setIsNeedAudit(Indicator isNeedAudit) {
        this.isNeedAudit = isNeedAudit;
    }

    /**
     * <p>审核人编号</p>
     */
    public String getAuditUserId() {
        return auditUserId;
    }

    /**
     * <p>审核人编号</p>
     */
    public void setAuditUserId(String auditUserId) {
        this.auditUserId = auditUserId;
    }

    /**
     * <p>审核人姓名</p>
     */
    public String getAuditUserName() {
        return auditUserName;
    }

    /**
     * <p>审核人姓名</p>
     */
    public void setAuditUserName(String auditUserName) {
        this.auditUserName = auditUserName;
    }

    /**
     * <p>审核时间</p>
     */
    public Date getAuditTime() {
        return auditTime;
    }

    /**
     * <p>审核时间</p>
     */
    public void setAuditTime(Date auditTime) {
        this.auditTime = auditTime;
    }

    /**
     * <p>审核结果</p>
     */
    public AuditResult getAuditResult() {
        return auditResult;
    }

    /**
     * <p>审核结果</p>
     */
    public void setAuditResult(AuditResult auditResult) {
        this.auditResult = auditResult;
    }

    /**
     * <p>审核备注</p>
     */
    public String getAuditMemo() {
        return auditMemo;
    }

    /**
     * <p>审核备注</p>
     */
    public void setAuditMemo(String auditMemo) {
        this.auditMemo = auditMemo;
    }

    /**
     * <p>操作人编号</p>
     */
    public String getOptUserId() {
        return optUserId;
    }

    /**
     * <p>操作人编号</p>
     */
    public void setOptUserId(String optUserId) {
        this.optUserId = optUserId;
    }

    /**
     * <p>操作人姓名</p>
     */
    public String getOptUserName() {
        return optUserName;
    }

    /**
     * <p>操作人姓名</p>
     */
    public void setOptUserName(String optUserName) {
        this.optUserName = optUserName;
    }

    /**
     * <p>操作时间</p>
     */
    public Date getOptTime() {
        return optTime;
    }

    /**
     * <p>操作时间</p>
     */
    public void setOptTime(Date optTime) {
        this.optTime = optTime;
    }

    /**
     * <p>操作原因</p>
     */
    public String getOptReason() {
        return optReason;
    }

    /**
     * <p>操作原因</p>
     */
    public void setOptReason(String optReason) {
        this.optReason = optReason;
    }

    /**
     * <p>操作备注</p>
     */
    public String getOptMemo() {
        return optMemo;
    }

    /**
     * <p>操作备注</p>
     */
    public void setOptMemo(String optMemo) {
        this.optMemo = optMemo;
    }

    /**
     * <p>对客订单编号</p>
     */
    public String getCusOrderNo() {
        return cusOrderNo;
    }

    /**
     * <p>对客订单编号</p>
     */
    public void setCusOrderNo(String cusOrderNo) {
        this.cusOrderNo = cusOrderNo;
    }

    /**
     * <p>借款卡ID</p>
     */
    public String getBankCardId() {
        return bankCardId;
    }

    /**
     * <p>借款卡ID</p>
     */
    public void setBankCardId(String bankCardId) {
        this.bankCardId = bankCardId;
    }

    /**
     * <p>渠道</p>
     */
    public String getChannel() {
        return channel;
    }

    /**
     * <p>渠道</p>
     */
    public void setChannel(String channel) {
        this.channel = channel;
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