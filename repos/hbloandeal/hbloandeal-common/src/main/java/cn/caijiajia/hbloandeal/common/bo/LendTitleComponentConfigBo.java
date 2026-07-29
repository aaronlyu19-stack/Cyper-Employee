package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("试算页头部组件相关配置")
public class LendTitleComponentConfigBo {

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("客服文案")
    private String customerServiceText;

    @ApiModelProperty("客服跳转链接")
    private String customerServiceUrl;
}
