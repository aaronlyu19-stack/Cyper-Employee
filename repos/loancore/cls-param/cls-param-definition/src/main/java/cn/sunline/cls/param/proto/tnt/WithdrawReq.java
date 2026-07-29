package cn.sunline.cls.param.proto.tnt;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 提货提款请求域</p>
 * 
 * @author yuyang
 */
public class WithdrawReq  extends ReqInfo implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 外部业务订单号
	 */
	@NotNull(message="外部业务订单号[exBizOrderId]不能为空")
	private String exBizOrderId;
	
	/**
	 * 外部商户交易流水号
	 */
	@NotNull(message="外部商户交易流水号[exMerTxnSeq]不能为空")
	private String exMerTxnSeq;
	
	/**
	 * 外部系统
	 */
	@NotNull(message="外部系统[exSystem]不能为空")
	private String exSystem;
	
	/**
	 * 还款方式
	 */
	@PropertyInfo(name="还款方式", length=2)
	@NotNull(message="还款方式[repayMethod]不能为空")
	private RepayMethod repayMethod;
	
	/**
	 * 贷款期数
	 */
	@NotNull(message="贷款期数[loanTerm]不能为空")
	private Integer loanTerm;
	
	/**
	 * 放款金额
	 */
	@NotNull(message="放款金额[withdrawAmt]不能为空")
	@DecimalMin(value="0", inclusive=false, message="放款金额[withdrawAmt]必须大于0")
	@Digits(integer=15, fraction=2)
	private BigDecimal withdrawAmt;
	
	/**
	 * 标签
	 */
	private String tag;
	
	/**
	 * 一次性还本付息时 上送周期数值
	 */
	private Integer cycleInterval;
	
	/**
	 * 终端
	 */
	private String terminalType;
	
	/**
	 * 资金计划代码
	 */
	private String fundPlanCd;
	/**
	 * 资金合作方代码
	 */
	private String fundPartnerCd;
	/**
	 * 商户计划代码
	 */
	private String merPlanCd;
	/**
	 * 合作商户代码
	 */
	private String merPartnerCd;
	/**
	 * 合作子商户代码
	 */
	private String merSubCd;
	/**
	 * 申请人ID
	 */
	private String applyUserId;
	/**
	 * 申请人姓名
	 */
	private String applyUserName;
	/**
	 * 申请备注
	 */
	private String applyMemo;
	
	
	public String getExBizOrderId() {
		return exBizOrderId;
	}
	public void setExBizOrderId(String exBizOrderId) {
		this.exBizOrderId = exBizOrderId;
	}
	public String getExMerTxnSeq() {
		return exMerTxnSeq;
	}
	public void setExMerTxnSeq(String exMerTxnSeq) {
		this.exMerTxnSeq = exMerTxnSeq;
	}
	public Integer getLoanTerm() {
		return loanTerm;
	}
	public void setLoanTerm(Integer loanTerm) {
		this.loanTerm = loanTerm;
	}
	public BigDecimal getWithdrawAmt() {
		return withdrawAmt;
	}
	public void setWithdrawAmt(BigDecimal withdrawAmt) {
		this.withdrawAmt = withdrawAmt;
	}
	public String getTag() {
		return tag;
	}
	public void setTag(String tag) {
		this.tag = tag;
	}
	public String getFundPlanCd() {
		return fundPlanCd;
	}
	public void setFundPlanCd(String fundPlanCd) {
		this.fundPlanCd = fundPlanCd;
	}
	public String getFundPartnerCd() {
		return fundPartnerCd;
	}
	public void setFundPartnerCd(String fundPartnerCd) {
		this.fundPartnerCd = fundPartnerCd;
	}
	public String getMerPlanCd() {
		return merPlanCd;
	}
	public void setMerPlanCd(String merPlanCd) {
		this.merPlanCd = merPlanCd;
	}
	public String getMerPartnerCd() {
		return merPartnerCd;
	}
	public void setMerPartnerCd(String merPartnerCd) {
		this.merPartnerCd = merPartnerCd;
	}
	public String getMerSubCd() {
		return merSubCd;
	}
	public void setMerSubCd(String merSubCd) {
		this.merSubCd = merSubCd;
	}
	public String getApplyUserId() {
		return applyUserId;
	}
	public void setApplyUserId(String applyUserId) {
		this.applyUserId = applyUserId;
	}
	public String getApplyUserName() {
		return applyUserName;
	}
	public void setApplyUserName(String applyUserName) {
		this.applyUserName = applyUserName;
	}
	public String getApplyMemo() {
		return applyMemo;
	}
	public void setApplyMemo(String applyMemo) {
		this.applyMemo = applyMemo;
	}
	public String getExSystem() {
		return exSystem;
	}
	public void setExSystem(String exSystem) {
		this.exSystem = exSystem;
	}
	public Integer getCycleInterval() {
		return cycleInterval;
	}
	public void setCycleInterval(Integer cycleInterval) {
		this.cycleInterval = cycleInterval;
	}
	public RepayMethod getRepayMethod() {
		return repayMethod;
	}
	public void setRepayMethod(RepayMethod repayMethod) {
		this.repayMethod = repayMethod;
	}
	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
	}
	public String getTerminalType() {
		return terminalType;
	}
	public void setTerminalType(String terminalType) {
		this.terminalType = terminalType;
	}
}
