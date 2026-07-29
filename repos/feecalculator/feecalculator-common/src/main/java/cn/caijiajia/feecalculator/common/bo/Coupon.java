package cn.caijiajia.feecalculator.common.bo;

import cn.caijiajia.feecalculator.common.constant.RateType;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Created by qmac on 18/1/30.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Deprecated
public class Coupon {

    private CouponTypeEnum couponTypeEnum;

    private int value;

    private String couponId;

    private String useConditions;

    private Map<RateType, BigDecimal> fixedFeeRate;


    /**
     * coupon  单位是元
     *
     * @return 分值
     */
    public int fenValue() {
        return 100 * this.value;
    }
}
