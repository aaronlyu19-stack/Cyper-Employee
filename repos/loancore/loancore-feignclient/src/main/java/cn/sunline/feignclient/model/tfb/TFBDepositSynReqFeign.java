package cn.sunline.feignclient.model.tfb;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 * 溢缴款转出回调请求体
 * @author gaomeiling
 *
 */
public class TFBDepositSynReqFeign extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户唯一标识
	 */
	@NotBlank(message="客户唯一标识不能为空")
	@JsonProperty
	private String uid;
	
	/**
	 * 	溢缴款转出金额
	 */
	@NotNull(message="溢缴款转出金额不能为空")
	@DecimalMin(value="0", inclusive=false, message="转出金额必须大于0")
	@JsonProperty
	private Integer depositAmt;

	/**
	 * 外部交易流水
	 */
	@NotBlank(message="外部交易流水号不能为空")
	@JsonProperty
	private String exTxnSeq;
	
	/**
	 * 返回码
	 */
	@NotBlank(message="返回码不能为空")
	@JsonProperty
	private String respCode;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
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

	public String getRespCode() {
		return respCode;
	}

	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}
	
	

}
