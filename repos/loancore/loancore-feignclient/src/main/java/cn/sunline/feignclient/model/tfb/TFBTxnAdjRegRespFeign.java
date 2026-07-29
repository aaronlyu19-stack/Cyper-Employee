package cn.sunline.feignclient.model.tfb;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 * 调账接口
 * @author chenpengyu 13526652680
 * 2017年5月4日 下午3:21:35
 */
public class TFBTxnAdjRegRespFeign extends RespInfo {
	private static final long serialVersionUID = 1L;
	
	@JsonProperty
	private String status;

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

		
	
}
