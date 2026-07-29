package cn.sunline.cls.own.surface.api.loanManage.protocol;

import java.io.Serializable;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;

public class BlockCodeResp implements Serializable {
	private static final long serialVersionUID = 1L;
	//客户信息
	private ClsLoanAcct  clsContract;
	//借据信息
	private ClsLoan clsLoan;
	//逾期天數
	private int overDatetime;
	
	public ClsLoanAcct getClsContract() {
		return clsContract;
	}
	public void setClsContract(ClsLoanAcct clsContract) {
		this.clsContract = clsContract;
	}
	public ClsLoan getClsLoan() {
		return clsLoan;
	}
	public void setClsLoan(ClsLoan clsLoan) {
		this.clsLoan = clsLoan;
	}
	public int getOverDatetime() {
		return overDatetime;
	}
	public void setOverDatetime(int overDatetime) {
		this.overDatetime = overDatetime;
	}
	
}
