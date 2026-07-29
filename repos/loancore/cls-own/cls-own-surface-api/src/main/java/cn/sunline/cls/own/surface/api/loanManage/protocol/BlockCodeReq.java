package cn.sunline.cls.own.surface.api.loanManage.protocol;

import java.io.Serializable;

public class BlockCodeReq implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private String contrNo;
	private String billNo;
	private String cardNo;
	private String name;
	
	public String getBillNo() {
		return billNo;
	}
	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}
	public String getCardNo() {
		return cardNo;
	}
	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getContrNo() {
		return contrNo;
	}
	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}
	
}
