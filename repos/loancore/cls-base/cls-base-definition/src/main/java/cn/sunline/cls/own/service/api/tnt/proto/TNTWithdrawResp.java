package cn.sunline.cls.own.service.api.tnt.proto;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanItem;
import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 借款试算响应
 * 
 * @author yuyang
 */
public class TNTWithdrawResp extends RespInfo {
	private static final long serialVersionUID = 1L;

	/**
	 * 贷款信息
	 */
	@JsonProperty
	private LoanItem loanItem;


	public LoanItem getLoanItem() {
		return loanItem;
	}

	public void setLoanItem(LoanItem loanItem) {
		this.loanItem = loanItem;
	}
	
}
