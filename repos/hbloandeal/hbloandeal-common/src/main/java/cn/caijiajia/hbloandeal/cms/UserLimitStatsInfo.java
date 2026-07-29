package cn.caijiajia.hbloandeal.cms;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * Created by Terry on 2019/11/13.
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "用户额度汇总信息")
public class UserLimitStatsInfo {
    @ApiModelProperty("用户可用额度, 已格式化")
    private String totalAvailableLimit;

    @ApiModelProperty("用户轻资产可用额度, 已格式化")
    private String lightTotalAvailableLimit;

    @ApiModelProperty("用户轻资产加重资产额度")
    private String lightAndHeavyAvailableLimit;
}
