package cn.sunline.cls.own.surface.api.loanInq.protocol;

import java.io.Serializable;

public class ClsFundCompenOrderReq implements Serializable {
	
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -5944367965196914359L;
	private String fundCompenId;
	private String contrNo;
	private String billNo;
	private String partnerType;
	private String compenReason;
	private String compenOrderStatus;
	private String clearStatus;
	private String isNeedAudit;
	private String setupDate;
	
	public String getSetupDate() {
		return setupDate;
	}
	public void setSetupDate(String setupDate) {
		this.setupDate = setupDate;
	}
	public String getFundCompenId() {
		return fundCompenId;
	}
	public void setFundCompenId(String fundCompenId) {
		this.fundCompenId = fundCompenId;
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
	public String getPartnerType() {
		return partnerType;
	}
	public void setPartnerType(String partnerType) {
		this.partnerType = partnerType;
	}
	public String getCompenReason() {
		return compenReason;
	}
	public void setCompenReason(String compenReason) {
		this.compenReason = compenReason;
	}
	public String getCompenOrderStatus() {
		return compenOrderStatus;
	}
	public void setCompenOrderStatus(String compenOrderStatus) {
		this.compenOrderStatus = compenOrderStatus;
	}
	public String getClearStatus() {
		return clearStatus;
	}
	public void setClearStatus(String clearStatus) {
		this.clearStatus = clearStatus;
	}
	public String getIsNeedAudit() {
		return isNeedAudit;
	}
	public void setIsNeedAudit(String isNeedAudit) {
		this.isNeedAudit = isNeedAudit;
	}
}
