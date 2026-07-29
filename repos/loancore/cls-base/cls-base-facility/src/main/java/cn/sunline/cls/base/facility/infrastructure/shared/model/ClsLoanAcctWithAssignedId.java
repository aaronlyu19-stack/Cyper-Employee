package cn.sunline.cls.base.facility.infrastructure.shared.model;

import cn.sunline.cls.param.enums.ConfirmResult;
import cn.sunline.cls.param.enums.WithdrawType;
import cn.sunline.common.enums.Indicator;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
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
 * 借款账户表
 */
@SuppressWarnings("serial")
@Entity
@LogicalName("借款账户表")
@DynamicInsert(true)
@DynamicUpdate(true)
@Table(name = "cls_loan_acct", uniqueConstraints = {@UniqueConstraint(columnNames = {"loan_acct_no"})})
public class ClsLoanAcctWithAssignedId implements Serializable {

    @Id
    @LogicalName("ID")
    @Column(name = "id", nullable = false)
    private Long id;

    @LogicalName("客户唯一标识")
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;

    @LogicalName("机构编号")
    @Column(name = "org", nullable = true, length = 12)
    private String org;

    @LogicalName("客户编号")
    @Column(name = "cust_id", nullable = false, length = 36)
    private String custId;

    @LogicalName("借款账户编号")
    @Column(name = "loan_acct_no", nullable = false, length = 32)
    private String loanAcctNo;

    @LogicalName("产品组代码")
    @Column(name = "product_group_cd", nullable = false, length = 32)
    private String productGroupCd;

    @LogicalName("产品组类型")
    @Column(name = "product_group_type", nullable = false, length = 1)
    private String productGroupType;

    @Enumerated(EnumType.STRING)
    @LogicalName("用信类型")
    @Column(name = "withdraw_type", nullable = true)
    private WithdrawType withdrawType;

    @LogicalName("合同本金")
    @Column(name = "contr_prin", nullable = false, precision = 19, scale = 0)
    private BigDecimal contrPrin;

    @LogicalName("锁定码")
    @Column(name = "block_code", nullable = true, length = 27)
    private String blockCode;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("业务日期")
    @Column(name = "setup_date", nullable = false)
    private Date setupDate;

    @LogicalName("账单日")
    @Column(name = "stmt_day", nullable = true)
    private Integer stmtDay;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("下个账单日期")
    @Column(name = "next_stmt_date", nullable = true)
    private Date nextStmtDate;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("上个账单日期")
    @Column(name = "last_stmt_date", nullable = true)
    private Date lastStmtDate;

    @LogicalName("申请单编号")
    @Column(name = "apply_no", nullable = true, length = 64)
    private String applyNo;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("申请日期")
    @Column(name = "apply_date", nullable = false)
    private Date applyDate;

    @LogicalName("贷款用途")
    @Column(name = "purpose", nullable = true, length = 8)
    private String purpose;

    @Temporal(value = TemporalType.DATE)
    @LogicalName("用途确认日期")
    @Column(name = "purpose_confirm_date", nullable = true)
    private Date purposeConfirmDate;

    @Enumerated(EnumType.STRING)
    @LogicalName("用途确认结果")
    @Column(name = "purpose_confirm_result", nullable = true)
    private ConfirmResult purposeConfirmResult;

    @LogicalName("用途确认备注")
    @Column(name = "purpose_confirm_memo", nullable = true, length = 256)
    private String purposeConfirmMemo;

    @LogicalName("分支机构")
    @Column(name = "owning_branch", nullable = true, length = 16)
    private String owningBranch;

    @LogicalName("分支机构名称")
    @Column(name = "owning_branch_name", nullable = true, length = 64)
    private String owningBranchName;

    @LogicalName("分支机构路径")
    @Column(name = "owning_branch_path", nullable = true, length = 128)
    private String owningBranchPath;

    @Enumerated(EnumType.STRING)
    @LogicalName("是否有效")
    @Column(name = "is_valid", nullable = false)
    private Indicator isValid;

    @LogicalName("客源合作渠道号")
    @Column(name = "cust_source", nullable = true, length = 32)
    private String custSource;

    @LogicalName("担保单据号")
    @Column(name = "guar_no", nullable = true, length = 32)
    private String guarNo;

    @LogicalName("外部合同号")
    @Column(name = "ex_contr_no", nullable = true, length = 64)
    private String exContrNo;

    @LogicalName("外部申请单编号")
    @Column(name = "ex_apply_no", nullable = true, length = 64)
    private String exApplyNo;

    @LogicalName("还款日")
    @Column(name = "pmt_day", nullable = true)
    private Integer pmtDay;

    @LogicalName("渠道")
    @Column(name = "channel", nullable = true, length = 20)
    private String channel;

    @LogicalName("默认分期期数")
    @Column(name = "default_term", nullable = true)
    private Integer defaultTerm;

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
     * <p>产品组类型</p>
     */
    public String getProductGroupType() {
        return productGroupType;
    }

    /**
     * <p>产品组类型</p>
     */
    public void setProductGroupType(String productGroupType) {
        this.productGroupType = productGroupType;
    }

    /**
     * <p>用信类型</p>
     */
    public WithdrawType getWithdrawType() {
        return withdrawType;
    }

    /**
     * <p>用信类型</p>
     */
    public void setWithdrawType(WithdrawType withdrawType) {
        this.withdrawType = withdrawType;
    }

    /**
     * <p>合同本金</p>
     */
    public BigDecimal getContrPrin() {
        return contrPrin;
    }

    /**
     * <p>合同本金</p>
     */
    public void setContrPrin(BigDecimal contrPrin) {
        this.contrPrin = contrPrin;
    }

    /**
     * <p>锁定码</p>
     */
    public String getBlockCode() {
        return blockCode;
    }

    /**
     * <p>锁定码</p>
     */
    public void setBlockCode(String blockCode) {
        this.blockCode = blockCode;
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
     * <p>账单日</p>
     */
    public Integer getStmtDay() {
        return stmtDay;
    }

    /**
     * <p>账单日</p>
     */
    public void setStmtDay(Integer stmtDay) {
        this.stmtDay = stmtDay;
    }

    /**
     * <p>下个账单日期</p>
     */
    public Date getNextStmtDate() {
        return nextStmtDate;
    }

    /**
     * <p>下个账单日期</p>
     */
    public void setNextStmtDate(Date nextStmtDate) {
        this.nextStmtDate = nextStmtDate;
    }

    /**
     * <p>上个账单日期</p>
     * <p>上个账单日</p>
     */
    public Date getLastStmtDate() {
        return lastStmtDate;
    }

    /**
     * <p>上个账单日期</p>
     * <p>上个账单日</p>
     */
    public void setLastStmtDate(Date lastStmtDate) {
        this.lastStmtDate = lastStmtDate;
    }

    /**
     * <p>申请单编号</p>
     */
    public String getApplyNo() {
        return applyNo;
    }

    /**
     * <p>申请单编号</p>
     */
    public void setApplyNo(String applyNo) {
        this.applyNo = applyNo;
    }

    /**
     * <p>申请日期</p>
     */
    public Date getApplyDate() {
        return applyDate;
    }

    /**
     * <p>申请日期</p>
     */
    public void setApplyDate(Date applyDate) {
        this.applyDate = applyDate;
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
     * <p>用途确认日期</p>
     */
    public Date getPurposeConfirmDate() {
        return purposeConfirmDate;
    }

    /**
     * <p>用途确认日期</p>
     */
    public void setPurposeConfirmDate(Date purposeConfirmDate) {
        this.purposeConfirmDate = purposeConfirmDate;
    }

    /**
     * <p>用途确认结果</p>
     */
    public ConfirmResult getPurposeConfirmResult() {
        return purposeConfirmResult;
    }

    /**
     * <p>用途确认结果</p>
     */
    public void setPurposeConfirmResult(ConfirmResult purposeConfirmResult) {
        this.purposeConfirmResult = purposeConfirmResult;
    }

    /**
     * <p>用途确认备注</p>
     */
    public String getPurposeConfirmMemo() {
        return purposeConfirmMemo;
    }

    /**
     * <p>用途确认备注</p>
     */
    public void setPurposeConfirmMemo(String purposeConfirmMemo) {
        this.purposeConfirmMemo = purposeConfirmMemo;
    }

    /**
     * <p>分支机构</p>
     */
    public String getOwningBranch() {
        return owningBranch;
    }

    /**
     * <p>分支机构</p>
     */
    public void setOwningBranch(String owningBranch) {
        this.owningBranch = owningBranch;
    }

    /**
     * <p>分支机构名称</p>
     */
    public String getOwningBranchName() {
        return owningBranchName;
    }

    /**
     * <p>分支机构名称</p>
     */
    public void setOwningBranchName(String owningBranchName) {
        this.owningBranchName = owningBranchName;
    }

    /**
     * <p>分支机构路径</p>
     */
    public String getOwningBranchPath() {
        return owningBranchPath;
    }

    /**
     * <p>分支机构路径</p>
     */
    public void setOwningBranchPath(String owningBranchPath) {
        this.owningBranchPath = owningBranchPath;
    }

    /**
     * <p>是否有效</p>
     */
    public Indicator getIsValid() {
        return isValid;
    }

    /**
     * <p>是否有效</p>
     */
    public void setIsValid(Indicator isValid) {
        this.isValid = isValid;
    }

    /**
     * <p>客源合作渠道号</p>
     */
    public String getCustSource() {
        return custSource;
    }

    /**
     * <p>客源合作渠道号</p>
     */
    public void setCustSource(String custSource) {
        this.custSource = custSource;
    }

    /**
     * <p>担保单据号</p>
     */
    public String getGuarNo() {
        return guarNo;
    }

    /**
     * <p>担保单据号</p>
     */
    public void setGuarNo(String guarNo) {
        this.guarNo = guarNo;
    }

    /**
     * <p>外部合同号</p>
     */
    public String getExContrNo() {
        return exContrNo;
    }

    /**
     * <p>外部合同号</p>
     */
    public void setExContrNo(String exContrNo) {
        this.exContrNo = exContrNo;
    }

    /**
     * <p>外部申请单编号</p>
     */
    public String getExApplyNo() {
        return exApplyNo;
    }

    /**
     * <p>外部申请单编号</p>
     */
    public void setExApplyNo(String exApplyNo) {
        this.exApplyNo = exApplyNo;
    }

    /**
     * <p>还款日</p>
     */
    public Integer getPmtDay() {
        return pmtDay;
    }

    /**
     * <p>还款日</p>
     */
    public void setPmtDay(Integer pmtDay) {
        this.pmtDay = pmtDay;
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
     * <p>默认分期期数</p>
     */
    public Integer getDefaultTerm() {
        return defaultTerm;
    }

    /**
     * <p>默认分期期数</p>
     */
    public void setDefaultTerm(Integer defaultTerm) {
        this.defaultTerm = defaultTerm;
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