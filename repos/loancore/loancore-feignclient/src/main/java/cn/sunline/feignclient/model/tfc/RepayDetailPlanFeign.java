package cn.sunline.feignclient.model.tfc;

import java.util.List;

/**
 * 入账明细
 */
public class RepayDetailPlanFeign {


    /**
     * 订单号
     */
    private String billNo;

    /**
     * 分期号
     */
    private String stmtNo;
    /**
     * 期次号
     */
    private Integer stageNo;

    /**
     * 期供流水号
     */
    private String termId;

    /**
     * 总期数
     */
    private Integer stageTotal;

    /**
     * 本次还款入账成分
     */
    List<String> repayComponents;

    /**
     * 分期本次应还金额
     */
    private Integer repayAmount;

    /**
     * 分期总应还金额
     */
    private Integer leftAmount;

    /**
     * 实际还款总金额
     */
    private Integer realRepayAmount;

    /**
     * 还款本金
     */
    private Integer principle;

    /**
     * 还款手续费
     */
    private  Integer fee;

    /**
     * 还款担保费
     */
    private Integer warrantyFee;

    /**
     * 还款滞纳金
     */
    private Integer lateFee;

    /**
     * 还款罚息
     */
    private Integer interest;

    /**
     * 还款服务费
     */
    private Integer merchantFee;

    /**
     * 提前结清手续费
     */
    private Integer prepaymentFee;


    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public String getStmtNo() {
        return stmtNo;
    }

    public void setStmtNo(String stmtNo) {
        this.stmtNo = stmtNo;
    }

    public String getTermId() {
        return termId;
    }

    public void setTermId(String termId) {
        this.termId = termId;
    }

    public Integer getStageTotal() {
        return stageTotal;
    }

    public void setStageTotal(Integer stageTotal) {
        this.stageTotal = stageTotal;
    }

    public List<String> getRepayComponents() {
        return repayComponents;
    }

    public void setRepayComponents(List<String> repayComponents) {
        this.repayComponents = repayComponents;
    }

    public Integer getRepayAmount() {
        return repayAmount;
    }

    public void setRepayAmount(Integer repayAmount) {
        this.repayAmount = repayAmount;
    }

    public Integer getLeftAmount() {
        return leftAmount;
    }

    public void setLeftAmount(Integer leftAmount) {
        this.leftAmount = leftAmount;
    }

    public Integer getRealRepayAmount() {
        return realRepayAmount;
    }

    public void setRealRepayAmount(Integer realRepayAmount) {
        this.realRepayAmount = realRepayAmount;
    }

    public Integer getPrinciple() {
        return principle;
    }

    public void setPrinciple(Integer principle) {
        this.principle = principle;
    }

    public Integer getFee() {
        return fee;
    }

    public void setFee(Integer fee) {
        this.fee = fee;
    }

    public Integer getWarrantyFee() {
        return warrantyFee;
    }

    public void setWarrantyFee(Integer warrantyFee) {
        this.warrantyFee = warrantyFee;
    }

    public Integer getLateFee() {
        return lateFee;
    }

    public void setLateFee(Integer lateFee) {
        this.lateFee = lateFee;
    }

    public Integer getInterest() {
        return interest;
    }

    public void setInterest(Integer interest) {
        this.interest = interest;
    }

    public Integer getMerchantFee() {
        return merchantFee;
    }

    public void setMerchantFee(Integer merchantFee) {
        this.merchantFee = merchantFee;
    }

    public Integer getPrepaymentFee() {
        return prepaymentFee;
    }

    public void setPrepaymentFee(Integer prepaymentFee) {
        this.prepaymentFee = prepaymentFee;
    }

    public Integer getStageNo() {
        return stageNo;
    }

    public void setStageNo(Integer stageNo) {
        this.stageNo = stageNo;
    }
}
