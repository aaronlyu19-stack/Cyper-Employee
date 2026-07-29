package cn.sunline.cls.base.service.api.tfd.proto;

import java.util.List;

import cn.sunline.rpc.common.txn.process.ReqInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 批量放款重提 请求
 * @author chenpengyu 13526652680
 * 2017年5月3日 下午4:43:27
 */
public class TFDLoanBatchRecommitReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	@JsonProperty
	private List<String> loanRegIds;

	public List<String> getLoanRegIds() {
		return loanRegIds;
	}

	public void setLoanRegIds(List<String> loanRegIds) {
		this.loanRegIds = loanRegIds;
	}
	
}
