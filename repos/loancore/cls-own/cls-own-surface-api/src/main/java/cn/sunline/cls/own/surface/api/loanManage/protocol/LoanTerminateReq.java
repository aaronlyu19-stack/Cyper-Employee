package cn.sunline.cls.own.surface.api.loanManage.protocol;

import java.io.Serializable;

public class LoanTerminateReq implements Serializable{
    private static final long serialVersionUID = -3297096984681929437L;
	
	private String contrNo;
	private String custName;
	private String certNo;
	private String qBillNo;
	public String getContrNo() {
		return contrNo;
	}
	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}
	public String getCustName() {
		return custName;
	}
	public void setCustName(String custName) {
		this.custName = custName;
	}
	public String getCertNo() {
		return certNo;
	}
	public void setCertNo(String certNo) {
		this.certNo = certNo;
	}
	public String getqBillNo() {
		return qBillNo;
	}
	public void setqBillNo(String qBillNo) {
		this.qBillNo = qBillNo;
	}
	
	

}
