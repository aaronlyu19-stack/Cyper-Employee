package cn.sunline.feignclient.model.tfb;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.RespInfo;

/**
 * 退款结果通知
 * @author LHG
 *
 */
public class TFBRefundNoticeRespFeign extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 借据号
	 */
	@JsonProperty
	private String billNo;
	
	/**
	 * 	退款流水号
	 */
	@JsonProperty
	private String refundSerNo;

	/**
	 * 	成功标识
	 */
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
