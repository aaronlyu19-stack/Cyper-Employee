package cn.sunline.cls.own.surface.api.trade.protocol;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;

import javax.validation.constraints.NotBlank;

/**
 * 还款resp
 * 
 * @author huangzewen
 *
 */
public class TFCAdvSettleOfflineResp implements Serializable {
	private static final long serialVersionUID = -8504472204471832383L;

	/**
	 * 合同号
	 */
	@NotBlank(message = "合同号不能为空")
	private String contrNo;

	/**
	 * 借据号
	 */
	@NotBlank(message = "借据号不能为空")
	private String billNo;

	/**
	 * 还款金额
	 */
	@DecimalMin(value = "0", inclusive = false, message = "还款金额必须大于0")
	private BigDecimal repayAmt;

	/**
	 * 订单编号
	 */
	private Long orderId;

	/**
	 * 平台应答码
	 */
	protected String respCode;
	/**
	 * 平台应答信息
	 */
	protected String respDesc;

	/**
	 * 申请单编号
	 */
	protected String applyNo;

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

	public Long getOrderId() {
		return orderId;
	}

	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}

	public String getRespCode() {
		return respCode;
	}

	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}

	public String getRespDesc() {
		return respDesc;
	}

	public void setRespDesc(String respDesc) {
		this.respDesc = respDesc;
	}

	public String getApplyNo() {
		return applyNo;
	}

	public void setApplyNo(String applyNo) {
		this.applyNo = applyNo;
	}

}
