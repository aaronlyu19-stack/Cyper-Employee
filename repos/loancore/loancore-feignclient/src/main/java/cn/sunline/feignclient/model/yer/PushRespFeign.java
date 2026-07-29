package cn.sunline.feignclient.model.yer;

import java.io.Serializable;

import javax.validation.constraints.NotBlank;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import cn.sunline.yer.dictionary.enums.SuccessType;

/**
 * 支付响应
 */
public class PushRespFeign extends RespInfo implements Serializable, Cloneable {
	private static final long serialVersionUID = 5415843535427705783L;

	/**
	 * 订单编号
	 */
	@JsonProperty
	@NotBlank(message = "订单编号不能为空")
	private String orderId;

	/**
	 * 订单金额
	 */
	@JsonProperty
	@NotBlank(message = "订单金额不能为空")
	private Integer transAmt;

	/**
	 * 借据号
	 */
	@JsonProperty
	@NotBlank(message = "借据号不能为空")
	private String billNo;

	/**
	 * 合同号
	 */
	@JsonProperty
	@NotBlank(message = "合同号不能为空")
	private String contrNo;

	/**
	 * 成功标识
	 */
	@JsonProperty
	@NotBlank(message = "成功标识不能为空")
	private SuccessType successInd;


	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public Integer getTransAmt() {
		return transAmt;
	}

	public void setTransAmt(Integer transAmt) {
		this.transAmt = transAmt;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public SuccessType getSuccessInd() {
		return successInd;
	}

	public void setSuccessInd(SuccessType successInd) {
		this.successInd = successInd;
	}

	@Override
	public String toString() {
		return ReflectionToStringBuilder.toString(this, ToStringStyle.SHORT_PREFIX_STYLE);
	}

	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}
}
