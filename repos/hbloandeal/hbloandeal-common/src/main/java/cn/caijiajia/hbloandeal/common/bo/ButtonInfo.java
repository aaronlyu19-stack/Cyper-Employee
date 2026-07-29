package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.common.constant.AnimationTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "按钮信息")
public class ButtonInfo {

    @ApiModelProperty("按钮光效类型")
    private AnimationTypeEnum animationType;

    @ApiModelProperty("按钮标题")
    private String buttonTitle;

    @ApiModelProperty("按钮背景渐变色")
    private ColorInfo backgroundColor;

    @ApiModelProperty("跳转地址")
    private String jumpUrl;
}
