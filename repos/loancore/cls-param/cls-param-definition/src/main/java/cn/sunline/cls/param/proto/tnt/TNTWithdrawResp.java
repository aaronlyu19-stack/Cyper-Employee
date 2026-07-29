package cn.sunline.cls.param.proto.tnt;

import cn.sunline.rpc.common.txn.process.RespInfo;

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
	private LoanItem loanItem;


	public LoanItem getLoanItem() {
		return loanItem;
	}

	public void setLoanItem(LoanItem loanItem) {
		this.loanItem = loanItem;
	}

}
