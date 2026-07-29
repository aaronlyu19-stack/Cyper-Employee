package cn.sunline.cls.own.service.api.tfc.repayIncome.proto;

import java.math.BigDecimal;
import java.util.Map;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.sunline.cls.param.constants.ShuHeBucketConstants;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: Qin Ling
 * @Description: 入账分期明细
 * @Date:Create：in 2020/4/24 17:01
 */
@ApiModel("入账分期明细")
public class IncomePlanTrial {

    /**
     * 期供流水号
     */
	@ApiModelProperty("期供流水号")
    @JsonProperty
    @NotBlank(message = "期供流水号不能为空")
    private String termId;

    @ApiModelProperty("分期号")
    @JsonProperty
    private String termNo;

    /**
     * 账期
     */
	@ApiModelProperty("账期")
    @JsonProperty
    private String stmtNo;

    /**
     * 订单应还总金额（应还)
     */
	@ApiModelProperty("订单应还总金额（应还)")
    @JsonProperty
    @NotNull(message = "订单应还总金额（应还）不能为空")
    private BigDecimal amount;

    /**
     * 剩余应还金额
     */
	@ApiModelProperty("剩余应还金额")
    @JsonProperty
    @NotNull(message = "剩余应还金额不能为空")
    private BigDecimal leftAmount;

    /**
     * 订单总还款金额（实际）
     */
	@ApiModelProperty("订单总还款金额（实际")
    @JsonProperty
    @NotNull(message = "订单总还款金额（实际）不能为空")
    private BigDecimal repayAmount;

    /**
     * 分期还款方式
     * @see cn.caijiajia.feecalculator.common.constant.RepaySceneEnum
     */
    @ApiModelProperty("分期还款方式")
    @JsonProperty
    private String repayScene;

    /**
     * 余额成分入账分期明细
     */
	@ApiModelProperty("余额成分入账分期明细")
    @JsonProperty
    @Valid
    @NotNull(message = "余额成分入账分期明细不能为空")
    private Map<String,AdjustAmountInfoBo> adjustAmountInfoMap;
    /**
     * 余额子成分入账分期明细
     * @see ShuHeBucketConstants
     */
	@ApiModelProperty("余额子成分入账分期明细")
    @JsonProperty
    @Valid
    private Map<String,AdjustAmountInfoBo> subAdjustAmountInfoMap;

    public String getTermId() {
        return termId;
    }

    public void setTermId(String termId) {
        this.termId = termId;
    }

    public String getStmtNo() {
        return stmtNo;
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

    public Map<String, AdjustAmountInfoBo> getAdjustAmountInfoMap() {
        return adjustAmountInfoMap;
    }

    public void setAdjustAmountInfoMap(Map<String, AdjustAmountInfoBo> adjustAmountInfoMap) {
        this.adjustAmountInfoMap = adjustAmountInfoMap;
    }

    public String getTermNo() {
        return termNo;
    }

    public void setTermNo(String termNo) {
        this.termNo = termNo;
    }

    public String getRepayScene() {
        return repayScene;
    }

    public void setRepayScene(String repayScene) {
        this.repayScene = repayScene;
    }

    public Map<String, AdjustAmountInfoBo> getSubAdjustAmountInfoMap() {
        return subAdjustAmountInfoMap;
    }

    public void setSubAdjustAmountInfoMap(Map<String, AdjustAmountInfoBo> subAdjustAmountInfoMap) {
        this.subAdjustAmountInfoMap = subAdjustAmountInfoMap;
    }
}
