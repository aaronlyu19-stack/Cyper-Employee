package cn.caijiajia.paymentengine.domain.bo.card;

import cn.caijiajia.paymentengine.common.enums.ChannelBindCardResult;
import lombok.*;

/**
 * @description: 渠道绑卡结果
 * @author: wuqingwu
 * @create: 2021/12/02 11:25
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BindCardResult {

    private String verifySerial;

    private String verifyToken;

    private ChannelBindCardResult result;

    private String channelCode;

    /**
     * 渠道是否发码
     */
    private Boolean sendVcode;
    /**
     * 渠道方原始message
     */
    private String message;
}
