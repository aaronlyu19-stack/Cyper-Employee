/**
 * 
 */
package cn.sunline.cls.base.facility.trial;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/** 
 * 提前结清试算结构体
 * 
 * @author Lisy
 * @date 2017年3月31日
 * @version 1.0 
 */
public class LoanSettleTrialItem {
	/**
	 * 总结清金额
	 */
	private BigDecimal totSettAmt;
	/**
	 * 已到期本金
	 */
	private BigDecimal pastPrin;
	/**
	 * 未到期本金
	 */
	private BigDecimal unStmtPrin;
	/**
	 * 已到期利息=已到期利息+利息累计
	 */
	private BigDecimal pastInt;
	/**
	 * 当期利息=+截止到当天的利息
	 */
	private BigDecimal currTermInt;
	/**
	 * 总罚息=已到期罚息+罚息累计+挪用罚息
	 */
	private BigDecimal penalty;
	/**
	 * 总罚金=已出罚金
	 */
	private BigDecimal mulct;
	/**
	 * 总滞纳金=已出滞纳金
	 */
	private BigDecimal lateFee;
	/**
	 * 总复利=已到期复利+复利累计
	 */
	private BigDecimal compound;
	/**
	 * 已到期灵活服务费
	 */
	private BigDecimal pastGuaranteeFee;
	/**
	 * 当期灵活服务费
	 */
	private BigDecimal currGuaranteeFee;
	/**
	 * 已到期分期服务费
	 */
	private BigDecimal pastTermServFee;
	/**
	 * 当期分期服务费
	 */
	private BigDecimal currTermServFee;
	/**
	 * 已到期贷款服务费
	 */
	private BigDecimal pastLoanServFee;
	/**
	 * 当期贷款服务费
	 */
	private BigDecimal currLoanServFee;
	/**
	 * 自定义费用=已到期自定义费用
	 * key-FeeCd,value-金额
	 */
	private Map<String,BigDecimal> pastCustomFeeMap;
	/**
	 * 自定义费用=当期自定义费用
	 * key-FeeCd,value-金额
	 */
	private Map<String,BigDecimal> currCustomFeeMap;
	/**
	 * 自定义费累计=pastCustomFeeMap+currCustomFeeMap
	 */
	private BigDecimal currCustomFee;

	/**
	 * 已到期手续费
	 */
	private BigDecimal pastTxnFee;
	/**
	 * 结清手续费
	 */
	private BigDecimal currTxnFee;
	/**
	 * 溢缴款
	 */
	private BigDecimal depositBal;
	/**
	 * 灵活还款包节省手续费
	 * 如果包含结清服务，则不收取结清手续费
	 */
	private BigDecimal felxReduceAmt;
	/**
	 * 是否账单日
	 */
	private Boolean isStmtDate;
	/**
	 * 所在期数
	 */
	private Integer termNo;
	/**
	 * 是否全额代偿
	 */
	private Boolean isPreCompen;
	
	public BigDecimal getCurrCustomFee() {return currCustomFee;}
	public void setCurrCustomFee(BigDecimal currCustomFee) {this.currCustomFee = currCustomFee; }
	public BigDecimal getPastPrin() {
		return pastPrin;
	}
	public BigDecimal getUnStmtPrin() {
		return unStmtPrin;
	}
	public BigDecimal getPastInt() {
		return pastInt;
	}
	public BigDecimal getCurrTermInt() {
		return currTermInt;
	}
	public void setPastPrin(BigDecimal pastPrin) {
		this.pastPrin = pastPrin;
	}
	public void setUnStmtPrin(BigDecimal unStmtPrin) {
		this.unStmtPrin = unStmtPrin;
	}
	public void setPastInt(BigDecimal pastInt) {
		this.pastInt = pastInt;
	}
	public BigDecimal getPenalty() {
		return penalty;
	}
	public BigDecimal getMulct() {
		return mulct;
	}
	public BigDecimal getLateFee() {
		return lateFee;
	}
	public BigDecimal getCompound() {
		return compound;
	}
	public void setPenalty(BigDecimal penalty) {
		this.penalty = penalty;
	}
	public void setMulct(BigDecimal mulct) {
		this.mulct = mulct;
	}
	public void setLateFee(BigDecimal lateFee) {
		this.lateFee = lateFee;
	}
	public void setCompound(BigDecimal compound) {
		this.compound = compound;
	}
	public BigDecimal getPastGuaranteeFee() {
		return pastGuaranteeFee;
	}
	public BigDecimal getCurrGuaranteeFee() {
		return currGuaranteeFee;
	}
	public BigDecimal getPastTermServFee() {
		return pastTermServFee;
	}
	public BigDecimal getCurrTermServFee() {
		return currTermServFee;
	}
	public BigDecimal getPastLoanServFee() {
		return pastLoanServFee;
	}
	public BigDecimal getCurrLoanServFee() {
		return currLoanServFee;
	}
	public Map<String, BigDecimal> getPastCustomFeeMap() {
		return pastCustomFeeMap;
	}
	public Map<String, BigDecimal> getCurrCustomFeeMap() {
		return currCustomFeeMap;
	}
	public BigDecimal getPastTxnFee() {
		return pastTxnFee;
	}
	public void setCurrTermInt(BigDecimal currTermInt) {
		this.currTermInt = currTermInt;
	}
	public void setPastGuaranteeFee(BigDecimal pastGuaranteeFee) {
		this.pastGuaranteeFee = pastGuaranteeFee;
	}
	public void setCurrGuaranteeFee(BigDecimal currGuaranteeFee) {
		this.currGuaranteeFee = currGuaranteeFee;
	}
	public void setPastTermServFee(BigDecimal pastTermServFee) {
		this.pastTermServFee = pastTermServFee;
	}
	public void setCurrTermServFee(BigDecimal currTermServFee) {
		this.currTermServFee = currTermServFee;
	}
	public void setPastLoanServFee(BigDecimal pastLoanServFee) {
		this.pastLoanServFee = pastLoanServFee;
	}
	public void setCurrLoanServFee(BigDecimal currLoanServFee) {
		this.currLoanServFee = currLoanServFee;
	}
	public void setPastCustomFeeMap(Map<String, BigDecimal> pastCustomFeeMap) {
		this.pastCustomFeeMap = pastCustomFeeMap;
	}
	public void setCurrCustomFeeMap(Map<String, BigDecimal> currCustomFeeMap) {
		this.currCustomFeeMap = currCustomFeeMap;
	}
	public void setPastTxnFee(BigDecimal pastTxnFee) {
		this.pastTxnFee = pastTxnFee;
	}
	public BigDecimal getTotSettAmt() {
		return totSettAmt;
	}
	public void setTotSettAmt(BigDecimal totSettAmt) {
		this.totSettAmt = totSettAmt;
	}
	public BigDecimal getFelxReduceAmt() {
		return felxReduceAmt;
	}
	public void setFelxReduceAmt(BigDecimal felxReduceAmt) {
		this.felxReduceAmt = felxReduceAmt;
	}
	public BigDecimal getCurrTxnFee() {return currTxnFee;}
	public void setCurrTxnFee(BigDecimal currTxnFee) {
		this.currTxnFee = currTxnFee;
	}
	public Boolean getIsStmtDate() {
		return isStmtDate;
	}
	public void setIsStmtDate(Boolean isStmtDate) {
		this.isStmtDate = isStmtDate;
	}
	public BigDecimal getDepositBal() {return depositBal;}
	public void setDepositBal(BigDecimal depositBal) {this.depositBal = depositBal;}
	public Boolean getStmtDate() {return isStmtDate;}
	public void setStmtDate(Boolean stmtDate) {isStmtDate = stmtDate;}
	public Boolean getPreCompen() {return isPreCompen;}
	public void setPreCompen(Boolean preCompen) {isPreCompen = preCompen;}
	public Integer getTermNo() {
		return termNo;
	}
	public void setTermNo(Integer termNo) {
		this.termNo = termNo;
	}
	
	/**
	 * 初始化-金额归零
	 */
	public void init(){
		this.totSettAmt       = BigDecimal.ZERO;//提前结清总金额=期供余额+期供累计罚息+期供累计利息
		this.pastPrin         = BigDecimal.ZERO;//已到期本金
		this.unStmtPrin       = BigDecimal.ZERO;//未到期本金
		this.pastInt          = BigDecimal.ZERO;//已到期利息，包括正常利息+逾期利息+累计利息+挪用罚息
		this.currTermInt      = BigDecimal.ZERO;//当期利息，收取截止到当天的利息
		this.penalty          = BigDecimal.ZERO;//总罚息，包括罚息+罚息累计
		this.compound         = BigDecimal.ZERO;//总复利
		this.mulct            = BigDecimal.ZERO;//总罚金
		this.lateFee          = BigDecimal.ZERO;//总滞纳金
		this.pastGuaranteeFee  = BigDecimal.ZERO;//总灵活还款服务包
		this.currGuaranteeFee  = BigDecimal.ZERO;
		this.pastTermServFee  = BigDecimal.ZERO;//总分期服务费
		this.currTermServFee  = BigDecimal.ZERO;
		this.pastLoanServFee  = BigDecimal.ZERO;//总贷款服务费
		this.currLoanServFee  = BigDecimal.ZERO;
		this.pastTxnFee       = BigDecimal.ZERO;//已到期手续费
		this.currTxnFee       = BigDecimal.ZERO;//action手续费
		this.felxReduceAmt    = BigDecimal.ZERO;//灵活包减免金额，
		this.depositBal       = BigDecimal.ZERO;//溢缴款
		this.pastCustomFeeMap = new HashMap<>();//费用列表，不包括提前结清手续费
		this.currCustomFeeMap = new HashMap<>();
		this.currCustomFee    = BigDecimal.ZERO;//自定义汇总
		this.isStmtDate       = false;			//账单日，默认false
		this.isPreCompen	  = true;			//是否全额代偿，默认true
	}

	/**
	 * 计算往期自定义费用并赋值总金额
	 */
	public void calcCustomTermFee(Map<String, BigDecimal> feeMap, String bucket, BigDecimal feeAmt) {
		if(feeMap.containsKey(bucket)){
			feeMap.put(bucket,feeMap.get(bucket).add(feeAmt));
		}else{
			feeMap.put(bucket,feeAmt);
		}
		this.currCustomFee.add(feeAmt);
	}

	/**
	 * 设置交易费（包含折扣金额）
	 * @param txnFee
	 * @param discountTxnFee
	 */
	public void put(BigDecimal txnFee,BigDecimal discountTxnFee){
		this.setCurrTxnFee(discountTxnFee);
		this.setFelxReduceAmt(txnFee.setScale(RESULT_SCALE, ROUNDING_MODE).subtract(discountTxnFee));
	}

	/**
	 * 计算总金额（各项成分合计）
	 */
	public void calcTotalAmt(){
		// 各项成分合计
		BigDecimal totAmt = BigDecimal.ZERO
				.add(this.getPastPrin()).add(this.getUnStmtPrin())	//本金
				.add(this.getPastInt().add(this.getCurrTermInt()))	//利息
				.add(this.getPenalty()).add(this.getCompound()) 	//复利+罚息
				.add(this.getLateFee()).add(this.getMulct()) 		//滞纳金
				.add(this.getCurrLoanServFee())
				.add(this.getCurrTermServFee())
				.add(this.getCurrGuaranteeFee())
				.add(this.getPastLoanServFee()						//贷款服务费
				.add(this.getPastTermServFee())						//分期服务费
				.add(this.getPastGuaranteeFee())) 					//灵活包服务费
				.add(this.getPastTxnFee().add(this.getCurrTxnFee()))//手续费
				.add(this.getCurrCustomFee())						//自定义费
				.subtract(this.getDepositBal());					//溢缴款
		this.setTotSettAmt(totAmt);
	}
	
	@Override
	public String toString() {
		return ReflectionToStringBuilder.toString(this, ToStringStyle.MULTI_LINE_STYLE);
	}
}
