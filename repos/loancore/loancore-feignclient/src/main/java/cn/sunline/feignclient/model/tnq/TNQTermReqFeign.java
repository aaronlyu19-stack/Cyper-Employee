package cn.sunline.feignclient.model.tnq;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 * 分期明细查询请求体
 * @author admin
 *
 */
public class TNQTermReqFeign extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 分期计划表编号
	 */
	@JsonProperty
	private List<String> termIds;

	public List<String> getTermIds() {
		return termIds;
	}

	public void setTermIds(List<String> termIds) {
		this.termIds = termIds;
	}
	
}
