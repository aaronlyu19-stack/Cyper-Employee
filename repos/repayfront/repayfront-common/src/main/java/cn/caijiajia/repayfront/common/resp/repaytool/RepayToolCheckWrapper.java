package cn.caijiajia.repayfront.common.resp.repaytool;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/5/25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayToolCheckWrapper {

    /**
     * @see cn.caijiajia.repayengine.common.enums.PayType
     */
    @ApiModelProperty("支付工具类型")
    private String payType;

    @ApiModelProperty("微信支付")
    private RepayToolCheckWeChat weChat;

    @ApiModelProperty("支付宝SDK支付")
    private RepayToolCheckAlipay alipay;

    @ApiModelProperty("支付宝API支付")
    private RepayToolCheckAlipay alipayApi;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayToolCheckWeChat {

        /**
         * 微信支付-露出
         */
        @ApiModelProperty("是否露出")
        private Boolean exposed;

        /**
         * 微信支付-支持
         */
        @ApiModelProperty("是否支持")
        private Boolean supported;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayToolCheckAlipay {

        /**
         * 微信支付-露出
         */
        @ApiModelProperty("是否露出")
        private Boolean exposed;

        /**
         * 微信支付-支持
         */
        @ApiModelProperty("是否支持")
        private Boolean supported;
    }


}
