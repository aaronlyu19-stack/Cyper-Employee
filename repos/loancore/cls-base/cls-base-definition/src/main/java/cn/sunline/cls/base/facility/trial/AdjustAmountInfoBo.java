package cn.sunline.cls.base.facility.trial;

import java.math.BigDecimal;

import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: Qin Ling
 * @Description:
 * @Date:Create：in 2020/4/24 17:20
 */
@ApiModel(value="余额成分入账分期明细")
public class AdjustAmountInfoBo {

    /**
     * 成分本次试算传入的初始值
     */
	@ApiModelProperty(value="成分本次试算传入的初始值")
    @JsonProperty
    private BigDecimal preValue;

    /**
     * 成分应收金额,计算后的金额
     */
	@ApiModelProperty(value="成分应收金额,计算后的金额")
    @JsonProperty
    private BigDecimal postValue;

    /**
     * 成分本次变动金额
     */
	@ApiModelProperty(value="成分本次变动金额")
    @JsonProperty
    private BigDecimal changeValue;

    /**
     * 剩余金额初始值
     */
	@ApiModelProperty(value="剩余金额初始值")
    @JsonProperty
    private BigDecimal preLeftValue;

    /**
     * 本次入账后成分剩余应还金额
     */
	@ApiModelProperty(value="本次入账后成分剩余应还金额")
    @JsonProperty
    private BigDecimal postLeftValue;

    /**
     * 剩余金额变动值
     */
	@ApiModelProperty(value="剩余金额变动值")
    @JsonProperty
    private BigDecimal changeLeftValue;

    /**
     * 优惠券调减金额
     */
	@ApiModelProperty(value="优惠券调减金额")
    @NotNull(message="优惠券调减金额不能为空")
    @JsonProperty
    private BigDecimal repayCouponDownValue;

    /**
     * 优惠券冲销金额
     */
	@ApiModelProperty(value="优惠券冲销金额")
    @NotNull(message="优惠券冲销金额不能为空")
    @JsonProperty
    private BigDecimal repayCouponReverseValue;

    /**
     * 成分调减金额(负数表示调增)
     */
	@ApiModelProperty(value="成分调减金额(负数表示调增)")
    @NotNull(message="成分调减金额(负数表示调增)不能为空")
    @JsonProperty
    private BigDecimal reduceValue;

    /**
     * 成分实际还款入账金额
     */
	@ApiModelProperty(value="成分实际还款入账金额")
    @NotNull(message="成分实际还款入账金额不能为空")
    @JsonProperty
    private BigDecimal repayValue;

    /**
     * 应返金额初始值
     */
    @ApiModelProperty("应返金额初始值")
    @JsonProperty
    private Integer preRebateValue;

    /**
     * 本次入账后成分应返计算后的金额
     */
    @ApiModelProperty("本次入账后成分应返计算后的金额")
    @JsonProperty
    private Integer postRebateValue;

    /**
     * 应返金额变动值
     */
    @ApiModelProperty("应返金额变动值")
    @JsonProperty
    private Integer changeRebateValue;


    public BigDecimal getPreValue() {
        return preValue;
    }

    public void setPreValue(BigDecimal preValue) {
        this.preValue = preValue;
    }

    public BigDecimal getPostValue() {
        return postValue;
    }

    public void setPostValue(BigDecimal postValue) {
        this.postValue = postValue;
    }

    public BigDecimal getChangeValue() {
        return changeValue;
    }

    public void setChangeValue(BigDecimal changeValue) {
        this.changeValue = changeValue;
    }

    public BigDecimal getPreLeftValue() {
        return preLeftValue;
    }

    public void setPreLeftValue(BigDecimal preLeftValue) {
        this.preLeftValue = preLeftValue;
    }

    public BigDecimal getPostLeftValue() {
        return postLeftValue;
    }

    public void setPostLeftValue(BigDecimal postLeftValue) {
        this.postLeftValue = postLeftValue;
    }

    public BigDecimal getChangeLeftValue() {
        return changeLeftValue;
    }

    public void setChangeLeftValue(BigDecimal changeLeftValue) {
        this.changeLeftValue = changeLeftValue;
    }

    public BigDecimal getRepayCouponDownValue() {
        return repayCouponDownValue;
    }

    public void setRepayCouponDownValue(BigDecimal repayCouponDownValue) {
        this.repayCouponDownValue = repayCouponDownValue;
    }

    public BigDecimal getRepayCouponReverseValue() {
        return repayCouponReverseValue;
    }

    public void setRepayCouponReverseValue(BigDecimal repayCouponReverseValue) {
        this.repayCouponReverseValue = repayCouponReverseValue;
    }

    public BigDecimal getReduceValue() {
        return reduceValue;
    }

    public void setReduceValue(BigDecimal reduceValue) {
        this.reduceValue = reduceValue;
    }

    public BigDecimal getRepayValue() {
        return repayValue;
    }

    public void setRepayValue(BigDecimal repayValue) {
        this.repayValue = repayValue;
    }

    public Integer getPreRebateValue() {
        return preRebateValue;
    }

    public void setPreRebateValue(Integer preRebateValue) {
        this.preRebateValue = preRebateValue;
    }

    public Integer getPostRebateValue() {
        return postRebateValue;
    }

    public void setPostRebateValue(Integer postRebateValue) {
        this.postRebateValue = postRebateValue;
    }

    public Integer getChangeRebateValue() {
        return changeRebateValue;
    }

    public void setChangeRebateValue(Integer changeRebateValue) {
        this.changeRebateValue = changeRebateValue;
    }
}
