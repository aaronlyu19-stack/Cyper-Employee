package cn.caijiajia.hbloandeal.lend.v3;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendCouponFeatureHubSparklingResponse {

    @ApiModelProperty("文案")
    private String message;

    @ApiModelProperty("按钮名称")
    private String buttonName;

}
