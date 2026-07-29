package cn.sunline.cls.own.service.api.tfd.proto;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 溢缴款转出请求体
 * @author gaomeiling
 *
 */
@ApiModel("溢缴款转出请求对象")
public class TFDOverPayOutReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户唯一标识
	 */
	@ApiModelProperty("客户唯一标识")
	@NotBlank(message="客户唯一标识不能为空")
	@JsonProperty
	private String uid;
	
	/**
	 * 	溢缴款转出金额
	 */
	@ApiModelProperty("溢缴款转出金额")
	@NotNull(message="溢缴款转出金额不能为空")
	@DecimalMin(value="0", inclusive=false, message="转出金额必须大于0")
	@JsonProperty
	private BigDecimal depositAmt;

	/**
	 * 外部交易流水
	 */
	@ApiModelProperty("外部交易流水")
	@NotBlank(message="外部交易流水号不能为空")
	@JsonProperty
	private String exTxnSeq;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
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
