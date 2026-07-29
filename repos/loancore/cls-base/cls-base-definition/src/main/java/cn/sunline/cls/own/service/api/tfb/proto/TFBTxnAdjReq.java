package cn.sunline.cls.own.service.api.tfb.proto;

import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.rpc.common.txn.process.ReqInfo;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 调账接口
 * @author chenpengyu 13526652680
 * 2017年5月4日 下午3:21:52
 */
public class TFBTxnAdjReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 调账注册ID
	 */
	private String txnAdjRegId;
	
	/**
	 * 借据号
	 */
	@JsonProperty
	private String billNo;
	
	/**
	 * 期数
	 */
	@JsonProperty
	private Integer termNo;
	
	/**
	 * 金额
	 */
	@JsonProperty
	private BigDecimal txnAmt;
	
	/**
	 * 余额成分
	 */
	@JsonProperty
	private String bnpType;
	
	/**
	 * 备注
	 */
	@JsonProperty
	private String auditMemo;
	
	/**
	 * 交易码
	 */
	@JsonProperty
	private String txnCode;
	
	@JsonProperty
	private AuditResult auditResult;
	
	public String getTxnAdjRegId() {
		return txnAdjRegId;
	}

	public void setTxnAdjRegId(String txnAdjRegId) {
		this.txnAdjRegId = txnAdjRegId;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public Integer getTermNo() {
		return termNo;
	}

	public void setTermNo(Integer termNo) {
		this.termNo = termNo;
	}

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

	public String getAuditMemo() {
		return auditMemo;
	}

	public void setAuditMemo(String auditMemo) {
		this.auditMemo = auditMemo;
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
	
}
