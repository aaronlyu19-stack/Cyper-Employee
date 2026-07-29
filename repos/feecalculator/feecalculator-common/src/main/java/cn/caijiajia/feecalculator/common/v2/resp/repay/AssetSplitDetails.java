package cn.caijiajia.feecalculator.common.v2.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zhangxin
 * @date 2020-10-22 10:07
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssetSplitDetails {

    @ApiModelProperty(value = "银行卡需支付金额")
    private Integer cardRepayAmount;

    @ApiModelProperty(value = "溢缴款还款金额")
    private Integer overRepayAmount;

    @ApiModelProperty(value = "优惠券减免金额")
    private Integer couponDownAmount;

    @ApiModelProperty(value = "还款订单明细")
    private List<AssetOrderResps> assetOrderResps;


}
