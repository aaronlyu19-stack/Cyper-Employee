package cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2;

import java.util.List;

/**
 * 优惠券使用条件
 * @author wangtaotao
 */
public class UseCondition {

    /**
     * 还款折扣券折扣比例 如打3折，为30
     */
    private Integer discountRatioValue;

    /**
     * 还款折扣券最大抵扣金额，单位为元
     */
    private Integer redeemAmtMaxLimit;

    /**
     * 可使用的业务类型
     */
    private List<String> applyToBizTypes;

    public Integer getDiscountRatioValue() {
        return discountRatioValue;
    }

    public void setDiscountRatioValue(Integer discountRatioValue) {
        this.discountRatioValue = discountRatioValue;
    }

    public Integer getRedeemAmtMaxLimit() {
        return redeemAmtMaxLimit;
    }

    public void setRedeemAmtMaxLimit(Integer redeemAmtMaxLimit) {
        this.redeemAmtMaxLimit = redeemAmtMaxLimit;
    }

    public List<String> getApplyToBizTypes() {
        return applyToBizTypes;
    }

    public void setApplyToBizTypes(List<String> applyToBizTypes) {
        this.applyToBizTypes = applyToBizTypes;
    }
}