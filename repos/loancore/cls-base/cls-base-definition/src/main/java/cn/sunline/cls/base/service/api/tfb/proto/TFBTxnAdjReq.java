package cn.sunline.cls.base.service.api.tfb.proto;

import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.rpc.common.txn.process.ReqInfo;

/**
 * 调账接口
 * @author chenpengyu 13526652680
 * 2017年5月4日 下午3:21:52
 */
public class TFBTxnAdjReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	private String txnAdjRegId;
	
	private String auditMemo;
	
	private String BillNo;
	
	private Integer termNo;
	
	private AuditResult auditResult;

	

	public String getTxnAdjRegId() {
		return txnAdjRegId;
	}

	public void setTxnAdjRegId(String txnAdjRegId) {
		this.txnAdjRegId = txnAdjRegId;
	}

	public String getAuditMemo() {
		return auditMemo;
	}

	public void setAuditMemo(String auditMemo) {
		this.auditMemo = auditMemo;
	}

	public String getBillNo() {
		return BillNo;
	}

	public void setBillNo(String billNo) {
		BillNo = billNo;
	}

	public Integer getTermNo() {
		return termNo;
	}

	public void setTermNo(Integer termNo) {
		this.termNo = termNo;
	}

	public AuditResult getAuditResult() {
		return auditResult;
	}

	public void setAuditResult(AuditResult auditResult) {
		this.auditResult = auditResult;
	}
	
}
