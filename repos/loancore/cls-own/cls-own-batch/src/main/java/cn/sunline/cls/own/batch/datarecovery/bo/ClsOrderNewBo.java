package cn.sunline.cls.own.batch.datarecovery.bo;

import cn.sunline.common.annotation.LogicalName;
import javax.persistence.*;
import java.math.BigDecimal;

/**
 * @author kite-maven-plugin
 * 支付订单信息表
 */

public class ClsOrderNewBo {

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	@LogicalName("ID")
	@Column(name="id", nullable=false)
	private Long id;

	@LogicalName("机构编号")
	@Column(name="org", nullable=false, length=12)
	private String org;

	@LogicalName("订单编号")
	@Column(name="order_id", nullable=false, length=64)
	private String orderId;

	@LogicalName("客户编号")
	@Column(name="cust_id", nullable=false, length=36)
	private String custId;

	@LogicalName("客户唯一标识")
	@Column(name="uid", nullable=false, length=36)
	private String uid;

	@LogicalName("产品代码")
	@Column(name="product_cd", nullable=false, length=32)
	private String productCd;

	@LogicalName("借款账户编号")
	@Column(name="loan_acct_no", nullable=true, length=32)
	private String loanAcctNo;

	@LogicalName("借据编号")
	@Column(name="bill_no", nullable=true, length=45)
	private String billNo;

	@LogicalName("账期")
	@Column(name="stmt_no", nullable=true, length=6)
	private String stmtNo;

	@LogicalName("支付机构代码")
	@Column(name="pay_org_cd", nullable=true, length=20)
	private String payOrgCd;

	@LogicalName("支付通道")
	@Column(name="pay_channel", nullable=true, length=64)
	private String payChannel;

	@Enumerated(EnumType.STRING)
	@LogicalName("订单类型")
	@Column(name="order_type", nullable=false)
	private String orderType;

	@LogicalName("订单摘要")
	@Column(name="order_brief", nullable=true, length=40)
	private String orderBrief;

	@LogicalName("订单金额")
	@Column(name="order_amt", nullable=true, precision=19, scale=0)
	private BigDecimal orderAmt;

	@Enumerated(EnumType.STRING)
	@LogicalName("订单状态")
	@Column(name="order_status", nullable=false)
	private String orderStatus;

	@LogicalName("成交金额")
	@Column(name="deal_amt", nullable=false, precision=19, scale=0)
	private BigDecimal dealAmt;

	@Temporal(value=TemporalType.TIMESTAMP)
	@LogicalName("成交时间")
	@Column(name="deal_time", nullable=true)
	private String dealTime;

	@Temporal(value=TemporalType.DATE)
	@LogicalName("业务日期")
	@Column(name="setup_date", nullable=false)
	private String setupDate;

	@Temporal(value=TemporalType.DATE)
	@LogicalName("入账日期")
	@Column(name="post_date", nullable=true)
	private String postDate;

	@Enumerated(EnumType.STRING)
	@LogicalName("入账码")
	@Column(name="posting_flag", nullable=false)
	private String postingFlag;

	@LogicalName("返回码")
	@Column(name="resp_code", nullable=true, length=12)
	private String respCode;

	@LogicalName("返回备注")
	@Column(name="resp_memo", nullable=true, length=512)
	private String respMemo;

	@LogicalName("外部返回码")
	@Column(name="ex_resp_code", nullable=true, length=12)
	private String exRespCode;

	@LogicalName("外部返回备注")
	@Column(name="ex_resp_memo", nullable=true, length=512)
	private String exRespMemo;

	@Temporal(value=TemporalType.TIMESTAMP)
	@LogicalName("发送时间")
	@Column(name="send_time", nullable=true)
	private String sendTime;

	@Temporal(value=TemporalType.TIMESTAMP)
	@LogicalName("返回时间")
	@Column(name="resp_time", nullable=true)
	private String respTime;

	@Temporal(value=TemporalType.DATE)
	@LogicalName("对账日期")
	@Column(name="clear_date", nullable=true)
	private String clearDate;

	@Enumerated(EnumType.STRING)
	@LogicalName("对账状态")
	@Column(name="clear_status", nullable=false)
	private String clearStatus;

	@LogicalName("对账备注")
	@Column(name="clear_memo", nullable=true, length=255)
	private String clearMemo;

	@Enumerated(EnumType.STRING)
	@LogicalName("联机标识")
	@Column(name="is_online", nullable=false)
	private String isOnline;

	@Enumerated(EnumType.STRING)
	@LogicalName("支付指令类型")
	@Column(name="instr_type", nullable=true)
	private String instrType;

	@Enumerated(EnumType.STRING)
	@LogicalName("付款标志")
	@Column(name="pay_flag", nullable=true)
	private String payFlag;

	@LogicalName("终端类型")
	@Column(name="terminal_type", nullable=true, length=32)
	private String terminalType;

	@LogicalName("外部系统")
	@Column(name="ex_system", nullable=true, length=20)
	private String exSystem;

	@LogicalName("原订单编号")
	@Column(name="orig_order_id", nullable=true, length=64)
	private String origOrderId;

	@LogicalName("优惠券信息")
	@Column(name="coup_info", nullable=true, length=1000)
	private String coupInfo;

	@Lob
	@LogicalName("还款信息")
	@Column(name="repay_info", nullable=true, length=0)
	private String repayInfo;

	@LogicalName("外部业务订单号")
	@Column(name="ext_biz_order_id", nullable=true, length=64)
	private String extBizOrderId;

	@LogicalName("外部订单类型")
	@Column(name="ext_order_type", nullable=true, length=20)
	private String extOrderType;

	@LogicalName("贷款期数")
	@Column(name="loan_term", nullable=true)
	private Integer loanTerm;

	@LogicalName("业务类型")
	@Column(name="business_type", nullable=true, length=45)
	private String businessType;

	@LogicalName("担保费")
	@Column(name="guarantee_fee", nullable=true, precision=19, scale=0)
	private BigDecimal guaranteeFee;

	@LogicalName("扣款工单类型")
	@Column(name="work_order_type", nullable=true, length=20)
	private String workOrderType;

	@Lob
	@LogicalName("锁期供详情")
	@Column(name="lock_term_details", nullable=true, length=0)
	private String lockTermDetails;

	@LogicalName("渠道")
	@Column(name="channel", nullable=true, length=20)
	private String channel;

	@Temporal(value=TemporalType.TIMESTAMP)
	@LogicalName("创建时间")
	@Column(name="created_at", nullable=false)
	private String createdAt;

	@LogicalName("创建人")
	@Column(name="created_by", nullable=false, length=32)
	private String createdBy;

	@Temporal(value=TemporalType.TIMESTAMP)
	@LogicalName("更新时间")
	@Column(name="updated_at", nullable=false)
	private String updatedAt;

	@LogicalName("更新人")
	@Column(name="updated_by", nullable=false, length=32)
	private String updatedBy;

	@LogicalName("乐观锁版本号")
	@Column(name="jpa_version", nullable=false)
	@Version
	private Integer jpaVersion;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getOrg() {
		return org;
	}

	public void setOrg(String org) {
		this.org = org;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getProductCd() {
		return productCd;
	}

	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}

	public String getLoanAcctNo() {
		return loanAcctNo;
	}

	public void setLoanAcctNo(String loanAcctNo) {
		this.loanAcctNo = loanAcctNo;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public String getStmtNo() {
		return stmtNo;
	}

	public void setStmtNo(String stmtNo) {
		this.stmtNo = stmtNo;
	}

	public String getPayOrgCd() {
		return payOrgCd;
	}

	public void setPayOrgCd(String payOrgCd) {
		this.payOrgCd = payOrgCd;
	}

	public String getPayChannel() {
		return payChannel;
	}

	public void setPayChannel(String payChannel) {
		this.payChannel = payChannel;
	}

	public String getOrderType() {
		return orderType;
	}

	public void setOrderType(String orderType) {
		this.orderType = orderType;
	}

	public String getOrderBrief() {
		return orderBrief;
	}

	public void setOrderBrief(String orderBrief) {
		this.orderBrief = orderBrief;
	}

	public BigDecimal getOrderAmt() {
		return orderAmt;
	}

	public void setOrderAmt(BigDecimal orderAmt) {
		this.orderAmt = orderAmt;
	}

	public String getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(String orderStatus) {
		this.orderStatus = orderStatus;
	}

	public BigDecimal getDealAmt() {
		return dealAmt;
	}

	public void setDealAmt(BigDecimal dealAmt) {
		this.dealAmt = dealAmt;
	}

	public String getDealTime() {
		return dealTime;
	}

	public void setDealTime(String dealTime) {
		this.dealTime = dealTime;
	}

	public String getSetupDate() {
		return setupDate;
	}

	public void setSetupDate(String setupDate) {
		this.setupDate = setupDate;
	}

	public String getPostDate() {
		return postDate;
	}

	public void setPostDate(String postDate) {
		this.postDate = postDate;
	}

	public String getPostingFlag() {
		return postingFlag;
	}

	public void setPostingFlag(String postingFlag) {
		this.postingFlag = postingFlag;
	}

	public String getRespCode() {
		return respCode;
	}

	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}

	public String getRespMemo() {
		return respMemo;
	}

	public void setRespMemo(String respMemo) {
		this.respMemo = respMemo;
	}

	public String getExRespCode() {
		return exRespCode;
	}

	public void setExRespCode(String exRespCode) {
		this.exRespCode = exRespCode;
	}

	public String getExRespMemo() {
		return exRespMemo;
	}

	public void setExRespMemo(String exRespMemo) {
		this.exRespMemo = exRespMemo;
	}

	public String getSendTime() {
		return sendTime;
	}

	public void setSendTime(String sendTime) {
		this.sendTime = sendTime;
	}

	public String getRespTime() {
		return respTime;
	}

	public void setRespTime(String respTime) {
		this.respTime = respTime;
	}

	public String getClearDate() {
		return clearDate;
	}

	public void setClearDate(String clearDate) {
		this.clearDate = clearDate;
	}

	public String getClearStatus() {
		return clearStatus;
	}

	public void setClearStatus(String clearStatus) {
		this.clearStatus = clearStatus;
	}

	public String getClearMemo() {
		return clearMemo;
	}

	public void setClearMemo(String clearMemo) {
		this.clearMemo = clearMemo;
	}

	public String getIsOnline() {
		return isOnline;
	}

	public void setIsOnline(String isOnline) {
		this.isOnline = isOnline;
	}

	public String getInstrType() {
		return instrType;
	}

	public void setInstrType(String instrType) {
		this.instrType = instrType;
	}

	public String getPayFlag() {
		return payFlag;
	}

	public void setPayFlag(String payFlag) {
		this.payFlag = payFlag;
	}

	public String getTerminalType() {
		return terminalType;
	}

	public void setTerminalType(String terminalType) {
		this.terminalType = terminalType;
	}

	public String getExSystem() {
		return exSystem;
	}

	public void setExSystem(String exSystem) {
		this.exSystem = exSystem;
	}

	public String getOrigOrderId() {
		return origOrderId;
	}

	public void setOrigOrderId(String origOrderId) {
		this.origOrderId = origOrderId;
	}

	public String getCoupInfo() {
		return coupInfo;
	}

	public void setCoupInfo(String coupInfo) {
		this.coupInfo = coupInfo;
	}

	public String getRepayInfo() {
		return repayInfo;
	}

	public void setRepayInfo(String repayInfo) {
		this.repayInfo = repayInfo;
	}

	public String getExtBizOrderId() {
		return extBizOrderId;
	}

	public void setExtBizOrderId(String extBizOrderId) {
		this.extBizOrderId = extBizOrderId;
	}

	public String getExtOrderType() {
		return extOrderType;
	}

	public void setExtOrderType(String extOrderType) {
		this.extOrderType = extOrderType;
	}

	public Integer getLoanTerm() {
		return loanTerm;
	}

	public void setLoanTerm(Integer loanTerm) {
		this.loanTerm = loanTerm;
	}

	public String getBusinessType() {
		return businessType;
	}

	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}

	public BigDecimal getGuaranteeFee() {
		return guaranteeFee;
	}

	public void setGuaranteeFee(BigDecimal guaranteeFee) {
		this.guaranteeFee = guaranteeFee;
	}

	public String getWorkOrderType() {
		return workOrderType;
	}

	public void setWorkOrderType(String workOrderType) {
		this.workOrderType = workOrderType;
	}

	public String getLockTermDetails() {
		return lockTermDetails;
	}

	public void setLockTermDetails(String lockTermDetails) {
		this.lockTermDetails = lockTermDetails;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public String getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(String createdAt) {
		this.createdAt = createdAt;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public String getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(String updatedAt) {
		this.updatedAt = updatedAt;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public Integer getJpaVersion() {
		return jpaVersion;
	}

	public void setJpaVersion(Integer jpaVersion) {
		this.jpaVersion = jpaVersion;
	}
}