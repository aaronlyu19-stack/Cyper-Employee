package cn.sunline.cls.base.facility.trial;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeNegotiatePlanTrial;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.Valid;

/**
 * @Author: Qin Ling
 * @Description: 入账明细
 * @Date:Create：in 2020/4/24 16:58
 */
@ApiModel(value="入账明细")
public class IncomeOrderTrial {

    /**
     * 借据号
     */
    @JsonProperty
    @ApiModelProperty(value="借据号")
    private String billNo;

    /**
     * 账期
     */
    @JsonProperty
    @ApiModelProperty(value="账期")
    private String stmtNo;

    /**
     * 订单应还总金额（应还）
     */
    @JsonProperty
    @ApiModelProperty(value="订单应还总金额（应还")
    private BigDecimal amount;

    /**
     * 剩余应还金额
     */
    @JsonProperty
    @ApiModelProperty(value="剩余应还金额")
    private BigDecimal leftAmount;

    /**
     * 订单总还款金额（实际）
     */
    @JsonProperty
    @ApiModelProperty(value="订单总还款金额（实际）")
    private BigDecimal repayAmount;


    /**
     * 提前结清减免金额
     */
    @JsonProperty
    @ApiModelProperty(value="提前结清减免金额")
    private BigDecimal earlySettleAmount;

    /**
     * 入账分期明细
     */
    @JsonProperty
    @ApiModelProperty(value="入账分期明细")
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
