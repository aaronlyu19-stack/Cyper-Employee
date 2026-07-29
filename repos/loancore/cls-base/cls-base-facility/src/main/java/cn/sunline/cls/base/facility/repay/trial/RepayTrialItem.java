package cn.sunline.cls.base.facility.repay.trial;

import java.math.BigDecimal;

public class RepayTrialItem {

    /**
     * 当期本金
     */
    private BigDecimal ctdAmt;
    /**
     * 应还本金
     */
    private BigDecimal schdAmt;

    /**
     * 当期利息
     */
    private BigDecimal ctdInt;

    /**
     * 应还利息
     */
    private BigDecimal schdInt;

    /**
     * 当期罚息
     */
    private BigDecimal ctdPen;

    /**
     * 当期应收费用
     */
    private BigDecimal ctdFeeAmt;

    /**
     * 多还金额
     */
    private BigDecimal moreAmt;

    /**
     * 总欠款
     */
    private BigDecimal ctdSumAmt;

    /**
     *是否逾期
     */
    private String isOver;

    /**
     *还款金额
     */
    private BigDecimal trialAmt;

    /**
     * 是否部分还清
     * @return
     */
    private String  isSettlePart;
    
    
    /**
     *应收罚金
     */
    private BigDecimal ctdMulctFee;
    
    /**
     *应收罚金
     */
    private BigDecimal overDueInt;


    public BigDecimal getOverDueInt() {
		return overDueInt;
	}

	public void setOverDueInt(BigDecimal overDueInt) {
		this.overDueInt = overDueInt;
	}

	public BigDecimal getCtdAmt() {
        return ctdAmt;
    }

    public void setCtdAmt(BigDecimal ctdAmt) {
        this.ctdAmt = ctdAmt;
    }

    public BigDecimal getSchdAmt() {
        return schdAmt;
    }

    public void setSchdAmt(BigDecimal schdAmt) {
        this.schdAmt = schdAmt;
    }

    public BigDecimal getCtdInt() {
        return ctdInt;
    }

    public void setCtdInt(BigDecimal ctdInt) {
        this.ctdInt = ctdInt;
    }

    public BigDecimal getSchdInt() {
        return schdInt;
    }

    public void setSchdInt(BigDecimal schdInt) {
        this.schdInt = schdInt;
    }

    public BigDecimal getCtdPen() {
        return ctdPen;
    }

    public void setCtdPen(BigDecimal ctdPen) {
        this.ctdPen = ctdPen;
    }

    public BigDecimal getCtdSumAmt() {
        return ctdSumAmt;
    }

    public void setCtdSumAmt(BigDecimal ctdSumAmt) {
        this.ctdSumAmt = ctdSumAmt;
    }

    public BigDecimal getCtdFeeAmt() {
        return ctdFeeAmt;
    }

    public void setCtdFeeAmt(BigDecimal ctdFeeAmt) {
        this.ctdFeeAmt = ctdFeeAmt;
    }

    public BigDecimal getMoreAmt() {
        return moreAmt;
    }

    public void setMoreAmt(BigDecimal moreAmt) {
        this.moreAmt = moreAmt;
    }

    public String getIsOver() {
        return isOver;
    }

    public void setIsOver(String isOver) {
        this.isOver = isOver;
    }

    public BigDecimal getTrialAmt() {
        return trialAmt;
    }

    public void setTrialAmt(BigDecimal trialAmt) {
        this.trialAmt = trialAmt;
    }

    public String getIsSettlePart() {
        return isSettlePart;
    }

    public void setIsSettlePart(String isSettlePart) {
        this.isSettlePart = isSettlePart;
    }

	public BigDecimal getCtdMulctFee() {
		return ctdMulctFee;
	}

	public void setCtdMulctFee(BigDecimal ctdMulctFee) {
		this.ctdMulctFee = ctdMulctFee;
	}
    
}
