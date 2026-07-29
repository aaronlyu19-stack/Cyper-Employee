/** 
 * Project Name:cls-service-api <br/>
 * File Name:TNPRepayReq.java <br/>
 * Package Name:cn.sunline.cls.own.service.api.tnp.proto <br/> 
 * Date:2017年7月5日上午10:27:05 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.base.service.api.tnp.proto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTxnItem;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;


import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * <p>还款结果通知请求</p>
 * @version 1.0 2017年7月5日 Zcoup 修改内容:初版
 */
public class TNPRepayReq implements Serializable {
    private static final long serialVersionUID = 4214468626881995628L;
	/**
	 * 申请件编号
	 */
	@JsonProperty
	private String applyNo;
    /**
     * 外部交易流水号
     */  
	@JsonProperty
    private String exTxnSeq;
    
    /** 
     * 外部业务订单号
     */  
	@JsonProperty
    private String exBizOrderId;
    
    /** 
     * 外部系统
     */  
	@JsonProperty
    private String exSystem;
    
    /** 
     * 借据号
     */  
	@JsonProperty
    private String billNo;
    
    /** 
     * 合同编号
     */  
	@JsonProperty
    private String contrNo;

    /**
     * 未还金额
     */
	@JsonProperty
    private BigDecimal unpaidAmt;
    
    /** 
     * 还款金额
     */  
	@JsonProperty
    private BigDecimal txnAmt;
    
    /** 
     * 还款日期
     */  
	@JsonProperty
    private Date txnDate;
    
    /** 
     * 可用额度
     */  
	@JsonProperty
    private BigDecimal contrOtb;
    
    /** 
     * 支付订单类型
     */  
	@JsonProperty
    private OrderType orderType;
    
    public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	/** 
     * 支付订单状态
     */  
	@JsonProperty
    private OrderStatus orderStatus;
    
    /** 
     * 借据转态
     */  
	@JsonProperty
    private LoanStatus loanStatus;
    
    /** 
     * 推送时间
     */  
	@JsonProperty
    private Date pushTime;
    
    /** 
     * 期供信息
     */  
	@JsonProperty
    private List<LoanTermItem> termList;
    
    /** 
     * 交易列表
     */  
	@JsonProperty
    private List<LoanTxnItem> txnList;
    
    public String getExTxnSeq() {
        return exTxnSeq;
    }
    
    public void setExTxnSeq(String exTxnSeq) {
        this.exTxnSeq = exTxnSeq;
    }
    
    public String getExBizOrderId() {
        return exBizOrderId;
    }
    
    public void setExBizOrderId(String exBizOrderId) {
        this.exBizOrderId = exBizOrderId;
    }
    
    public String getExSystem() {
        return exSystem;
    }
    
    public void setExSystem(String exSystem) {
        this.exSystem = exSystem;
    }
    
    public String getBillNo() {
        return billNo;
    }
    
    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }
    
    public String getContrNo() {
        return contrNo;
    }
    
    public void setContrNo(String contrNo) {
        this.contrNo = contrNo;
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
    
    public BigDecimal getContrOtb() {
        return contrOtb;
    }
    
    public void setContrOtb(BigDecimal contrOtb) {
        this.contrOtb = contrOtb;
    }
    
    public OrderStatus getOrderStatus() {
        return orderStatus;
    }
    
    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }
    
    public LoanStatus getLoanStatus() {
        return loanStatus;
    }
    
    public void setLoanStatus(LoanStatus loanStatus) {
        this.loanStatus = loanStatus;
    }
    
    public Date getPushTime() {
        return pushTime;
    }
    
    public void setPushTime(Date pushTime) {
        this.pushTime = pushTime;
    }
    
    public List<LoanTermItem> getTermList() {
        return termList;
    }
    
    public void setTermList(List<LoanTermItem> termList) {
        this.termList = termList;
    }
    
    public List<LoanTxnItem> getTxnList() {
        return txnList;
    }
    
    public void setTxnList(List<LoanTxnItem> txnList) {
        this.txnList = txnList;
    }

	public BigDecimal getUnpaidAmt() {
		return unpaidAmt;
	}

	public void setUnpaidAmt(BigDecimal unpaidAmt) {
		this.unpaidAmt = unpaidAmt;
	}

	public String getApplyNo() {
		return applyNo;
	}

	public void setApplyNo(String applyNo) {
		this.applyNo = applyNo;
	}
}
