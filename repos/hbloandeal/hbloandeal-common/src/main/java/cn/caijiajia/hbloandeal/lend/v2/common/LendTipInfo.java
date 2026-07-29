package cn.caijiajia.hbloandeal.lend.v2.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author shehong
 * @date 2019/11/25
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendTipInfo {
    @ApiModelProperty("实时提示")
    private String realTimeTip;
    @ApiModelProperty("toast提示")
    private String toastTip;
    @ApiModelProperty("提交或点击完成按钮时金额提示栏提示")
    private String sumbitTip;
    @ApiModelProperty("失焦提示")
    private String blurTip;
}
