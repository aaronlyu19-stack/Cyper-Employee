package cn.sunline.cls.base.service.api.tnm.proto;

import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 合同银行卡维护 响应体
 * @author chenpengyu 13526652680
 * 2017年3月28日 下午4:40:47
 */
public class TNMContractCardResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	
	@JsonProperty
	private String result;
	
	public String getResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}
	
}
