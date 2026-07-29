package cn.caijiajia.hbloandeal.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 轻资产提额降息切线值
 *
 * @author sjh
 * @date 2021/8/31 8:23 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LightRaiseRateTangent {
    @ApiModelProperty("利率切线")
    private Float assetRate = 0.01f;

    @ApiModelProperty("提额切线")
    private Integer assetLimit = 100;
}
