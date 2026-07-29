package cn.sunline.feignclient.model.tnq;

import cn.sunline.rpc.common.txn.process.RespInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;


/**
 * 合同详情查询返回体
 * @author chenpengyu 13526652680
 * 2017年3月21日 下午6:02:42
 */
@ApiModel("新合同详情查询响应对象")
public class TNQBillRespFeign extends RespInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 借据数量
	 */
	@ApiModelProperty(value = "借据数量")
	@JsonProperty
	private Long loanCount;

	/**
	 * 借据信息
	 */
	@ApiModelProperty(value="借据信息")
	@JsonProperty
	private List<LoanInfoNewItemFeign> loanList;

	public Long getLoanCount() {
		return loanCount;
	}

	public void setLoanCount(Long loanCount) {
		this.loanCount = loanCount;
	}

	public List<LoanInfoNewItemFeign> getLoanList() {
		return loanList;
	}

	public void setLoanList(List<LoanInfoNewItemFeign> loanList) {
		this.loanList = loanList;
	}
}
