package cn.sunline.cls.own.service.api.tfd.proto;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.ReqInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 溢缴款提取接口 请求体
 * @author chenpengyu 13526652680
 * 2017年4月5日 上午11:08:03
 */
public class TFDDepositReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 合同号 
	 */
	@NotBlank(message="合同号不能为空")
	@JsonProperty
	private String contrNo;
	
	/**
	 * 借据号
	 */
	@NotBlank(message="借据号不能为空")
	@JsonProperty
	private String billNo;
	
	/**
	 * 转出金额
	 */
	@NotNull(message="转出金额不能为空")
	@DecimalMin(value="0", inclusive=false, message="转出金额必须大于0")
	@JsonProperty
	private BigDecimal amount;
	
	/**
	 * 卡号
	 */
	@JsonProperty
	private String cardNo;
	
	/**
	 * 外部交易流水
	 */
	@NotBlank(message="外部交易流水号不能为空")
	@JsonProperty
	private String exTxnSeq;
	
	/**
	 * 外部系统
	 */
	@NotBlank(message="外部系统不能为空")
	@JsonProperty
	private String exSystem;
	
	/**
	 * 终端类型
	 */
	@NotBlank(message="终端类型不能为空")
	@JsonProperty
	private String terminalType;
	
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

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}

	public String getExTxnSeq() {
		return exTxnSeq;
	}

	public void setExTxnSeq(String exTxnSeq) {
		this.exTxnSeq = exTxnSeq;
	}

	public String getExSystem() {
		return exSystem;
	}

	public void setExSystem(String exSystem) {
		this.exSystem = exSystem;
	}

	public String getTerminalType() {
		return terminalType;
	}

	public void setTerminalType(String terminalType) {
		this.terminalType = terminalType;
	}
	
}
