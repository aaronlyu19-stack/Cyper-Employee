package cn.caijiajia.hbloandeal.lend.v2.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 确认框信息；
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmInfo {


    @ApiModelProperty("确认框相关标题")
    private String title;

    @ApiModelProperty("是否是强制阻断类型")
    private Boolean force;

    @ApiModelProperty("确认框相关信息")
    private String message;

    @ApiModelProperty("拒绝按钮信息")
    private NegativeInfo negativeInfo;

    @ApiModelProperty("成功按钮信息")
    private PositiveInfo positiveInfo;


    @ApiModelProperty("客户端埋点")
    private String trackName;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NegativeInfo {


        @ApiModelProperty("按钮文本")
        private String text;

        @ApiModelProperty("按钮跳转url")
        private String url;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PositiveInfo {

        @ApiModelProperty("按钮文本")
        private String text;

        @ApiModelProperty("按钮跳转url")
        private String url;
    }

}
