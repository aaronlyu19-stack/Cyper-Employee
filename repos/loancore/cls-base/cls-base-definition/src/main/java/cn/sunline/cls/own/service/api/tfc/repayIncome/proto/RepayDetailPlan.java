package cn.sunline.cls.own.service.api.tfc.repayIncome.proto;

import java.math.BigDecimal;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 入账明细
 */
@ApiModel("入账明细")
public class RepayDetailPlan {


    /**
     * 订单号
     */
	@ApiModelProperty("订单号")
    private String billNo;

    /**
     * 分期号
     */
	@ApiModelProperty("分期号")
    private String stmtNo;
    /**
     * 期次号
     */
	@ApiModelProperty("期次号")
    private Integer stageNo;

    /**
     * 期供流水号
     */
	@ApiModelProperty("期供流水号")
    private String termId;

    /**
     * 总期数
     */
	@ApiModelProperty("总期数")
    private Integer stageTotal;

    /**
     * 本次还款入账成分
     */
	@ApiModelProperty("本次还款入账成分")
    List<String> repayComponents;

    /**
     * 分期本次应还金额
     */
	@ApiModelProperty("分期本次应还金额")
    private BigDecimal repayAmount;

    /**
     * 分期总应还金额
     */
	@ApiModelProperty("分期总应还金额")
    private BigDecimal leftAmount;

    /**
     * 实际还款总金额
     */
	@ApiModelProperty("实际还款总金额")
    private BigDecimal realRepayAmount;

    /**
     * 还款本金
     */
	@ApiModelProperty("还款本金")
    private BigDecimal principle;

    /**
     * 还款手续费
     */
	@ApiModelProperty("还款手续费")
    private  BigDecimal fee;

    /**
     * 还款担保费
     */
	@ApiModelProperty("还款担保费")
    private BigDecimal warrantyFee;

    /**
     * 还款滞纳金
     */
	@ApiModelProperty("还款滞纳金")
    private BigDecimal lateFee;

    /**
     * 还款罚息
     */
	@ApiModelProperty("还款罚息")
    private BigDecimal interest;

    /**
     * 还款服务费
     */
	@ApiModelProperty("还款服务费")
    private BigDecimal merchantFee;

    /**
     * 提前结清手续费
     */
	@ApiModelProperty("提前结清手续费")
    private BigDecimal prepaymentFee;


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

    public BigDecimal getRepayAmount() {
        return repayAmount;
    }

    public void setRepayAmount(BigDecimal repayAmount) {
        this.repayAmount = repayAmount;
    }

    public BigDecimal getLeftAmount() {
        return leftAmount;
    }

    public void setLeftAmount(BigDecimal leftAmount) {
        this.leftAmount = leftAmount;
    }

    public BigDecimal getRealRepayAmount() {
        return realRepayAmount;
    }

    public void setRealRepayAmount(BigDecimal realRepayAmount) {
        this.realRepayAmount = realRepayAmount;
    }

    public BigDecimal getPrinciple() {
        return principle;
    }

    public void setPrinciple(BigDecimal principle) {
        this.principle = principle;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public BigDecimal getWarrantyFee() {
        return warrantyFee;
    }

    public void setWarrantyFee(BigDecimal warrantyFee) {
        this.warrantyFee = warrantyFee;
    }

    public BigDecimal getLateFee() {
        return lateFee;
    }

    public void setLateFee(BigDecimal lateFee) {
        this.lateFee = lateFee;
    }

    public BigDecimal getInterest() {
        return interest;
    }

    public void setInterest(BigDecimal interest) {
        this.interest = interest;
    }

    public BigDecimal getMerchantFee() {
        return merchantFee;
    }

    public void setMerchantFee(BigDecimal merchantFee) {
        this.merchantFee = merchantFee;
    }

    public BigDecimal getPrepaymentFee() {
        return prepaymentFee;
    }

    public void setPrepaymentFee(BigDecimal prepaymentFee) {
        this.prepaymentFee = prepaymentFee;
    }

    public Integer getStageNo() {
        return stageNo;
    }

    public void setStageNo(Integer stageNo) {
        this.stageNo = stageNo;
    }
}
