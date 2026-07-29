/** 
 * Project Name:cls-service-api <br/>
 * File Name:TNQOrderReq.java <br/>
 * Package Name:cn.sunline.cls.own.service.api.tnq.proto <br/> 
 * Date:2017年7月6日上午11:59:13 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.feignclient.model.tnq;

import org.hibernate.validator.constraints.Length;

import cn.sunline.rpc.common.txn.process.ReqInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


public class TNQRepayReqFeign extends ReqInfo {
    private static final long serialVersionUID = 6551306829813418149L;
    
    /** 
     * 入账流水号
     */  
	@JsonProperty
    private String extBizOrderId;
    
   
    /** 
     * 借据编号
     */  
    @Length(max=32)
	@JsonProperty
    private String billNo;


	public String getExtBizOrderId() {
		return extBizOrderId;
	}


	public void setExtBizOrderId(String extBizOrderId) {
		this.extBizOrderId = extBizOrderId;
	}


	public String getBillNo() {
		return billNo;
	}


	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}
    
   
}
