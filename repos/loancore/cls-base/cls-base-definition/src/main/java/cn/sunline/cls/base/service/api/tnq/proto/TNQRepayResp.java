/** 
 * Project Name:cls-service-api <br/>
 * File Name:TNQOrderResp.java <br/>
 * Package Name:cn.sunline.cls.own.service.api.tnq.proto <br/> 
 * Date:2017年7月6日下午12:25:56 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.base.service.api.tnq.proto;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.base.facility.trial.IncomeOrderTrial;
import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


@ApiModel(value="还款日账查询响应对象")
public class TNQRepayResp extends RespInfo {
    private static final long serialVersionUID = 3551099969796345977L;
    

    
    /** 
     * 入账金额
     */  
    @ApiModelProperty(value="入账金额")
	@JsonProperty
    private BigDecimal amount;
    
    /** 
     * 还款流水号
     */  
    @ApiModelProperty(value="还款流水号")
	@JsonProperty
    private String origExtBizOrderId;
    
    /** 
     * 入账流水号
     */  
    @ApiModelProperty(value="入账流水号")
	@JsonProperty
    private String extBizOrderId;
    
    /** 
     * 还款渠道
     */  
    @ApiModelProperty(value="还款渠道")
	@JsonProperty
    private String channel;
    
   
	private List<IncomeOrderTrial> incomeOrderTrialList;


	public BigDecimal getAmount() {
		return amount;
	}


	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}


	public String getOrigExtBizOrderId() {
		return origExtBizOrderId;
	}


	public void setOrigExtBizOrderId(String origExtBizOrderId) {
		this.origExtBizOrderId = origExtBizOrderId;
	}


	public String getExtBizOrderId() {
		return extBizOrderId;
	}


	public void setExtBizOrderId(String extBizOrderId) {
		this.extBizOrderId = extBizOrderId;
	}


	public String getChannel() {
		return channel;
	}


	public void setChannel(String channel) {
		this.channel = channel;
	}


	public List<IncomeOrderTrial> getIncomeOrderTrialList() {
		return incomeOrderTrialList;
	}


	public void setIncomeOrderTrialList(List<IncomeOrderTrial> incomeOrderTrialList) {
		this.incomeOrderTrialList = incomeOrderTrialList;
	}
	
	
}
