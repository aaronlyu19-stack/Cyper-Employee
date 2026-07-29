package cn.caijiajia.feecalculator.common.v2.bo;

import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author zhangxin
 * @date 2019-09-16 16:16
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DiscountCoupon {

    private CouponTypeEnum couponTypeEnum;

    @ApiModelProperty("优惠券金额，对于还款利息直减券，单位是分，对于还款利息折扣券，85折，传85")
    private int value;

    private String couponId;

    @ApiModelProperty("优惠券剩余可用金额,单位分")
    private int leftValue;
}
