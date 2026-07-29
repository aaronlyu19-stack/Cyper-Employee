package cn.sunline.feignclient.model.tfm;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 * 还款解锁分期请求体
 * @author tanghaitao
 *
 */
public class TFMCancelRepayPlansReqFeign extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 	还款流水号
	 */
	@NotBlank(message="还款流水号不能为空")
	@JsonProperty
	private String origExtBizOrderId;

	public String getOrigExtBizOrderId() {
		return origExtBizOrderId;
	}

	public void setOrigExtBizOrderId(String origExtBizOrderId) {
		this.origExtBizOrderId = origExtBizOrderId;
	}

}
