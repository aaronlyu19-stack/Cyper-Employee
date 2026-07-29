package cn.sunline.cls.own.surface.api.clear;

import java.io.Serializable;

public class ClearQueryReq implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private String orderId;
	private String contrNo;
	private String custName;
	private String certNo;
	
	public String getOrderId() {
		return orderId;
	}
	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}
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
	
}
