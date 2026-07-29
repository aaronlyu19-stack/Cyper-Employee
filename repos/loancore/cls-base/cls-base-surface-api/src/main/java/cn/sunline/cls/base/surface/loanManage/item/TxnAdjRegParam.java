package cn.sunline.cls.base.surface.loanManage.item;

import java.math.BigDecimal;
import java.io.Serializable;

/**
 * <p>
 * TODO 交易调整参数
 * </p>
 * 
 * @version 1.0 2017年3月9日 yangwq 修改内容:初版
 */

public class TxnAdjRegParam implements Serializable {

    private static final long serialVersionUID = 1L;

    private String billNo;

    private Integer currTerm;

    private BigDecimal txnAmt;

    private String txnCode;

    private String applyMemo;
    
    private String bnpType;


    public String getBillNo() {
        return billNo;
    }

 
    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }


    public Integer getCurrTerm() {
		return currTerm;
	}


	public void setCurrTerm(Integer currTerm) {
		this.currTerm = currTerm;
	}


	public BigDecimal getTxnAmt() {
        return txnAmt;
    }

    public void setTxnAmt(BigDecimal txnAmt) {
        this.txnAmt = txnAmt;
    }
    public String getTxnCode() {
        return txnCode;
    }

    public void setTxnCode(String txnCode) {
        this.txnCode = txnCode;
    }

    public String getApplyMemo() {
        return applyMemo;
    }

    public void setApplyMemo(String applyMemo) {
        this.applyMemo = applyMemo;
    }

	public String getBnpType() {
		return bnpType;
	}

	public void setBnpType(String bnpType) {
		this.bnpType = bnpType;
	}
}
