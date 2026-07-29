package cn.sunline.feignclient.model.tfc;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 协商还款撤销入账分期明细
 *
 * @author wangtaotao
 */

@ApiModel(value="协商还款撤销入账分期明细")
public class IncomeNegotiatePlanRevokeTrialFeign {

    /**
     * 期数
     */
	@ApiModelProperty(value="期数")
    @JsonProperty
    @NotNull(message = "期数不能为空")
    private Integer termNo;

    /**
     * 分期应还总金额（应还)
     */
    @ApiModelProperty("分期应还总金额（应还)")
    @JsonProperty
    @NotNull(message = "分期应还总金额（应还）不能为空")
    private Integer amount;

    /**
     * 分期剩余应还金额
     */
    @ApiModelProperty("分期剩余应还金额")
    @JsonProperty
    @NotNull(message = "分期剩余应还金额不能为空")
    private Integer leftAmount;

    /**
     * 分期单总还款金额（实际）
     */
    @ApiModelProperty("分期单总还款金额（实际")
    @JsonProperty
    @NotNull(message = "分期单总还款金额（实际）不能为空")
    private Integer repayAmount;

    public Integer getTermNo() {
        return termNo;
    }

    public void setTermNo(Integer termNo) {
        this.termNo = termNo;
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
}
