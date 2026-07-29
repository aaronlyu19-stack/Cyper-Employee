package cn.sunline.feignclient.model.tnq;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 * 分期明细查询返回体
 * @author admin
 *
 */
public class TNQTermRespFeign extends RespInfo {
	private static final long serialVersionUID = 1L;


	/**
	 * 借据信息
	 */
	@JsonProperty
	private List<LoanDetailItemFeign> loanList = new ArrayList<LoanDetailItemFeign>();

	public List<LoanDetailItemFeign> getLoanList() {
		return loanList;
	}

	public void setLoanList(List<LoanDetailItemFeign> loanList) {
		this.loanList = loanList;
	}

}
