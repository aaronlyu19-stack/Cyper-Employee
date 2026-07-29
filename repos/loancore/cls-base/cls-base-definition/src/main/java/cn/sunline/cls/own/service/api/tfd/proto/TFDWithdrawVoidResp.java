package cn.sunline.cls.own.service.api.tfd.proto;

import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.rpc.common.txn.process.RespInfo;

/**
 * 提款提货响应
 * 
 * @author yuyang
 */
public class TFDWithdrawVoidResp extends RespInfo {
	private static final long serialVersionUID = 1L;

	/**
	 * 客户编号
	 */
	private String custId;
	
	/**
	 * 合同编号
	 */
	private String contrNo;
	
	/**
	 * 借据编号
	 */
	private String billNo;

	private LoanRegStatus status;

	
	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}
}
