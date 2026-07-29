package cn.sunline.cls.own.service.api.tfb.proto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 溢缴款转出回调返回体
 * @author gaomeiling
 *
 */
@ApiModel("溢缴款转出回调响应对象")
public class TFBDepositSynResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 成功标识
	 */
	@ApiModelProperty("成功标识")
	@JsonProperty
	private String successInd;
	
	/**
	 * 	溢缴款转出金额
	 */
	@ApiModelProperty("溢缴款转出金额")
	@JsonProperty
	private BigDecimal depositAmt;

	/**
	 * 外部交易流水
	 */
	@ApiModelProperty("外部交易流水")
	@JsonProperty
	private String exTxnSeq;

	public String getSuccessInd() {
		return successInd;
	}

	public void setSuccessInd(String successInd) {
		this.successInd = successInd;
	}

	public BigDecimal getDepositAmt() {
		return depositAmt;
	}

	public void setDepositAmt(BigDecimal depositAmt) {
		this.depositAmt = depositAmt;
	}

	public String getExTxnSeq() {
		return exTxnSeq;
	}

	public void setExTxnSeq(String exTxnSeq) {
		this.exTxnSeq = exTxnSeq;
	}

	
	
	
}
