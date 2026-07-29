package cn.caijiajia.hbloandeal.bo.preloan;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 预借款T0加载页配置信息
 *
 * @author gyk
 * @date 2022/8/29 4:09 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanT0Bo {

    //标题
    private String title;

    //底部按钮
    private ButtonInfo buttonInfo;

    //路由链接
    private String mPassRouteUrl;

    //借款金额文案
    private String lendAmountKey;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ButtonInfo{

        @ApiModelProperty("链接")
        private String url;

        @ApiModelProperty("文案")
        private String text;

        @ApiModelProperty("是否置灰")
        private Boolean enable;

    }


}
