package cn.sunline.cls.base.service.api.tfd.proto;

import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 批量放款重提 响应
 * @author chenpengyu 13526652680
 * 2017年5月3日 下午4:43:27
 */
public class TFDLoanBatchRecommitResp extends RespInfo {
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
