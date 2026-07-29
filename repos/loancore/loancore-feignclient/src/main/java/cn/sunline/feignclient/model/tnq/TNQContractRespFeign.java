package cn.sunline.feignclient.model.tnq;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 * 合同详情查询返回体
 * @author chenpengyu 13526652680
 * 2017年3月21日 下午6:02:42
 */
public class TNQContractRespFeign extends RespInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 借据数量
	 */
	@JsonProperty
	private Long loanCount;

	/**
	 * 合同列表
	 */
	@JsonProperty
	private List<ContractInfoFeign> contrList;

	public Long getLoanCount() {
		return loanCount;
	}

	public void setLoanCount(Long loanCount) {
		this.loanCount = loanCount;
	}

	public List<ContractInfoFeign> getContrList() {
		return contrList;
	}

	public void setContrList(List<ContractInfoFeign> contrList) {
		this.contrList = contrList;
	}
	
}
