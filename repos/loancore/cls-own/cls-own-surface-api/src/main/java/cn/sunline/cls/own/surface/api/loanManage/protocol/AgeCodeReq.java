package cn.sunline.cls.own.surface.api.loanManage.protocol;

import java.io.Serializable;

public class AgeCodeReq implements Serializable {
	private static final long serialVersionUID = 1L;
	
    private String custId;
    private String contrNo;
    private String billNo;
    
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
