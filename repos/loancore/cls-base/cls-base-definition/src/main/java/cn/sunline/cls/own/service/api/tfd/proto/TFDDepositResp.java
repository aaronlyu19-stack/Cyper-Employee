package cn.sunline.cls.own.service.api.tfd.proto;

import java.math.BigDecimal;

import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 溢缴款提取接口 响应体
 * @author chenpengyu 13526652680
 * 2017年4月5日 上午11:08:44
 */
public class TFDDepositResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 合同号
	 */
	@JsonProperty
	private String contrNo;
	
	/**
	 * 转出金额
	 */
	@JsonProperty
	private BigDecimal amount;
	
	/**
	 * 借据号
	 */
	@JsonProperty
	private String billNo;
	
	/**
	 * 支付订单编号
	 */
	@JsonProperty
	private String orderId;

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}
	
	
	
}
