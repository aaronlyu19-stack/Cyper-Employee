/** 
 * Project Name:cls-service-api <br/>
 * File Name:TNQOrderResp.java <br/>
 * Package Name:cn.sunline.cls.own.service.api.tnq.proto <br/> 
 * Date:2017年7月6日下午12:25:56 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.feignclient.model.tnq;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;



public class TNQRepayRespFeign extends RespInfo {
    private static final long serialVersionUID = 3551099969796345977L;
    

    
    /** 
     * 入账金额
     */  
	@JsonProperty
    private Integer amount;
    
    /** 
     * 还款流水号
     */  
	@JsonProperty
    private String origExtBizOrderId;
    
    /** 
     * 入账流水号
     */  
	@JsonProperty
    private String extBizOrderId;
    
    /** 
     * 还款渠道
     */  
	@JsonProperty
    private String channel;
    
   
	private List<IncomeOrderTrialFeign> incomeOrderTrialList;


	public Integer getAmount() {
		return amount;
	}


	public void setAmount(Integer amount) {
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


	public List<IncomeOrderTrialFeign> getIncomeOrderTrialList() {
		return incomeOrderTrialList;
	}


	public void setIncomeOrderTrialList(List<IncomeOrderTrialFeign> incomeOrderTrialList) {
		this.incomeOrderTrialList = incomeOrderTrialList;
	}
	
	
}
