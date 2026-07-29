package cn.caijiajia.hbloandeal.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnjoyPayQrCodeConfig {

    /** 二维码失效时间 */
    private Integer qrValidTime;

    /** 客户端二维码重试时间 */
    private Integer reTryTime;

    /** 获取二维码失败提示话术 */
    private String errorContent;

    /** 二维码失效时间 */
    private Integer qrCodeInfoInvalidTime;

    /** 二维码额度不足失败提示话术 */
    private String limitErrorContent;

    /** 二维码通用失败提示话术 */
    private String commonErrorContent;

    /** 二维码服务器异常失败提示话术 */
    private String serverErrorContent;

    /** 二维码失败弹框标题 */
    private String errorTitle;

    /** 二维码成功弹框标题 */
    private String successTitle;

    /** 二维码成功弹框副标题 */
    private String subSuccessTitle;

    /** 可用额度不足弹框配置 */
    private ElasticFrame availableLimitNotEnoughConfig;

    /** 授信额度小于支付额度弹框配置 */
    private ElasticFrame limitNotEnoughConfig;

    /** 授信额度小于零弹框配置 */
    private ElasticFrame notLimitConfig;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ElasticFrame {

        /** 弹框标题 */
        private String title;

        /** 弹框正文 */
        private String message;

        /** 左弹框 */
        private ButtonConfig leftButtonConfig;

        /** 右弹框 */
        private ButtonConfig rightButtonConfig;


        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class ButtonConfig {

            @ApiModelProperty("按钮文本")
            private String text;

            @ApiModelProperty("按钮跳转url")
            private String url;

        }

    }

}

