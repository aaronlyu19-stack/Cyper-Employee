package cn.sunline.cls.own.service.api.tnt.proto;

import java.util.ArrayList;
import java.util.List;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanItem;
import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 授信接口响应
 * 
 * @author pengjingbei
 */
public class TNTLoanSetupResp extends RespInfo {
	private static final long serialVersionUID = 110797497473691893L;

	/**
	 * 借据
	 */
	@JsonProperty
	private List<LoanItem> loanList = new ArrayList<LoanItem>();


	public List<LoanItem> getLoanList() {
		return loanList;
	}

	public void setLoanList(List<LoanItem> loanList) {
		this.loanList = loanList;
	}
	
}
