package cn.sunline.cls.own.surface.api.loanInq.protocol.item;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import cn.sunline.common.enums.Indicator;

/**
 * 当前期供查询返回类
 * @author 侯华兵 
 *
 */
public class ClsCurrentCupplyResp implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 9018502802950789291L;
	//期数id
	private String termId;
	//期数
	private String term;
	//说明
	private String desc;
	//到期还款日
	private Date dueDate;
	//逾期天数
	private Integer daysOverDue;
	//本金
	private BigDecimal principal;
	//利息
	private BigDecimal interest;
	//罚息
	private BigDecimal pendInt;
	//罚金
	private BigDecimal mulctFee;
	//滞纳金
	private BigDecimal lateFee;
	//贷款服务费
	private BigDecimal loanSerFee;
	//分期服务费
	private BigDecimal termServFee;
	//担保费
	private BigDecimal GuaranteeFee;
	//手续费
	private BigDecimal txnFee;
	//列名
	private List<String> columnName;
	//其他费用
	private List<BigDecimal> otherFee;
	//小计
	private BigDecimal subTotal;
	//状态
	private String status;
	//是否展示贷款服务费
	private Indicator isShowLoanSerFee;
	//是否展示分期服务费
	private Indicator isShowTermSerFee;
	//是否展示担保费
	private Indicator isShowFlexSerFee;
	public String getTermId() {
		return termId;
	}
	public void setTermId(String termId) {
		this.termId = termId;
	}
	public String getTerm() {
		return term;
	}
	public void setTerm(String term) {
		this.term = term;
	}
	public String getDesc() {
		return desc;
	}
	public void setDesc(String desc) {
		this.desc = desc;
	}
	public Date getDueDate() {
		return dueDate;
	}
	public void setDueDate(Date dueDate) {
		this.dueDate = dueDate;
	}
	public Integer getDaysOverDue() {
		return daysOverDue;
	}
	public void setDaysOverDue(Integer daysOverDue) {
		this.daysOverDue = daysOverDue;
	}
	public BigDecimal getPrincipal() {
		return principal;
	}
	public void setPrincipal(BigDecimal principal) {
		this.principal = principal;
	}
	public BigDecimal getInterest() {
		return interest;
	}
	public void setInterest(BigDecimal interest) {
		this.interest = interest;
	}
	public BigDecimal getPendInt() {
		return pendInt;
	}
	public void setPendInt(BigDecimal pendInt) {
		this.pendInt = pendInt;
	}

	public BigDecimal getLateFee() {
		return lateFee;
	}
	public void setLateFee(BigDecimal lateFee) {
		this.lateFee = lateFee;
	}
	public BigDecimal getLoanSerFee() {
		return loanSerFee;
	}
	public void setLoanSerFee(BigDecimal loanSerFee) {
		this.loanSerFee = loanSerFee;
	}
	
	public BigDecimal getTermServFee() {
		return termServFee;
	}
	public void setTermServFee(BigDecimal termServFee) {
		this.termServFee = termServFee;
	}
	public BigDecimal getMulctFee() {
		return mulctFee;
	}
	public void setMulctFee(BigDecimal mulctFee) {
		this.mulctFee = mulctFee;
	}
	public BigDecimal getGuaranteeFee() {
		return GuaranteeFee;
	}
	public void setGuaranteeFee(BigDecimal GuaranteeFee) {
		this.GuaranteeFee = GuaranteeFee;
	}
	public BigDecimal getTxnFee() {
		return txnFee;
	}
	public void setTxnFee(BigDecimal txnFee) {
		this.txnFee = txnFee;
	}
	public List<BigDecimal> getOtherFee() {
		return otherFee;
	}
	public void setOtherFee(List<BigDecimal> otherFee) {
		this.otherFee = otherFee;
	}
	public BigDecimal getSubTotal() {
		return subTotal;
	}
	public void setSubTotal(BigDecimal subTotal) {
		this.subTotal = subTotal;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public List<String> getColumnName() {
		return columnName;
	}
	public void setColumnName(List<String> columnName) {
		this.columnName = columnName;
	}
	public Indicator getIsShowLoanSerFee() {
		return isShowLoanSerFee;
	}
	public void setIsShowLoanSerFee(Indicator isShowLoanSerFee) {
		this.isShowLoanSerFee = isShowLoanSerFee;
	}
	public Indicator getIsShowTermSerFee() {
		return isShowTermSerFee;
	}
	public void setIsShowTermSerFee(Indicator isShowTermSerFee) {
		this.isShowTermSerFee = isShowTermSerFee;
	}
	public Indicator getIsShowFlexSerFee() {
		return isShowFlexSerFee;
	}
	public void setIsShowFlexSerFee(Indicator isShowFlexSerFee) {
		this.isShowFlexSerFee = isShowFlexSerFee;
	}
	/**
	 * 小计
	 * @return
	 */
	public BigDecimal CalculationSubTotal() {
		BigDecimal bb = BigDecimal.ZERO; 
		bb = bb.add(principal)
				.add(interest)
				.add(pendInt)
				.add(mulctFee)
				.add(lateFee)
				.add(loanSerFee)
				.add(termServFee)
				.add(GuaranteeFee)
				.add(txnFee);
		for(BigDecimal a:otherFee){
			bb = bb.add(a);
		}
		return bb;
	}
	
}
