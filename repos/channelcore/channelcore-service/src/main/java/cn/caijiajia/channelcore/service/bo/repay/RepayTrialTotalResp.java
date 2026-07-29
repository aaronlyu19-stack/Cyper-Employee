package cn.caijiajia.channelcore.service.bo.repay;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;

/*
* 包含总还款明细金额的试算信息
* */
public class RepayTrialTotalResp extends RepayTrialResp {
    private int totalPrincipal;

    private int totalFee;

    private int totalWarrantyFee;

    private int totalLateFee;

    private int totalInterest;

    private int totalEarlySettleFee;

    /**
     * 总的资产管理咨询费
     */
    private int totalAmcFee;

    public int getTotalPrincipal() {
        return totalPrincipal;
    }

    public void setTotalPrincipal(int totalPrincipal) {
        this.totalPrincipal = totalPrincipal;
    }

    public int getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(int totalFee) {
        this.totalFee = totalFee;
    }

    public int getTotalWarrantyFee() {
        return totalWarrantyFee;
    }

    public void setTotalWarrantyFee(int totalWarrantyFee) {
        this.totalWarrantyFee = totalWarrantyFee;
    }

    public int getTotalLateFee() {
        return totalLateFee;
    }

    public void setTotalLateFee(int totalLateFee) {
        this.totalLateFee = totalLateFee;
    }

    public int getTotalInterest() {
        return totalInterest;
    }

    public void setTotalInterest(int totalInterest) {
        this.totalInterest = totalInterest;
    }

    public int getTotalEarlySettleFee() {
        return totalEarlySettleFee;
    }

    public void setTotalEarlySettleFee(int totalEarlySettleFee) {
        this.totalEarlySettleFee = totalEarlySettleFee;
    }

    public int getTotalAmcFee() {
        return totalAmcFee;
    }

    public void setTotalAmcFee(int totalAmcFee) {
        this.totalAmcFee = totalAmcFee;
    }
}
