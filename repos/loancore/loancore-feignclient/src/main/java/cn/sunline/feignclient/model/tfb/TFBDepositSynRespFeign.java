package cn.sunline.feignclient.model.tfb;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 * 溢缴款转出回调返回体
 * @author gaomeiling
 *
 */
public class TFBDepositSynRespFeign extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 成功标识
	 */
	@JsonProperty
	private String successInd;
	
	/**
	 * 	溢缴款转出金额
	 */
	@JsonProperty
	private Integer depositAmt;

	/**
	 * 外部交易流水
	 */
	@JsonProperty
	private String exTxnSeq;

	public String getSuccessInd() {
		return successInd;
	}

	public void setSuccessInd(String successInd) {
		this.successInd = successInd;
	}

	public Integer getDepositAmt() {
		return depositAmt;
	}

	public void setDepositAmt(Integer depositAmt) {
		this.depositAmt = depositAmt;
	}

	public String getExTxnSeq() {
		return exTxnSeq;
	}

	public void setExTxnSeq(String exTxnSeq) {
		this.exTxnSeq = exTxnSeq;
	}

	
	
	
}
