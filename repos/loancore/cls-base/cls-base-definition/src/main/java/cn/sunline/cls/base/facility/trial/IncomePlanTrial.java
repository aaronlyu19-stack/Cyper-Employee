package cn.sunline.cls.base.facility.trial;

import cn.sunline.cls.param.constants.ShuHeBucketConstants;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Map;

/**
 * @Author: Qin Ling
 * @Description: 入账分期明细
 * @Date:Create：in 2020/4/24 17:01
 */
@ApiModel(value="入账分期明细")
public class IncomePlanTrial {

    /**
     * 期供流水号
     */
    @JsonProperty
    @ApiModelProperty(value="期供流水号")
    private String termId;

    /**
     * 账期
     */
    @JsonProperty
    @ApiModelProperty(value="账期")
    private String stmtNo;

    /**
     * 订单应还总金额（应还)
     */
    @JsonProperty
    @ApiModelProperty(value="订单应还总金额（应还)")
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
    @ApiModelProperty(value="订单总还款金额（实际")
    private BigDecimal repayAmount;

    /**
     * 入账分期明细
     */
    @JsonProperty
    @ApiModelProperty(value="入账分期明细")
    private Map<String,AdjustAmountInfoBo> adjustAmountInfoMap;

    /**
     * 余额子成分入账分期明细
     * @see ShuHeBucketConstants
     */
    @ApiModelProperty("余额子成分入账分期明细")
    @JsonProperty
    @Valid
    private Map<String, AdjustAmountInfoBo> subAdjustAmountInfoMap;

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

    public Map<String, AdjustAmountInfoBo> getSubAdjustAmountInfoMap() {
        return subAdjustAmountInfoMap;
    }

    public void setSubAdjustAmountInfoMap(Map<String, AdjustAmountInfoBo> subAdjustAmountInfoMap) {
        this.subAdjustAmountInfoMap = subAdjustAmountInfoMap;
    }
}
