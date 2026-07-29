package cn.sunline.cls.own.service.api.tfb.proto;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 退款结果通知
 * @author LHG
 *
 */
@ApiModel("退款结果通知响应对象")
public class TFBRefundNoticeResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 借据号
	 */
	@ApiModelProperty("借据号")
	@JsonProperty
	private String billNo;
	
	/**
	 * 	退款流水号
	 */
	@ApiModelProperty("退款流水号")
	@JsonProperty
	private String refundSerNo;

	/**
	 * 	成功标识
	 */
	@ApiModelProperty("成功标识 Y|是 N|否")
	@JsonProperty
	private Indicator successInd;

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public String getRefundSerNo() {
		return refundSerNo;
	}

	public void setRefundSerNo(String refundSerNo) {
		this.refundSerNo = refundSerNo;
	}

	public Indicator getSuccessInd() {
		return successInd;
	}

	public void setSuccessInd(Indicator successInd) {
		this.successInd = successInd;
	}

	
}
