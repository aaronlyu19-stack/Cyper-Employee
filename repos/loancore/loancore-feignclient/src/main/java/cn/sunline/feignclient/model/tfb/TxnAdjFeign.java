package cn.sunline.feignclient.model.tfb;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.sunline.cls.param.enums.AuditResult;

public class TxnAdjFeign {

	@NotBlank(message = "借据期供编号不能为空")
	private String termId;
	
	@NotNull(message = "交易金额不能为空")
	private Integer txnAmt;//交易金额
	
	@NotBlank(message = "余额成分不能为空")
	private String bnpType;
	
	@NotBlank(message = "交易码不能为空")
	private String txnCode; //交易码
	
	@NotNull(message = "审核结果不能为空")
	private AuditResult auditResult;
	
	@NotBlank(message = "审核备注不能为空")
	private String auditMemo;

	
	public Integer getTxnAmt() {
		return txnAmt;
	}

	public void setTxnAmt(Integer txnAmt) {
		this.txnAmt = txnAmt;
	}

	public String getBnpType() {
		return bnpType;
	}

	public void setBnpType(String bnpType) {
		this.bnpType = bnpType;
	}

	public String getTxnCode() {
		return txnCode;
	}

	public void setTxnCode(String txnCode) {
		this.txnCode = txnCode;
	}

	public AuditResult getAuditResult() {
		return auditResult;
	}

	public void setAuditResult(AuditResult auditResult) {
		this.auditResult = auditResult;
	}

	public String getAuditMemo() {
		return auditMemo;
	}

	public void setAuditMemo(String auditMemo) {
		this.auditMemo = auditMemo;
	}

	public String getTermId() {
		return termId;
	}

	public void setTermId(String termId) {
		this.termId = termId;
	}
	
	
}
