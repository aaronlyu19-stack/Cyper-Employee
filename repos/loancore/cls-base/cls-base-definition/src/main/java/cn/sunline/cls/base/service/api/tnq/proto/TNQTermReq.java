package cn.sunline.cls.base.service.api.tnq.proto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 分期明细查询请求体
 * @author admin
 *
 */
@ApiModel(value="分期明细查询请求体")
public class TNQTermReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 分期计划表编号
	 */
	@ApiModelProperty(value="分期计划表编号")
	@JsonProperty
	private List<String> termIds;

	public List<String> getTermIds() {
		return termIds;
	}

	public void setTermIds(List<String> termIds) {
		this.termIds = termIds;
	}
	
}
