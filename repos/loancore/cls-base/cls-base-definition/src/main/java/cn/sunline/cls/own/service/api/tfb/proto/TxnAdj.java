package cn.sunline.cls.own.service.api.tfb.proto;

import java.math.BigDecimal;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.sunline.cls.param.enums.AuditResult;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
@ApiModel(value="调账结构体")
public class TxnAdj {
	@ApiModelProperty(value="借据期供编号")
	@NotBlank(message = "借据期供编号不能为空")
	private String termId;
	
	@NotNull(message = "交易金额不能为空")
	@ApiModelProperty(value="交易金额")
	private BigDecimal txnAmt;//交易金额
	
	@NotBlank(message = "余额成分不能为空")
	@ApiModelProperty(value="余额成分")
	private String bnpType;
	
	@NotBlank(message = "交易码不能为空")
	@ApiModelProperty(value="交易码")
	private String txnCode; //交易码
	
	@NotNull(message = "审核结果不能为空")
	@ApiModelProperty(value="审核结果  U|未审核 S|通过 F|拒绝")
	private AuditResult auditResult;
	
	@NotBlank(message = "审核备注不能为空")
	@ApiModelProperty(value="审核备注")
	private String auditMemo;

	
	public BigDecimal getTxnAmt() {
		return txnAmt;
	}

	public void setTxnAmt(BigDecimal txnAmt) {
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
