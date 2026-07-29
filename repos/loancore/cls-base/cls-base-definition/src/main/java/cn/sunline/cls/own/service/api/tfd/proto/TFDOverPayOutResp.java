package cn.sunline.cls.own.service.api.tfd.proto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 溢缴款转出响应体
 * @author gaomeiling
 *
 */
@ApiModel("溢溢缴款转出响应对象")
public class TFDOverPayOutResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 客户唯一标识
	 */
	@ApiModelProperty("客户唯一标识")
	@JsonProperty
	private String uid;
	
	/**
	 * 溢缴款账户号
	 */
	@ApiModelProperty("溢缴款账户号")
	@JsonProperty
	private String acctNo;
	
	/**
	 * 	溢缴款转出金额
	 */
	@ApiModelProperty("溢缴款转出金额")
	@JsonProperty
	private BigDecimal depositAmt;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getAcctNo() {
		return acctNo;
	}

	public void setAcctNo(String acctNo) {
		this.acctNo = acctNo;
	}

	public BigDecimal getDepositAmt() {
		return depositAmt;
	}

	public void setDepositAmt(BigDecimal depositAmt) {
		this.depositAmt = depositAmt;
	}
	
	
	
}
