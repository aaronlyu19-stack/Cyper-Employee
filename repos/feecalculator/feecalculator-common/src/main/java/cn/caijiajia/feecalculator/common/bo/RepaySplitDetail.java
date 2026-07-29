package cn.caijiajia.feecalculator.common.bo;

import cn.caijiajia.feecalculator.common.resp.repay.RepayTrialOrderResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2019/8/21 11:22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepaySplitDetail {

    @ApiModelProperty(value = "用户需支付金额")
    private Integer realRepayAmount;

    @ApiModelProperty(value = "溢缴款还款金额")
    private Integer overRepayAmount;

    @ApiModelProperty(value = "优惠券信息")
    private DiscountCoupon coupon;

    @ApiModelProperty(value = "优惠券减免金额")
    private Integer couponDownAmount;

    @ApiModelProperty("还款试算结果列表")
    private List<RepayTrialOrderResp> repayTrialOrderResps;

}
