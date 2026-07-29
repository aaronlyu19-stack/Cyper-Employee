/**
 * 
 */
package cn.sunline.cls.own.service.api.tfc.refundNotice.proto;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 退货通知接口响应体
 * @author LHG
 *
 */
@ApiModel("退货通知响应对象")
public class TFCReturnNoticeResp extends RespInfo{

	private static final long serialVersionUID = 1L;

	/**
	 * 合同编号
	 */
	@ApiModelProperty("合同编号")
	@NotBlank(message = "合同编号不能为空")
	@JsonProperty
	private String contrNo;

	/**
	 * 借据号
	 */
	@ApiModelProperty("借据号")
	@NotBlank(message = "借据号不能为空")
	@JsonProperty
	private String billNo;
	
	/**
	 * 成功标识
	 * Y|成功 N|失败
	 */
	@ApiModelProperty("成功标识 Y|成功 N|失败")
	@JsonProperty
	private String successInd;

	public String getSuccessInd() {
		return successInd;
	}

	public void setSuccessInd(String successInd) {
		this.successInd = successInd;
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
}
