package cn.sunline.feignclient.model.tfm;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;

public class BillNoListFeign extends ReqInfo {
	
	private static final long serialVersionUID = 1L;
    /**
     * 借据号
     */
    @NotBlank(message="借据号不能为空")
    @JsonProperty
    private String billNo;
    
    /**
     * 外部交易流水号
     */
    @NotBlank(message="外部交易流水号不能为空")
    @JsonProperty
    private String exTxnSeq;

    /**
     * 成功标识   Y/成功 N/失败
     */
    @JsonProperty
    private String successInd;

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public String getExTxnSeq() {
		return exTxnSeq;
	}

	public void setExTxnSeq(String exTxnSeq) {
		this.exTxnSeq = exTxnSeq;
	}

	public String getSuccessInd() {
		return successInd;
	}

	public void setSuccessInd(String successInd) {
		this.successInd = successInd;
	}

}

