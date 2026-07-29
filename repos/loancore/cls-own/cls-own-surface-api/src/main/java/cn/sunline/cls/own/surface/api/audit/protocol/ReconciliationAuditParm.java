package cn.sunline.cls.own.surface.api.audit.protocol;

import java.io.Serializable;

/**
 * 调账审核页面请求参数
 * 
 * @author yunht
 *
 */
public class ReconciliationAuditParm implements Serializable {

	private static final long serialVersionUID = 3026324263944399967L;

	private String contrNo;// 合同编号
	private String custName;// 客户姓名
	private String certNo;// 证件号码
	private String applyTime;// 申请日期
	private String auditUserName;// 审核人姓名
	private String auditResult;// 审核结果
	private String billNo;		//借据号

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

	public String getApplyTime() {
		return applyTime;
	}

	public void setApplyTime(String applyTime) {
		this.applyTime = applyTime;
	}

	public String getAuditUserName() {
		return auditUserName;
	}

	public void setAuditUserName(String auditUserName) {
		this.auditUserName = auditUserName;
	}

	public String getAuditResult() {
		return auditResult;
	}

	public void setAuditResult(String auditResult) {
		this.auditResult = auditResult;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}
	
}
