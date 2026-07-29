package cn.sunline.cls.own.service.api.tfm.proto;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 还款解锁分期请求体
 * @author tanghaitao
 *
 */
@ApiModel(value="还款解锁分期请求体")
public class TFMCancelRepayPlansReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 	还款流水号
	 */
	@NotBlank(message="还款流水号不能为空")
	@JsonProperty
	@ApiModelProperty(value="还款流水号")
	private String origExtBizOrderId;

	public String getOrigExtBizOrderId() {
		return origExtBizOrderId;
	}

	public void setOrigExtBizOrderId(String origExtBizOrderId) {
		this.origExtBizOrderId = origExtBizOrderId;
	}

}
