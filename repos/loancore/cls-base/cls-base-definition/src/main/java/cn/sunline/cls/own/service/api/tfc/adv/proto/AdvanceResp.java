/**
 * 
 */
package cn.sunline.cls.own.service.api.tfc.adv.proto;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;

import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 贷款形态变更公共请求体
 * 
 * @author Lisy
 * @date 2017年3月17日
 * @version 1.0
 */
public class AdvanceResp extends RespInfo {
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
	 * 申请件单号
	 */
	@JsonProperty
	private String applyNo;

	/**
	 * 还款金额
	 */
	@DecimalMin(value = "0", inclusive = false, message = "还款金额必须大于0")
	@JsonProperty
	private BigDecimal repayAmt;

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

	public String getApplyNo() {
		return applyNo;
	}

	public void setApplyNo(String applyNo) {
		this.applyNo = applyNo;
	}
}
