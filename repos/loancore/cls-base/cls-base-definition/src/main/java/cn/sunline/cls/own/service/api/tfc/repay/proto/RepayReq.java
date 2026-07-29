package cn.sunline.cls.own.service.api.tfc.repay.proto;

import java.math.BigDecimal;

import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.ReqInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 还款req
 * @author liruilin
 *
 */
public class RepayReq extends ReqInfo{
	private static final long serialVersionUID = 4496869732467439830L;

	/**
	 * 外部交易流水
	 */
	@NotBlank(message="外部交易流水不能为空")
	@JsonProperty
	protected String exTxnSeq;

	/**
	 * 外部系统
	 */
	@JsonProperty
	protected String exSystem;


	/**
	 * 合同号
	 */
	@NotBlank(message="合同号不能为空")
	@JsonProperty
	protected String contrNo;
	
	/**
	 * 借据号
	 */
	@NotBlank(message="借据号不能为空")
	@JsonProperty
	protected String billNo;
	
	/**
	 * 还款金额
	 */
	@JsonProperty
	protected BigDecimal repayAmt;

	/**
	 * 卡号
	 */
	@JsonProperty
	protected String cardNo;

	/**
	 * 终端类型
	 */
	@JsonProperty
	protected String terminalType;

	public String getExTxnSeq() {
		return exTxnSeq;
	}

	public void setExTxnSeq(String exTxnSeq) {
		this.exTxnSeq = exTxnSeq;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public BigDecimal getRepayAmt() {
		return repayAmt;
	}

	public void setRepayAmt(BigDecimal repayAmt) {
		this.repayAmt = repayAmt;
	}

	public String getExSystem() {
		return exSystem;
	}

	public void setExSystem(String exSystem) {
		this.exSystem = exSystem;
	}

	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}

	public String getTerminalType() {
		return terminalType;
	}

	public void setTerminalType(String terminalType) {
		this.terminalType = terminalType;
	}
}
