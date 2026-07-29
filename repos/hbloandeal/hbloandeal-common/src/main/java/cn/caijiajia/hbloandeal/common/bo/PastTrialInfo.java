package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "还享花APP首页V2-过审")
public class PastTrialInfo {

    @ApiModelProperty("主文案")
    private String primaryText;

    @ApiModelProperty("副文案")
    private String secondaryText;

    @ApiModelProperty("按钮列表")
    private List<ButtonInfo> buttonList;

}
