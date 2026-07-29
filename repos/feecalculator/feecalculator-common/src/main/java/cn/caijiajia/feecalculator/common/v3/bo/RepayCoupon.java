package cn.caijiajia.feecalculator.common.v3.bo;

import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author zhangxin
 * @date 2019-09-16 16:16
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepayCoupon {

    private CouponTypeEnum couponType;

    @ApiModelProperty("优惠券面额，对于还款利息直减券，单位是分")
    private Integer maxValue;

    @ApiModelProperty("折扣券利率，85折，传85")
    private String rate;

    private String couponId;

    @ApiModelProperty("优惠券剩余可用金额,单位分")
    private Integer leftValue;
}
