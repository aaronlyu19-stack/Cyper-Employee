/**
 * 
 */
package cn.sunline.cls.own.service.api.tnt.proto;

import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.ReqInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 贷款形态变更试算公共请求体
 * 
 * @author Lisy
 * @date 2017年3月17日
 * @version 1.0
 */
public class AdvanceTrialReq extends ReqInfo {
	private static final long serialVersionUID = 1L;

	/**
	 * 合同号
	 */
	@NotBlank(message = "合同号不能为空")
	@JsonProperty
	protected String contrNo;

	/**
	 * 借据号
	 */
	@NotBlank(message = "借据号不能为空")
	@JsonProperty
	protected String billNo;

	public String getContrNo() {
		return contrNo;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

}
