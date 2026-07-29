package cn.sunline.feignclient.model.tfc;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @Author: Qin Ling
 * @Description:
 * @Date:Create：in 2020/4/24 17:20
 */
public class AdjustAmountInfoBoFeign {

    /**
     * 成分本次试算传入的初始值
     */
    @JsonProperty
    private Integer preValue;

    /**
     * 成分应收金额,计算后的金额
     */
    @JsonProperty
    private Integer postValue;

    /**
     * 成分本次变动金额
     */
    @JsonProperty
    private Integer changeValue;

    /**
     * 剩余金额初始值
     */
    @JsonProperty
    private Integer preLeftValue;

    /**
     * 本次入账后成分剩余应还金额
     */
    @JsonProperty
    private Integer postLeftValue;

    /**
     * 剩余金额变动值
     */
    @JsonProperty
    private Integer changeLeftValue;

    /**
     * 优惠券调减金额
     */
    @JsonProperty
    private Integer repayCouponDownValue;

    /**
     * 优惠券冲销金额
     */
    @JsonProperty
    private Integer repayCouponReverseValue;

    /**
     * 成分调减金额(负数表示调增)
     */
    @JsonProperty
    private Integer reduceValue;

    /**
     * 成分实际还款入账金额
     */
    @JsonProperty
    private Integer repayValue;

    /**
     * 应返金额初始值
     */
    @JsonProperty
    private Integer preRebateValue;

    /**
     * 本次入账后成分应返计算后的金额
     */
    @JsonProperty
    private Integer postRebateValue;

    /**
     * 应返金额变动值
     */
    @JsonProperty
    private Integer changeRebateValue;


    public Integer getPreValue() {
        return preValue;
    }

    public void setPreValue(Integer preValue) {
        this.preValue = preValue;
    }

    public Integer getPostValue() {
        return postValue;
    }

    public void setPostValue(Integer postValue) {
        this.postValue = postValue;
    }

    public Integer getChangeValue() {
        return changeValue;
    }

    public void setChangeValue(Integer changeValue) {
        this.changeValue = changeValue;
    }

    public Integer getPreLeftValue() {
        return preLeftValue;
    }

    public void setPreLeftValue(Integer preLeftValue) {
        this.preLeftValue = preLeftValue;
    }

    public Integer getPostLeftValue() {
        return postLeftValue;
    }

    public void setPostLeftValue(Integer postLeftValue) {
        this.postLeftValue = postLeftValue;
    }

    public Integer getChangeLeftValue() {
        return changeLeftValue;
    }

    public void setChangeLeftValue(Integer changeLeftValue) {
        this.changeLeftValue = changeLeftValue;
    }

    public Integer getRepayCouponDownValue() {
        return repayCouponDownValue;
    }

    public void setRepayCouponDownValue(Integer repayCouponDownValue) {
        this.repayCouponDownValue = repayCouponDownValue;
    }

    public Integer getRepayCouponReverseValue() {
        return repayCouponReverseValue;
    }

    public void setRepayCouponReverseValue(Integer repayCouponReverseValue) {
        this.repayCouponReverseValue = repayCouponReverseValue;
    }

    public Integer getReduceValue() {
        return reduceValue;
    }

    public void setReduceValue(Integer reduceValue) {
        this.reduceValue = reduceValue;
    }

    public Integer getRepayValue() {
        return repayValue;
    }

    public void setRepayValue(Integer repayValue) {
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
