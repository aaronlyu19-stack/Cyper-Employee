package cn.sunline.cls.base.facility.stmt;

import java.util.List;

public class StmtParam {
	private String contrNo;
	private String repayStatus;
	private List<String> stmtNoList;
	
	public List<String> getStmtNoList() {
		return stmtNoList;
	}
	public void setStmtNoList(List<String> stmtNoList) {
		this.stmtNoList = stmtNoList;
	}
	public String getContrNo() {
		return contrNo;
	}
	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}
	public String getRepayStatus() {
		return repayStatus;
	}
	public void setRepayStatus(String repayStatus) {
		this.repayStatus = repayStatus;
	}
	
}
