package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @description: 渠道结果resp
 * @author: wuqingwu
 * @create: 2021/12/09 14:37
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Deprecated
public class ChannelResultResp extends BaseResp {

    @ApiModelProperty("支付渠道")
    private String thirdPartyChannel;
    @ApiModelProperty("支付渠道交互流水号")
    private String merchSerial;
    @ApiModelProperty(
            value = "支付渠道交易状态",
            example = "SUCCESS, FAILED, UNKNOWN, NOT_FOUND"
    )
    private String payChannelTransResult;
}
