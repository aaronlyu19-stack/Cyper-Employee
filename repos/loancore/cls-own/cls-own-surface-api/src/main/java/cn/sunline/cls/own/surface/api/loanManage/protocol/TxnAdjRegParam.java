package cn.sunline.cls.own.surface.api.loanManage.protocol;

import java.io.Serializable;
import java.math.BigDecimal;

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

    private Integer termNo;

    private BigDecimal txnAmt;

    private String txnCode;

    private String applyMemo;
    
    private String bnpType;

    /**
     * @see cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjRegParam#billNo
     * @return billNo
     */
    public String getBillNo() {
        return billNo;
    }

    /**
     * @see cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjRegParam#billNo
     * @param billNo
     */
    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    /**
     * @see cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjRegParam#termNo
     * @return termNo
     */
    public Integer getTermNo() {
        return termNo;
    }

    /**
     * @see cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjRegParam#termNo
     * @param termNo
     */
    public void setTermNo(Integer termNo) {
        this.termNo = termNo;
    }

    /**
     * @see cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjRegParam#txnAmt
     * @return txnAmt
     */
    public BigDecimal getTxnAmt() {
        return txnAmt;
    }

    /**
     * @see cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjRegParam#txnAmt
     * @param txnAmt
     */
    public void setTxnAmt(BigDecimal txnAmt) {
        this.txnAmt = txnAmt;
    }

    /**
     * @see cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjRegParam#txnCode
     * @return txnCode
     */
    public String getTxnCode() {
        return txnCode;
    }

    /**
     * @see cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjRegParam#txnCode
     * @param txnCode
     */
    public void setTxnCode(String txnCode) {
        this.txnCode = txnCode;
    }

    /**
     * @see cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjRegParam#applyMemo
     * @return applyMemo
     */
    public String getApplyMemo() {
        return applyMemo;
    }

    /**
     * @see cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjRegParam#applyMemo
     * @param applyMemo
     */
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
