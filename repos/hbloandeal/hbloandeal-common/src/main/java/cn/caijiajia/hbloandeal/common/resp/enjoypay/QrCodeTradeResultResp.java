package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "获取二维码支付交易结果")
public class QrCodeTradeResultResp {

    @ApiModelProperty("结果状态：用来区分有没有收到回调信息")
    private boolean resultStatus;

    @ApiModelProperty("交易状态：用来区分交易的结果")
    private boolean tradeStatus;

    @ApiModelProperty("交易成功信息")
    private TradeFailInfo tradeFailInfo;

    @ApiModelProperty("交易失败信息")
    private TradeSuccessInfo tradeSuccessInfo;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TradeSuccessInfo {

        @ApiModelProperty("成功页标题")
        private String title;

        @ApiModelProperty("成功页副标题")
        private String subTitle;

        @ApiModelProperty("实付金额")
        private String tradeAmount;


        @ApiModelProperty("交易列表信息")
        private List<TradeItem> tradeItems;

        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class TradeItem {

            private String key;

            private String value;

        }
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TradeFailInfo {

        @ApiModelProperty("弹框标题")
        private String title;

        @ApiModelProperty("弹框提示富文本")
        private String message;

        @ApiModelProperty("拒绝按钮信息")
        private NegativeInfo negativeInfo;

        @ApiModelProperty("成功按钮信息")
        private PositiveInfo positiveInfo;

        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class NegativeInfo {

            @ApiModelProperty("按钮文本")
            private String text;

            @ApiModelProperty("按钮跳转url")
            private String url;

        }
        @Setter
        @Getter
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

}
