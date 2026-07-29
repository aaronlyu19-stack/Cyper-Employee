package cn.sunline.cls.base.service.api.tfd.proto;

import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 放款重提接口
 * @author chenpengyu 13526652680
 * 2017年4月28日 上午11:15:16
 */
public class TFDLoanRecommitResp extends RespInfo {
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
