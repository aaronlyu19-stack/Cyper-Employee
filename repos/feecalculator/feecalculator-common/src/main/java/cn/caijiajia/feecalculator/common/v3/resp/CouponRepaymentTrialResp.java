package cn.caijiajia.feecalculator.common.v3.resp;

import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author zhangxin
 * @date 2020-12-15 10:34
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CouponRepaymentTrialResp {

    @ApiModelProperty("优惠券")
    private RepayCoupon coupon;

    @ApiModelProperty("试算详情")
    private RepaymentTrialRespV3 repaymentTrialRespV3;
}
