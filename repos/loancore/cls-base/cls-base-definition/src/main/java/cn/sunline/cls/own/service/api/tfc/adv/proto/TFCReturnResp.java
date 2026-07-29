/**
 * 
 */
package cn.sunline.cls.own.service.api.tfc.adv.proto;

import java.math.BigDecimal;

import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * 退货通知接口响应体
 * 
 * @author Lisy
 * @date 2017年3月20日
 * @version 1.0 
 */
public class TFCReturnResp extends RespInfo{

	private static final long serialVersionUID = 1L;

	/**
	 * 合同号
	 */
	@NotBlank(message = "合同号不能为空")
	@JsonProperty
	private String contrNo;

	/**
	 * 借据号
	 */
	@NotBlank(message = "借据号不能为空")
	@JsonProperty
	private String billNo;
	
	/**
	 * 退货手续费
	 */
	@JsonProperty
	private BigDecimal returnTxnFee;
	
	/**
	 * 灵活还款包减免费用
	 */
	@JsonProperty
	private BigDecimal flexReduceFee;

	public String getBillNo() {
		return billNo;
	}

	public BigDecimal getReturnTxnFee() {
		return returnTxnFee;
	}

	public BigDecimal getFlexReduceFee() {
		return flexReduceFee;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public void setReturnTxnFee(BigDecimal returnTxnFee) {
		this.returnTxnFee = returnTxnFee;
	}

	public void setFlexReduceFee(BigDecimal flexReduceFee) {
		this.flexReduceFee = flexReduceFee;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}
}
