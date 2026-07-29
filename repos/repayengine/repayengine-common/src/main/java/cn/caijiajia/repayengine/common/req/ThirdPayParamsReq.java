package cn.caijiajia.repayengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @description: 三方支付请求扩展参数
 * @author: wuqingwu
 * @create: 2021/09/26 14:04
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "三方支付提交还款扩展参数")
public class ThirdPayParamsReq {

    @ApiModelProperty("支付主题")
    private String subject;
    @ApiModelProperty("支付描述")
    private String body;
    @ApiModelProperty("clientIp")
    private String clientIp;
    @ApiModelProperty("交易类型，目前使用在微信小程序拉起微信支付sdk，此字段上送请慎重")
    private String tradeType;
    @ApiModelProperty("用户标识, trade_type=JSAPI，此参数必传，用户在商户appid下的唯一标识")
    private String openid;
    @ApiModelProperty("是否是打包还款")
    private boolean packed;
}
