package cn.sunline.cls.own.service.api.tfc.repay.proto;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;

import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 还款resp
 * @author liruilin
 *
 */
public class RepayResp extends RespInfo{
	private static final long serialVersionUID = -8504472204471832383L;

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
	 * 还款金额
	 */
	@DecimalMin(value="0", inclusive=false, message="还款金额必须大于0")
	@JsonProperty
	private BigDecimal repayAmt;
	
	/**
	 * 订单编号
	 */
	@JsonProperty
	private String orderId;

	/**
	 * 溢缴款金额
	 */
	@JsonProperty
	private BigDecimal depositAmt;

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
	public String getOrderId() {
		return orderId;
	}
	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public BigDecimal getDepositAmt() {
		return depositAmt;
	}

	public void setDepositAmt(BigDecimal depositAmt) {
		this.depositAmt = depositAmt;
	}
}
