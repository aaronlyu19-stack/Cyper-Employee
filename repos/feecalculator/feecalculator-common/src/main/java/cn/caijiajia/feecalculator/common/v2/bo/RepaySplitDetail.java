package cn.caijiajia.feecalculator.common.v2.bo;

import cn.caijiajia.feecalculator.common.v2.resp.repay.AssetSplitDetails;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RepayTrialOrderResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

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

    @ApiModelProperty("还款试算结果，以bank-assetId分组")
    private Map<String, AssetSplitDetails> repayTrialAssetDetails;

}
