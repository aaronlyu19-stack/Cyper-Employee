package cn.caijiajia.feecalculator.common.v2.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhangxin
 * @date 2020-10-22 10:26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssetPlanResps {

    @ApiModelProperty("分期号")
    private String stagePlanNo;

    @ApiModelProperty("期数")
    private Integer stageNo;

}
