package cn.caijiajia.payment.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 交易结果明细响应
 *
 * @date 2021-12-02 13:51
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "交易结果详情响应")
@Builder
public class TransDetailResp {

    @ApiModelProperty(value = "payment交易状态", example = "SUCCESS, FAILED, UNKNOWN, NOT_FOUND")
    private String transResult;

    @ApiModelProperty(value = "响应code码")
    private String code;

    @ApiModelProperty(value = "响应信息")
    private String message;

    @ApiModelProperty(value = "支付渠道交易信息")
    private PayChannelTransDetail payChannelTransDetail;

    /**
     * 支付渠道交易详情
     */
    @Setter
    @Getter
    public static class PayChannelTransDetail {

        @ApiModelProperty(value = "支付渠道")
        private String thirdPartyChannel;

        @ApiModelProperty(value = "支付渠道交互流水号")
        private String merchSerial;

        @ApiModelProperty(value = "支付渠道交易状态", example = "SUCCESS, FAILED, UNKNOWN, NOT_FOUND")
        private String payChannelTransResult;

    }
}
