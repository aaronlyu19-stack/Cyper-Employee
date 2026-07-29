/** 
 * Project Name:cls-service-api <br/>
 * File Name:LoanOrderItem.java <br/>
 * Package Name:cn.sunline.cls.own.service.api.comm.loan.proto <br/> 
 * Date:2017年7月6日下午12:29:03 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.feignclient.model.tnq;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;


/**
 * 订单信息
 * @author yxj
 *
 */
public class LoanOrderItemFeign implements Serializable {
    private static final long serialVersionUID = 7189130913015552659L;
    
    /** 
     * 订单编号
     */  
	@JsonProperty
    private String orderId;
	
	/** 
     * 原始订单编号（还款锁分期时的origExtBizOrderId）
     */  
	@JsonProperty
    private String origOrderId;
    
    /** 
     * 订单类型
     */  
	@JsonProperty
    private OrderType orderType;
    
    /** 
     * 订单状态描述
     */  
	@JsonProperty
    private String orderTypeDesc;
    
    /** 
     * 银行卡号
     */  
	@JsonProperty
    private String cardNo;
    
    /** 
     * 订单金额
     */  
	@JsonProperty
    private Integer orderAmt;
    
    /** 
     * 订单日期
     */  
    @JsonFormat(pattern="yyyy-MM-dd", timezone="GMT+8")
	@JsonProperty
    private Date setupDate;
    
    /** 
     * 成交金额
     */  
	@JsonProperty
    private Integer dealAmt;
    
    /** 
     * 成交日期
     */  
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss", timezone="GMT+8")
	@JsonProperty
    private Date dealTime;
    
    /** 
     * 订单状态
     */  
	@JsonProperty
    private OrderStatus orderStatus;
    
    /** 
     * 订单状态描述
     */  
	@JsonProperty
    private String orderStatusDesc;
	
	/** 
     * 锁期供详情
     */  
	@JsonProperty
    private String lockTermDetails;
	
	 /** 
     * 期数
     */  
    @JsonProperty
    private Integer term;
    
    
    /** 
     * 渠道
     */  
    @JsonProperty
    private String channel;
    
    /** 
     * uid
     */  
    @JsonProperty
    private String uid;
    
    /** 
     * 业务类型
     */  
    @JsonProperty
    private String businessType;
    
    /** 
     * 外部订单类型
     */  
    @JsonProperty
    private String extOrderType;
    
    /** 
     * 资金方
     */  
    @JsonProperty
    private String bank;
    /** 
     * 资产
     */  
    @JsonProperty
    private String assetId;

    /**
     * 放款机构
     */
    @JsonProperty
    private String lendFundCode;
    /**
     * 贷款产品
     */
    @JsonProperty
    private String productCd;
    /**
     * 贷款子产品
     */
    @JsonProperty
    private String productSubCd;
    /**
     * 基准利率
     */
    @JsonProperty
    private BigDecimal interestRate;
    /**
     * 客户风险定价
     */
    @JsonProperty
    private BigDecimal riskIntRate;
    /**
     * 资金方靠档利率
     */
    @JsonProperty
    private BigDecimal fundDepIntRate;
    /**
     * 资方成本利率
     */
    @JsonProperty
    private BigDecimal fundCostIntRate;
    /**
     * 借款卡ID
     */
    @JsonProperty
    private String bankCardId;
    /**
     * 对客订单编号
     */
    @JsonProperty
    private String cusOrderNo;
    /**
     * 借据号
     */
    @JsonProperty
    private String billNo;
    /**
     * 贷款本金
     */
    @JsonProperty
    private Integer loanPrin;
    /**
     * 贷款担保费
     */
    @JsonProperty
    private Integer guaranteeFee;

    /**
     * 还款方式
     */
    @JsonProperty
    private RepayMethod repayMethod;
    
    /** 
     * 优惠券信息
     */  
    @JsonProperty
    private String coupInfo;
    /** 
     * 外部业务订单号
     */  
    @JsonProperty
    private String exBizOrderId;
    /** 
     * 返回码
     */  
    @JsonProperty
    private String orderRespCode;
    /** 
     * 返回描述
     */  
    @JsonProperty
    private String orderRespDesc;

    /**
     * 还款信息
     * @return
     */
    @JsonProperty
    private String repayInfo;

    /**
     * 支付渠道
     * @return
     */
    @JsonProperty
    private String payChannel;

    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getOrigOrderId() {
		return origOrderId;
	}

	public void setOrigOrderId(String origOrderId) {
		this.origOrderId = origOrderId;
	}

	public String getLendFundCode() { return lendFundCode; }

    public void setLendFundCode(String lendFundCode) { this.lendFundCode = lendFundCode; }

    public OrderType getOrderType() {
        return orderType;
    }
    
    public void setOrderType(OrderType orderType) {
        this.orderType = orderType;
    }
    
    public String getCardNo() {
        return cardNo;
    }
    
    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }
    
    public Integer getOrderAmt() {
        return orderAmt;
    }
    
    public void setOrderAmt(Integer orderAmt) {
        this.orderAmt = orderAmt;
    }
    
    public Date getSetupDate() {
        return setupDate;
    }
    
    public void setSetupDate(Date setupDate) {
        this.setupDate = setupDate;
    }
    
    public Integer getDealAmt() {
        return dealAmt;
    }
    
    public void setDealAmt(Integer dealAmt) {
        this.dealAmt = dealAmt;
    }
    
    public Date getDealTime() {
        return dealTime;
    }
    
    public void setDealTime(Date dealTime) {
        this.dealTime = dealTime;
    }
    
    public OrderStatus getOrderStatus() {
        return orderStatus;
    }
    
    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }
    
    public String getOrderTypeDesc() {
        return orderTypeDesc;
    }
    
    public void setOrderTypeDesc(String orderTypeDesc) {
        this.orderTypeDesc = orderTypeDesc;
    }
    
    public String getOrderStatusDesc() {
        return orderStatusDesc;
    }
    
    public void setOrderStatusDesc(String orderStatusDesc) {
        this.orderStatusDesc = orderStatusDesc;
    }

    public Integer getTerm() {
        return term;
    }

    public void setTerm(Integer term) {
        this.term = term;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getExtOrderType() {
        return extOrderType;
    }

    public void setExtOrderType(String extOrderType) {
        this.extOrderType = extOrderType;
    }
    
    public String getBank() {
		return bank;
	}

	public void setBank(String bank) {
		this.bank = bank;
	}

	public String getAssetId() {
		return assetId;
	}

	public void setAssetId(String assetId) {
		this.assetId = assetId;
	}

	public String getProductCd() {
		return productCd;
	}

	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}

	public String getProductSubCd() {
		return productSubCd;
	}

	public void setProductSubCd(String productSubCd) {
		this.productSubCd = productSubCd;
	}


	public String getBankCardId() {
		return bankCardId;
	}

	public void setBankCardId(String bankCardId) {
		this.bankCardId = bankCardId;
	}

	public String getCusOrderNo() {
		return cusOrderNo;
	}

	public void setCusOrderNo(String cusOrderNo) {
		this.cusOrderNo = cusOrderNo;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public Integer getLoanPrin() {
		return loanPrin;
	}

	public void setLoanPrin(Integer loanPrin) {
		this.loanPrin = loanPrin;
	}

	public Integer getGuaranteeFee() {
		return guaranteeFee;
	}

	public void setGuaranteeFee(Integer guaranteeFee) {
		this.guaranteeFee = guaranteeFee;
	}

	public String getCoupInfo() {
		return coupInfo;
	}
	
	public String getLockTermDetails() {
		return lockTermDetails;
	}

	public void setLockTermDetails(String lockTermDetails) {
		this.lockTermDetails = lockTermDetails;
	}

	public void setCoupInfo(String coupInfo) {
		this.coupInfo = coupInfo;
	}

	public String getExBizOrderId() {
		return exBizOrderId;
	}

	public void setExBizOrderId(String exBizOrderId) {
		this.exBizOrderId = exBizOrderId;
	}

	public String getOrderRespCode() {
		return orderRespCode;
	}

	public void setOrderRespCode(String orderRespCode) {
		this.orderRespCode = orderRespCode;
	}

	public String getOrderRespDesc() {
		return orderRespDesc;
	}

	public void setOrderRespDesc(String orderRespDesc) {
		this.orderRespDesc = orderRespDesc;
	}
	
	public RepayMethod getRepayMethod() {
		return repayMethod;
	}

	public void setRepayMethod(RepayMethod repayMethod) {
		this.repayMethod = repayMethod;
	}

	public static long getSerialversionuid() {
        return serialVersionUID;
    }

	public BigDecimal getInterestRate() {
		return interestRate;
	}

	public void setInterestRate(BigDecimal interestRate) {
		this.interestRate = interestRate;
	}

	public BigDecimal getRiskIntRate() {
		return riskIntRate;
	}

	public void setRiskIntRate(BigDecimal riskIntRate) {
		this.riskIntRate = riskIntRate;
	}

	public BigDecimal getFundDepIntRate() {
		return fundDepIntRate;
	}

	public void setFundDepIntRate(BigDecimal fundDepIntRate) {
		this.fundDepIntRate = fundDepIntRate;
	}

	public BigDecimal getFundCostIntRate() {
		return fundCostIntRate;
	}

	public void setFundCostIntRate(BigDecimal fundCostIntRate) {
		this.fundCostIntRate = fundCostIntRate;
	}

    public String getRepayInfo() {
        return repayInfo;
    }

    public void setRepayInfo(String repayInfo) {
        this.repayInfo = repayInfo;
    }

    public String getPayChannel() {
        return payChannel;
    }

    public void setPayChannel(String payChannel) {
        this.payChannel = payChannel;
    }
}
