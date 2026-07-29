/** 
 * Project Name:cls-service-api <br/>
 * File Name:TNPWithdrawReq.java <br/>
 * Package Name:cn.sunline.cls.own.service.api.tnp.proto <br/> 
 * Date:2017年7月5日上午10:24:08 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.base.service.api.tnp.proto;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTxnItem;
import cn.sunline.cls.param.enums.LoanRegStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;


import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * <p>放款结果通知请求</p>
 * @version 1.0 2017年7月5日 Zcoup 修改内容:初版
 */
public class TNPWithdrawReq implements Serializable {
    private static final long serialVersionUID = -3232846910524428141L;
	/**
	 * 申请件编号
	 */
	@JsonProperty
	private String applyNo;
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
     * 外部业务订单号
     */
	@JsonProperty
    private String exBizOrderId;

    /**
     * 外部系统流水号
     */
	@JsonProperty
    private String exTxnSeq;

    /**
     * 外部系统
     */
	@JsonProperty
    private String exSystem;

    /**
     * 应还金额
     */
	@JsonProperty
    private BigDecimal unpaidAmt;

    /**
     * 提款日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
	@JsonProperty
    private Date withdrawDate;
    
    /**
     * 提款金额
     */
	@JsonProperty
    private BigDecimal withdrawAmt;

    /**
     * 放款日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
	@JsonProperty
    private Date lendingDate;
    
    /**
     * 放款金额
     */
	@JsonProperty
    private BigDecimal lendingAmt;

    /**
     * 合同可用额度
     */
	@JsonProperty
    private BigDecimal contrOtb;

    /**
     * 放款状态
     */
	@JsonProperty
    private LoanRegStatus loanRegStatus;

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
     * 期供信息
     */
	@JsonProperty
    private List<LoanTxnItem> txnList;

    /**
     * 放款失败原因
     */
	@JsonProperty
    private String failReason;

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

    public Date getWithdrawDate() {
        return withdrawDate;
    }

    public void setWithdrawDate(Date withdrawDate) {
        this.withdrawDate = withdrawDate;
    }

    public Date getLendingDate() {
        return lendingDate;
    }

    public void setLendingDate(Date lendingDate) {
        this.lendingDate = lendingDate;
    }

    public BigDecimal getContrOtb() {
        return contrOtb;
    }

    public void setContrOtb(BigDecimal contrOtb) {
        this.contrOtb = contrOtb;
    }

    public LoanRegStatus getLoanRegStatus() {
        return loanRegStatus;
    }

    public void setLoanRegStatus(LoanRegStatus loanRegStatus) {
        this.loanRegStatus = loanRegStatus;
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

    public String getFailReason() {
        return failReason;
    }

    public void setFailReason(String failReason) {
        this.failReason = failReason;
    }

    public BigDecimal getUnpaidAmt() {
        return unpaidAmt;
    }

    public void setUnpaidAmt(BigDecimal unpaidAmt) {
        this.unpaidAmt = unpaidAmt;
    }

    public String getExTxnSeq() {
        return exTxnSeq;
    }

    public void setExTxnSeq(String exTxnSeq) {
        this.exTxnSeq = exTxnSeq;
    }

	public String getApplyNo() {
		return applyNo;
	}

	public void setApplyNo(String applyNo) {
		this.applyNo = applyNo;
	}

	public BigDecimal getWithdrawAmt() {
		return withdrawAmt;
	}

	public void setWithdrawAmt(BigDecimal withdrawAmt) {
		this.withdrawAmt = withdrawAmt;
	}

	public BigDecimal getLendingAmt() {
		return lendingAmt;
	}

	public void setLendingAmt(BigDecimal lendingAmt) {
		this.lendingAmt = lendingAmt;
	}
}
