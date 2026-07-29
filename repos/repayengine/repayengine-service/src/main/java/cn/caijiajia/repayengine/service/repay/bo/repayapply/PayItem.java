package cn.caijiajia.repayengine.service.repay.bo.repayapply;

import cn.caijiajia.repayengine.common.enums.PayType;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2018/11/29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayItem {
    /**
     * 支付方式
     */
    private PayType payType;

    /**
     * 支付凭证号
     * DEBIT_CARD: cardId
     * WECHAT_PAY: bizSerial
     */
    private String payInstrumentNo;

    /**
     * 支付金额
     */
    private Integer payAmount;

    /**
     * 新流程微信支付透传参数
     */
    private WeChatPayParams weChatParams;

    private Map<String, String> extInfoMap;

    public Map<String, String> fetchExtInfoMap() {
        if (extInfoMap == null) {
            extInfoMap = Maps.newHashMap();
        }
        return extInfoMap;
    }


    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Deprecated
    public static class WeChatPayParams {
        @ApiModelProperty("subject")
        private String subject;
        @ApiModelProperty("body")
        private String body;
        @ApiModelProperty("clientIp")
        private String clientIp;
        @ApiModelProperty("交易类型，目前使用在微信小程序拉起微信支付sdk，此字段上送请慎重")
        private String tradeType;
        @ApiModelProperty("用户标识, trade_type=JSAPI，此参数必传，用户在商户appid下的唯一标识")
        private String openid;
        @ApiModelProperty("业务编码")
        private String bizCode;
        @ApiModelProperty("是否是打包还款")
        private boolean packed;

    }
}
