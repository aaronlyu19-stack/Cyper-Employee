package cn.sunline.cls.own.service.api.tfb.proto;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 调账接口
 * @author chenpengyu 13526652680
 * 2017年5月4日 下午3:21:35
 */
@ApiModel(value="调账接口响应体")
public class TFBTxnAdjRegResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	
	@JsonProperty
	@ApiModelProperty(value="状态")
	private String status;

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

		
	
}
