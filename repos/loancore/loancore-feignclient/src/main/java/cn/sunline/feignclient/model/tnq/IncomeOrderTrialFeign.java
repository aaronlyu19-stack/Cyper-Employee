package cn.sunline.feignclient.model.tnq;

import java.util.Date;
import java.util.List;

import cn.sunline.feignclient.model.tfc.IncomeNegotiatePlanTrialFeign;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.Valid;

/**
 * @Author: Qin Ling
 * @Description: 入账明细
 * @Date:Create：in 2020/4/24 16:58
 */
public class IncomeOrderTrialFeign {

    /**
     * 借据号
     */
    @JsonProperty
    private String billNo;

    /**
     * 账期
     */
    @JsonProperty
    private String stmtNo;

    /**
     * 订单应还总金额（应还）
     */
    @JsonProperty
    private Integer amount;

    /**
     * 剩余应还金额
     */
    @JsonProperty
    private Integer leftAmount;

    /**
     * 订单总还款金额（实际）
     */
    @JsonProperty
    private Integer repayAmount;


    /**
     * 提前结清减免金额
     */
    @JsonProperty
    private Integer earlySettleAmount;

    /**
     * 入账分期明细
     */
    @JsonProperty
    private List<IncomePlanTrialFeign> incomePlanTrialList;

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
    private List<IncomeNegotiatePlanTrialFeign> incomeNegotiatePlanTrialList;

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public String getStmtNo() {
        return stmtNo;
    }

    public Integer getEarlySettleAmount() {
        return earlySettleAmount;
    }

    public void setEarlySettleAmount(Integer earlySettleAmount) {
        this.earlySettleAmount = earlySettleAmount;
    }

    public void setStmtNo(String stmtNo) {
        this.stmtNo = stmtNo;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public Integer getLeftAmount() {
        return leftAmount;
    }

    public void setLeftAmount(Integer leftAmount) {
        this.leftAmount = leftAmount;
    }

    public Integer getRepayAmount() {
        return repayAmount;
    }

    public void setRepayAmount(Integer repayAmount) {
        this.repayAmount = repayAmount;
    }

    public List<IncomePlanTrialFeign> getIncomePlanTrialList() {
        return incomePlanTrialList;
    }

    public void setIncomePlanTrialList(List<IncomePlanTrialFeign> incomePlanTrialList) {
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

    public List<IncomeNegotiatePlanTrialFeign> getIncomeNegotiatePlanTrialList() {
        return incomeNegotiatePlanTrialList;
    }

    public void setIncomeNegotiatePlanTrialList(List<IncomeNegotiatePlanTrialFeign> incomeNegotiatePlanTrialList) {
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
