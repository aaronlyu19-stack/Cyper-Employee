package cn.caijiajia.feecalculator.common.v2.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zhangxin
 * @date 2020-10-22 10:10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssetOrderResps {

    @ApiModelProperty(value = "订单号")
    private String stageOrderNo;

    @ApiModelProperty("账期")
    private String billCycle;

    @ApiModelProperty("还款分期明细")
    private List<AssetPlanResps> assetPlanResps;

}
