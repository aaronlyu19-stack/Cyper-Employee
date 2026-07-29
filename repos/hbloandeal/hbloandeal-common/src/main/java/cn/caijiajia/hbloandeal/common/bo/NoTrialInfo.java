package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "还享花APP首页V2-未过审")
public class NoTrialInfo {

    @ApiModelProperty("主文案")
    private String primaryText;

    @ApiModelProperty("副文案")
    private String secondaryText;

    @ApiModelProperty("按钮文案")
    private String buttonText;

    @ApiModelProperty("按钮跳转链接")
    private String jumpUrl;

    @ApiModelProperty("按钮类型")
    private String animationType;

    @ApiModelProperty("按钮背景颜色")
    private ColorInfo backgroundColor;


}
