package cn.sunline.feignclient.model.tfc;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: Qin Ling
 * @Description: 撤销入账明细
 * @Date:Create：in 2020/4/24 16:58
 */
public class IncomeOrderRevokeTrialFeign {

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
     * 订单总还款金额（实际）
     */
    @NotNull(message="订单总还款金额（实际）不能为空")
    @DecimalMin(value="0", inclusive=false, message="订单总还款金额（实际）必须大于0")
    @JsonProperty
    private Integer repayAmount;


    /**
     * 入账分期明细
     */
    @JsonProperty
    @NotNull(message="分期入账分期明细不能为空")
    @Valid
    private List<IncomePlanRevokeTrialFeign> incomePlanRevokeTrial;

    /**
     * 协商还款撤销入账分期明细
     */
    @ApiModelProperty(value="协商还款撤销入账分期明细")
    @JsonProperty
    @Valid
    private List<IncomeNegotiatePlanRevokeTrialFeign> incomeNegotiatePlanRevokeTrial;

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

    public Integer getRepayAmount() {
        return repayAmount;
    }

    public void setRepayAmount(Integer repayAmount) {
        this.repayAmount = repayAmount;
    }

	public List<IncomePlanRevokeTrialFeign> getIncomePlanRevokeTrial() {
		return incomePlanRevokeTrial;
	}

	public void setIncomePlanRevokeTrial(
			List<IncomePlanRevokeTrialFeign> incomePlanRevokeTrial) {
		this.incomePlanRevokeTrial = incomePlanRevokeTrial;
	}

    public List<IncomeNegotiatePlanRevokeTrialFeign> getIncomeNegotiatePlanRevokeTrial() {
        return incomeNegotiatePlanRevokeTrial;
    }

    public void setIncomeNegotiatePlanRevokeTrial(List<IncomeNegotiatePlanRevokeTrialFeign> incomeNegotiatePlanRevokeTrial) {
        this.incomeNegotiatePlanRevokeTrial = incomeNegotiatePlanRevokeTrial;
    }
}
