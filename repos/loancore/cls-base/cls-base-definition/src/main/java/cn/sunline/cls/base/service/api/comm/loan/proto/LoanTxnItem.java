/** 
 * Project Name:cls-service-api <br/>
 * File Name:TxnItem.java <br/>
 * Package Name:cn.sunline.cls.own.service.api.comm.loan.proto <br/> 
 * Date:2017年7月5日上午11:14:51 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.base.service.api.comm.loan.proto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * <p>交易对象</p>
 * @version 1.0 2017年7月5日 Zcoup 修改内容:初版
 */
public class LoanTxnItem implements Serializable {
    private static final long serialVersionUID = 8348404100279428256L;
    
    /** 
     * 交易码
     */  
	@JsonProperty
    private String txnCode;
    
    /** 
     * 交易描述
     */  
	@JsonProperty
    private String txnDesc;
    
    /** 
     * 交易金额
     */  
	@JsonProperty
    private BigDecimal txnAmt;
    
    /** 
     * 交易日期
     */  
    @JsonFormat(pattern="yyyy-MM-dd", timezone="GMT+8")
	@JsonProperty
    private Date txnDate;
    
    public String getTxnCode() {
        return txnCode;
    }
    
    public void setTxnCode(String txnCode) {
        this.txnCode = txnCode;
    }
    
    public String getTxnDesc() {
        return txnDesc;
    }
    
    public void setTxnDsc(String txnDesc) {
        this.txnDesc = txnDesc;
    }
    
    public BigDecimal getTxnAmt() {
        return txnAmt;
    }
    
    public void setTxnAmt(BigDecimal txnAmt) {
        this.txnAmt = txnAmt;
    }
    
    public Date getTxnDate() {
        return txnDate;
    }
    
    public void setTxnDate(Date txnDate) {
        this.txnDate = txnDate;
    }
    
}
