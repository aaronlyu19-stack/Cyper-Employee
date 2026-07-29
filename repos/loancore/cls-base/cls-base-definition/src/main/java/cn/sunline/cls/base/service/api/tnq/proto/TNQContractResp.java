package cn.sunline.cls.base.service.api.tnq.proto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.base.service.api.comm.loan.proto.ContractInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 合同详情查询返回体
 * @author chenpengyu 13526652680
 * 2017年3月21日 下午6:02:42
 */
@ApiModel("合同详情查询响应对象")
public class TNQContractResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 借据数量
	 */
	@ApiModelProperty(value = "借据数量")
	@JsonProperty
	private Long loanCount;

	/**
	 * 合同列表
	 */
	@ApiModelProperty(value = "合同列表")
	@JsonProperty
	private List<ContractInfo> contrList;

	public Long getLoanCount() {
		return loanCount;
	}

	public void setLoanCount(Long loanCount) {
		this.loanCount = loanCount;
	}

	public List<ContractInfo> getContrList() {
		return contrList;
	}

	public void setContrList(List<ContractInfo> contrList) {
		this.contrList = contrList;
	}
	
}
