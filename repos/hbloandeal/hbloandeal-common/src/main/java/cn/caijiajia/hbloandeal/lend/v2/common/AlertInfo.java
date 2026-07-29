package cn.caijiajia.hbloandeal.lend.v2.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 提示框信息；
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertInfo {

    @ApiModelProperty("确认框标题")
    private String title;

    @ApiModelProperty("确认框信息")
    private String message;

    @ApiModelProperty("客户端埋点")
    private String trackName;

    @ApiModelProperty("成功按钮信息")
    private ConfirmInfo.PositiveInfo positiveInfo;
}
