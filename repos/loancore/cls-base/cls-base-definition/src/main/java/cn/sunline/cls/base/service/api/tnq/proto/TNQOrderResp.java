/** 
 * Project Name:cls-service-api <br/>
 * File Name:TNQOrderResp.java <br/>
 * Package Name:cn.sunline.cls.own.service.api.tnq.proto <br/> 
 * Date:2017年7月6日下午12:25:56 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.base.service.api.tnq.proto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanOrderItem;
import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 支付订单流水查询--返回
 * <p>Title:TNQOrderResp</p>
 * <p>Description:   </p>
 * @author yxj
 * @date   2020年4月29日
 */
@ApiModel("支付订单流水查询响应对象")
public class TNQOrderResp extends RespInfo {
    private static final long serialVersionUID = 3551099969796345977L;
    
    /** 
     * 订单集合
     */ 
    @ApiModelProperty("订单集合")
	@JsonProperty
    private List<LoanOrderItem> orderList;

    /**
     * 还款提前结清减免金额
     */
    private Integer earlySettleAmt;

    /**
     * 页码
     */  
    @ApiModelProperty("页码")
	@JsonProperty
    private Integer page;
    
    /** 
     * 每页条数
     */  
    @ApiModelProperty("每页条数")
	@JsonProperty
    private Integer size;
    
    /** 
     * 总数据条数
     */  
    @ApiModelProperty("总数据条数")
	@JsonProperty
    private Integer totalData;
    
    /** 
     * 总分页页数
     */  
    @ApiModelProperty("总分页页数")
	@JsonProperty
    private Integer totalPage;
    
    public List<LoanOrderItem> getOrderList() {
        return orderList;
    }
    
    public void setOrderList(List<LoanOrderItem> orderList) {
        this.orderList = orderList;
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
    
    public Integer getTotalData() {
        return totalData;
    }

    public void setTotalData(Integer totalData) {
        this.totalData = totalData;
    }
    
    public Integer getTotalPage() {
        return totalPage;
    }
    
    public void setTotalPage(Integer totalPage) {
        this.totalPage = totalPage;
    }

    public Integer getEarlySettleAmt() {
        return earlySettleAmt;
    }

    public void setEarlySettleAmt(Integer earlySettleAmt) {
        this.earlySettleAmt = earlySettleAmt;
    }
}
