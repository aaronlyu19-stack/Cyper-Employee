package cn.caijiajia.feecalculator.common.bo;

import lombok.Data;

@Data
@Deprecated
public class CouponUseConditions {

    private String redeemAmtMaxLimit;

    private String discountRatio;

    private String fixedRate;
}
