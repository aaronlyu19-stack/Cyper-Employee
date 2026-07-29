package cn.sunline.cls.own.batch.dataRecon.kafka.bo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @program: cls-parent
 * @description:
 * @author: moruihai
 * @create: 2022-05-18 20:20
 **/
@Data
public class FilegwItemBo {
    // 订单号
    private String orderId;
    // 分期
    private Integer stageNo;
    //订单状态
    private String loanStatus;
    // 分期状态(“LENDING”U|未到期，“PAY_OFF”S|已还款，“OVERDUE”O|已逾期)
    private String termStatus;
    // 应还款日 yyyyMMdd
    private Date repayDate;
    // 实际还款日
    private Date paidOutDate;
    // 应还金额
    private BigDecimal schdTotAmout;
    //应还本金
    private BigDecimal schdPrin;
    //应还利息
    private BigDecimal schdInt;
    //应还罚息
    private BigDecimal schdPen;
    //应还费用金额
    private BigDecimal schdFee;
    //应还违约金
    private BigDecimal schdFeeAmt2;

    //应还提前结清手续费
    private BigDecimal schdPreFeeAmt;

    //已还本金
    private BigDecimal paidPrin;
    //已还利息
    private BigDecimal paidInt;
    //已还罚息
    private BigDecimal paidPen;
    //已还费用金额
    private BigDecimal paidFee;
    //已还违约金
    private BigDecimal paidFeeAmt2;

    private BigDecimal paidPreFeeAmt;

    private String bank;

    private String assetId;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Integer getStageNo() {
        return stageNo;
    }

    public void setStageNo(Integer stageNo) {
        this.stageNo = stageNo;
    }

    public String getLoanStatus() {
        return loanStatus;
    }

    public void setLoanStatus(String loanStatus) {
        this.loanStatus = loanStatus;
    }

    public String getTermStatus() {
        return termStatus;
    }

    public void setTermStatus(String termStatus) {
        this.termStatus = termStatus;
    }

    public Date getRepayDate() {
        return repayDate;
    }

    public void setRepayDate(Date repayDate) {
        this.repayDate = repayDate;
    }

    public Date getPaidOutDate() {
        return paidOutDate;
    }

    public void setPaidOutDate(Date paidOutDate) {
        this.paidOutDate = paidOutDate;
    }

    public BigDecimal getSchdTotAmout() {
        return schdTotAmout;
    }

    public void setSchdTotAmout(BigDecimal schdTotAmout) {
        this.schdTotAmout = schdTotAmout;
    }

    public BigDecimal getSchdPrin() {
        return schdPrin;
    }

    public void setSchdPrin(BigDecimal schdPrin) {
        this.schdPrin = schdPrin;
    }

    public BigDecimal getSchdInt() {
        return schdInt;
    }

    public void setSchdInt(BigDecimal schdInt) {
        this.schdInt = schdInt;
    }

    public BigDecimal getSchdPen() {
        return schdPen;
    }

    public void setSchdPen(BigDecimal schdPen) {
        this.schdPen = schdPen;
    }

    public BigDecimal getSchdFee() {
        return schdFee;
    }

    public void setSchdFee(BigDecimal schdFee) {
        this.schdFee = schdFee;
    }

    public BigDecimal getSchdFeeAmt2() {
        return schdFeeAmt2;
    }

    public void setSchdFeeAmt2(BigDecimal schdFeeAmt2) {
        this.schdFeeAmt2 = schdFeeAmt2;
    }

    public BigDecimal getSchdPreFeeAmt() {
        return schdPreFeeAmt;
    }

    public void setSchdPreFeeAmt(BigDecimal schdPreFeeAmt) {
        this.schdPreFeeAmt = schdPreFeeAmt;
    }

    public BigDecimal getPaidPrin() {
        return paidPrin;
    }

    public void setPaidPrin(BigDecimal paidPrin) {
        this.paidPrin = paidPrin;
    }

    public BigDecimal getPaidInt() {
        return paidInt;
    }

    public void setPaidInt(BigDecimal paidInt) {
        this.paidInt = paidInt;
    }

    public BigDecimal getPaidPen() {
        return paidPen;
    }

    public void setPaidPen(BigDecimal paidPen) {
        this.paidPen = paidPen;
    }

    public BigDecimal getPaidFee() {
        return paidFee;
    }

    public void setPaidFee(BigDecimal paidFee) {
        this.paidFee = paidFee;
    }

    public BigDecimal getPaidFeeAmt2() {
        return paidFeeAmt2;
    }

    public void setPaidFeeAmt2(BigDecimal paidFeeAmt2) {
        this.paidFeeAmt2 = paidFeeAmt2;
    }

    public BigDecimal getPaidPreFeeAmt() {
        return paidPreFeeAmt;
    }

    public void setPaidPreFeeAmt(BigDecimal paidPreFeeAmt) {
        this.paidPreFeeAmt = paidPreFeeAmt;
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
}
