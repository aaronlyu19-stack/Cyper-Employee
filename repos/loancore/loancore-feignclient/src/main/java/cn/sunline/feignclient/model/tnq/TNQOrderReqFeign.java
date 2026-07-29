/** 
 * Project Name:cls-service-api <br/>
 * File Name:TNQOrderReq.java <br/>
 * Package Name:cn.sunline.cls.own.service.api.tnq.proto <br/> 
 * Date:2017年7月6日上午11:59:13 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.feignclient.model.tnq;

import java.util.Date;
import java.util.List;

import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonFormat;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;


import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * <p>支付订单流水查询--请求</p>
 * @version 1.0 2017年7月6日 Zcoup 修改内容:初版
 */
public class TNQOrderReqFeign extends ReqInfo {
    private static final long serialVersionUID = 6551306829813418149L;
    
    /** 
     * 客户编号
     */  
    @Length(max=36)
	@JsonProperty
    private String uid;
    
    /** 
     * 外部业务流水号
     */
    @Length(max=64)
	@JsonProperty
    private String exBizOrderId;
    
    /** 
     * 合同号
     */  
    @Length(max=32)
	@JsonProperty
    private String contrNo;
    
    /** 
     * 借据编号集合
     */
	@JsonProperty
    private List<String> billNoList;

    /**
     * 对客订单编号
     */
    @JsonProperty
    private List<String>cusOrderNoList;

    /** 
     * 订单编号
     */  
	@JsonProperty
    private String orderId;
    
    /** 
     * 外部交易流水号
     */
	@JsonProperty
    private String exTxnSeq;
    
    /** 
     * 外部系统
     */  
    @Length(max=32)
	@JsonProperty
    private String exSystem;
    
    /** 
     * 订单类型
     */  
	@JsonProperty
    private List<OrderType> orderType;
    
    /** 
     * 订单状态
     */  
	@JsonProperty
    private List<OrderStatus> orderStatus;
    
    /** 
     * 起始日期
     */  
    @JsonFormat(pattern="yyyy-MM-dd" ,timezone="GMT+8")
	@JsonProperty
    private Date begDate;
    
    /** 
     * 截止日期
     */  
    @JsonFormat(pattern="yyyy-MM-dd" ,timezone="GMT+8")
	@JsonProperty
    private Date endDate;
    
    /** 
     * 页码
     */  
	@JsonProperty
    private Integer page;
    
    /** 
     * 每页条数
     */  
	@JsonProperty
    private Integer size;
    
    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getContrNo() {
        return contrNo;
    }
    
    public void setContrNo(String contrNo) {
        this.contrNo = contrNo;
    }


    public List<String> getBillNoList() {
        return billNoList;
    }

    public void setBillNoList(List<String> billNoList) {
        this.billNoList = billNoList;
    }

    public List<String> getCusOrderNoList() {
        return cusOrderNoList;
    }

    public void setCusOrderNoList(List<String> cusOrderNo) {
        this.cusOrderNoList = cusOrderNo;
    }

    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    
    public String getExTxnSeq() {
        return exTxnSeq;
    }
    
    public void setExTxnSeq(String exTxnSeq) {
        this.exTxnSeq = exTxnSeq;
    }
    
    public String getExSystem() {
        return exSystem;
    }
    
    public void setExSystem(String exSystem) {
        this.exSystem = exSystem;
    }
    
    public List<OrderType> getOrderType() {
        return orderType;
    }
    
    public void setOrderType(List<OrderType> orderType) {
        this.orderType = orderType;
    }
    
    public List<OrderStatus> getOrderStatus() {
        return orderStatus;
    }
    
    public void setOrderStatus(List<OrderStatus> orderStatus) {
        this.orderStatus = orderStatus;
    }
    
    public Date getBegDate() {
        return begDate;
    }
    
    public void setBegDate(Date begDate) {
        this.begDate = begDate;
    }
    
    public Date getEndDate() {
        return endDate;
    }
    
    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }
    
    public Integer getPage() {
        return page;
    }
    
    public void setPage(Integer page) {
        this.page = page;
    }
    
    public Integer getSize() {
        return size;
    }
    
    public void setSize(Integer size) {
        this.size = size;
    }

	public String getExBizOrderId() {
		return exBizOrderId;
	}

	public void setExBizOrderId(String exBizOrderId) {
		this.exBizOrderId = exBizOrderId;
	}
    
}
