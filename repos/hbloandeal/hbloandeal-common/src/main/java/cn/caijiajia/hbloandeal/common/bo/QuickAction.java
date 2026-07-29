package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiParam;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuickAction {

    @ApiModelProperty("跳转链接")
    private String jumpUrl;

    @ApiModelProperty("还享花百信账户状态:NONE,PROCESSING,SUCCESS,FAILURE")
    private String status;

    @ApiModelProperty("客户端埋点")
    private String trackName;

    @ApiModelProperty("百信开户弹窗")
    private PopDialog popDialog;
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PopDialog{
        @ApiParam("标题")
        private String title;
        @ApiParam("话术")
        private String message;
        private String trackName;
        private PositiveInfo positiveInfo;
        private NegativeInfo negativeInfo;
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class PositiveInfo{
            private String text;
            private String url;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class NegativeInfo{
            private String text;
            private String url;
        }
    }

}
