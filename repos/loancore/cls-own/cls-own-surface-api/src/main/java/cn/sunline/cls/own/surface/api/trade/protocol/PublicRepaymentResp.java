package cn.sunline.cls.own.surface.api.trade.protocol;

import java.io.Serializable;
import java.math.BigDecimal;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayReg;

public class PublicRepaymentResp implements Serializable {

    private static final long serialVersionUID = 5488484651959755480L;

    private ClsRepayReg clsRepayReg;

    private ClsLoan clsLoan;
    
    private ClsLoanReg clsLoanReg;
    
//    private ClsCustCard clsCustCard;
//
//	public ClsCustCard getClsCustCard() {
//		return clsCustCard;
//	}
//
//	public void setClsCustCard(ClsCustCard clsCustCard) {
//		this.clsCustCard = clsCustCard;
//	}
	/**
     * 外部交易流水号
     */
    private String exBankFlowNo;

    /**
     * 对公还款金额
     */
    private String txnAmt;

    /** 
     * 入账金额
     */  
    private String postAmt;
    
    /** 
     * 流水记录的剩余金额
     */  
    private String freeAmt;

    /**
     * 减免罚息
     */
    private BigDecimal reducePenalty;

    /**
     * 减免滞纳金
     */
    private BigDecimal reduceLateFee;

    /**
     * 减免罚金
     */
    private BigDecimal reduceMulct;

    public ClsRepayReg getClsRepayReg() {
        return clsRepayReg;
    }

    public void setClsRepayReg(ClsRepayReg clsRepayReg) {
        this.clsRepayReg = clsRepayReg;
    }

    public ClsLoan getClsLoan() {
        return clsLoan;
    }

    public void setClsLoan(ClsLoan clsLoan) {
        this.clsLoan = clsLoan;
    }

    public String getExBankFlowNo() {
        return exBankFlowNo;
    }

    public void setExBankFlowNo(String exBankFlowNo) {
        this.exBankFlowNo = exBankFlowNo;
    }

    public String getTxnAmt() {
        return txnAmt;
    }

    public void setTxnAmt(String txnAmt) {
        this.txnAmt = txnAmt;
    }

    public String getPostAmt() {
        return postAmt;
    }

    public void setPostAmt(String postAmt) {
        this.postAmt = postAmt;
    }

    public String getFreeAmt() {
        return freeAmt;
    }

    public void setFreeAmt(String freeAmt) {
        this.freeAmt = freeAmt;
    }

    public BigDecimal getReducePenalty() {
        return reducePenalty;
    }

    public void setReducePenalty(BigDecimal reducePenalty) {
        this.reducePenalty = reducePenalty;
    }

    public BigDecimal getReduceLateFee() {
        return reduceLateFee;
    }

    public void setReduceLateFee(BigDecimal reduceLateFee) {
        this.reduceLateFee = reduceLateFee;
    }

    public BigDecimal getReduceMulct() {
        return reduceMulct;
    }

    public void setReduceMulct(BigDecimal reduceMulct) {
        this.reduceMulct = reduceMulct;
    }

    public ClsLoanReg getClsLoanReg() {
		return clsLoanReg;
	}
	public void setClsLoanReg(ClsLoanReg clsLoanReg) {
		this.clsLoanReg = clsLoanReg;
	}
	

}
