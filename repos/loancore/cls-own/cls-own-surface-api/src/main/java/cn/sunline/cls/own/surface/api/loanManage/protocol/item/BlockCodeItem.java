package cn.sunline.cls.own.surface.api.loanManage.protocol.item;

import java.io.Serializable;

/**
 * 锁定码维护 编辑
 * @author chenpengyu 13526652680
 * 2017年7月19日 上午11:28:24
 */
public class BlockCodeItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private String billNo;
	private String contrNo;
	
	private String loanSelectData;
	private String contrSelectData;
	
	public String getBillNo() {
		return billNo;
	}
	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}
	public String getContrNo() {
		return contrNo;
	}
	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}
	public String getLoanSelectData() {
		return loanSelectData;
	}
	public void setLoanSelectData(String loanSelectData) {
		this.loanSelectData = loanSelectData;
	}
	public String getContrSelectData() {
		return contrSelectData;
	}
	public void setContrSelectData(String contrSelectData) {
		this.contrSelectData = contrSelectData;
	}
	
}
