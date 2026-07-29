package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "渐变色")
public class ColorInfo {

    @ApiModelProperty("起始颜色")
    private String startColor;

    @ApiModelProperty("中间颜色")
    private String centerColor;

    @ApiModelProperty("结束颜色")
    private String endColor;
}
