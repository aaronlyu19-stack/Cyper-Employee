package cn.sunline.cls.base.service.api.tnq.proto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 溢缴款查询响应体
 * 
 * @author gaomeiling
 *
 */
@ApiModel("溢缴款查询响应对象")
public class TNQDepositResp extends RespInfo {
    private static final long serialVersionUID = 3551099969796345977L;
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
	 * 	溢缴款金额
	 */
    @ApiModelProperty("溢缴款金额")
	@JsonProperty
	private BigDecimal currBal;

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

	public BigDecimal getCurrBal() {
		return currBal;
	}

	public void setCurrBal(BigDecimal currBal) {
		this.currBal = currBal;
	}
	
    
}
