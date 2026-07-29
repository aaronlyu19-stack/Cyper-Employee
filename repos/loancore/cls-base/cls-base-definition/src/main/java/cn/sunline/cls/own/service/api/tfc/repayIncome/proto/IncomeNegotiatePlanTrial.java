package cn.sunline.cls.own.service.api.tfc.repayIncome.proto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 协商还款入账分期明细
 *
 * @author wangtaotao
 */
@ApiModel("入账分期明细")
public class IncomeNegotiatePlanTrial {


    @ApiModelProperty("分期号")
    @JsonProperty
    @NotNull(message = "分期号不能为空")
    private Integer termNo;

    /**
     * 分期应还总金额（应还)
     */
    @ApiModelProperty("分期应还总金额（应还)")
    @JsonProperty
    @NotNull(message = "分期应还总金额（应还）不能为空")
    private BigDecimal amount;

    /**
     * 分期剩余应还金额
     */
    @ApiModelProperty("分期剩余应还金额")
    @JsonProperty
    @NotNull(message = "分期剩余应还金额不能为空")
    private BigDecimal leftAmount;

    /**
     * 分期单总还款金额（实际）
     */
    @ApiModelProperty("分期单总还款金额（实际")
    @JsonProperty
    @NotNull(message = "分期单总还款金额（实际）不能为空")
    private BigDecimal repayAmount;

    public Integer getTermNo() {
        return termNo;
    }

    public void setTermNo(Integer termNo) {
        this.termNo = termNo;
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
}
