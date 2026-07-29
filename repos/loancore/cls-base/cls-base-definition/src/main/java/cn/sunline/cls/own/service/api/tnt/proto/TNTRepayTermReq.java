package cn.sunline.cls.own.service.api.tnt.proto;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

import javax.validation.constraints.NotBlank;

import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.rpc.common.txn.process.ReqInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 按期还款试算接口请求
 * 
 * @author tanghaitao
 */
public class TNTRepayTermReq extends ReqInfo {
	private static final long serialVersionUID = 8533808270983990372L;

	/**
	 * 外部交易流水
	 */
	@NotBlank(message="外部交易流水不能为空")
	@JsonProperty
	protected String exTxnSeq;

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
	 * 最大期数
	 * 从逾期第一期还到该期
	 */
	@NotNull
	@DecimalMin(value="0", inclusive=false, message="还款金额必须大于0")
	@JsonProperty
	private Integer termNo;
	
	/**
	 * 试算金额
	 */
	@JsonProperty
	protected BigDecimal repayAmt;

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

	public Integer getTermNo() {
		return termNo;
	}

	public void setTermNo(Integer termNo) {
		this.termNo = termNo;
	}

	public BigDecimal getRepayAmt() {
		return repayAmt;
	}

	public void setRepayAmt(BigDecimal repayAmt) {
		this.repayAmt = repayAmt;
	}
	
}
