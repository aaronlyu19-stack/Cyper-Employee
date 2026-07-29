package cn.sunline.cls.own.service.api.tfc.repayIncome.proto;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: Qin Ling
 * @Description: 入账明细
 * @Date:Create：in 2020/4/24 16:58
 */
@ApiModel("入账明细")
public class IncomeOrderTrial {

    /**
     * 借据号
     */
	@ApiModelProperty("借据号")
    @NotBlank(message="借据号不能为空")
    @JsonProperty
    private String billNo;

    /**
     * 借款总期数
     */
    @JsonProperty
    private Integer loanTerm;

    /**
     * 账期
     */
	@ApiModelProperty("账期")
    @JsonProperty
    private String stmtNo;

    /**
     * 订单应还总金额（应还）
     */
	@ApiModelProperty("订单应还总金额（应还")
    @NotNull(message="订单应还总金额（应还）不能为空")
    @JsonProperty
    private BigDecimal amount;

    /**
     * 剩余应还金额
     */
	@ApiModelProperty("剩余应还金额")
    @NotNull(message="剩余应还金额不能为空")
    @JsonProperty
    private BigDecimal leftAmount;

    /**
     * 订单总还款金额（实际）
     */
	@ApiModelProperty("订单总还款金额（实际")
    @NotNull(message="订单总还款金额（实际）不能为空")
    @JsonProperty
    private BigDecimal repayAmount;


    /**
     * 提前结清减免金额
     */
	@ApiModelProperty("提前结清减免金额")
    @JsonProperty
    private BigDecimal earlySettleAmount;

    /**
     * 入账分期明细
     */
	@ApiModelProperty("入账分期明细")
    @JsonProperty
    @NotNull(message="入账分期明细不能为空")
    @Valid
    private List<IncomePlanTrial> incomePlanTrialList;

    /**
     * 上次结息时间(核心计算非入参)
     */
    @JsonProperty
    private Date lastSettleDate;
    /**
     * 上次结息时间后已还利息(核心计算非入参)
     */
    @JsonProperty
    private Integer lastSettlePaidInt;
    /**
     * 上次结息时间后已还利息(核心计算非入参)
     */
    @JsonProperty
    private Integer lastSettlePaidGuarFee;
    /**
     * 还款交易模式
     */
    @JsonProperty
    private String repayTxnModel;
    /**
     * 本次结息时间
     */
    @JsonProperty
    private Date currentSettleDate;
    /**
     * 协商还款入账分期明细
     */
    @ApiModelProperty("协商还款入账分期明细")
    @JsonProperty
    @Valid
    private List<IncomeNegotiatePlanTrial> incomeNegotiatePlanTrialList;

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public String getStmtNo() {
        return stmtNo;
    }

    public BigDecimal getEarlySettleAmount() {
        return earlySettleAmount;
    }

    public void setEarlySettleAmount(BigDecimal earlySettleAmount) {
        this.earlySettleAmount = earlySettleAmount;
    }

    public void setStmtNo(String stmtNo) {
        this.stmtNo = stmtNo;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getLeftAmount() {
        return leftAmount;
    }

    public void setLeftAmount(BigDecimal leftAmount) {
        this.leftAmount = leftAmount;
    }

    public BigDecimal getRepayAmount() {
        return repayAmount;
    }

    public void setRepayAmount(BigDecimal repayAmount) {
        this.repayAmount = repayAmount;
    }

    public List<IncomePlanTrial> getIncomePlanTrialList() {
        return incomePlanTrialList;
    }

    public void setIncomePlanTrialList(List<IncomePlanTrial> incomePlanTrialList) {
        this.incomePlanTrialList = incomePlanTrialList;
    }

    public Integer getLoanTerm() {
        return loanTerm;
    }

    public void setLoanTerm(Integer loanTerm) {
        this.loanTerm = loanTerm;
    }

    public Date getLastSettleDate() {
        return lastSettleDate;
    }

    public void setLastSettleDate(Date lastSettleDate) {
        this.lastSettleDate = lastSettleDate;
    }

    public Integer getLastSettlePaidInt() {
        return lastSettlePaidInt;
    }

    public void setLastSettlePaidInt(Integer lastSettlePaidInt) {
        this.lastSettlePaidInt = lastSettlePaidInt;
    }

    public Integer getLastSettlePaidGuarFee() {
        return lastSettlePaidGuarFee;
    }

    public void setLastSettlePaidGuarFee(Integer lastSettlePaidGuarFee) {
        this.lastSettlePaidGuarFee = lastSettlePaidGuarFee;
    }

    public List<IncomeNegotiatePlanTrial> getIncomeNegotiatePlanTrialList() {
        return incomeNegotiatePlanTrialList;
    }

    public void setIncomeNegotiatePlanTrialList(List<IncomeNegotiatePlanTrial> incomeNegotiatePlanTrialList) {
        this.incomeNegotiatePlanTrialList = incomeNegotiatePlanTrialList;
    }

    public String getRepayTxnModel() {
        return repayTxnModel;
    }

    public void setRepayTxnModel(String repayTxnModel) {
        this.repayTxnModel = repayTxnModel;
    }

    public Date getCurrentSettleDate() {
        return currentSettleDate;
    }

    public void setCurrentSettleDate(Date currentSettleDate) {
        this.currentSettleDate = currentSettleDate;
    }
}
