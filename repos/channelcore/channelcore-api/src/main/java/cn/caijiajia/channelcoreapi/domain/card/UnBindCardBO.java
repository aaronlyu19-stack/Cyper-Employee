package cn.caijiajia.channelcoreapi.domain.card;

import cn.caijiajia.channelcoreapi.constants.card.UnBindCardStatus;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * @author 黄士民
 * @date 2025/2/14 18:04
 */
@Getter
@Setter
public class UnBindCardBO {

    /**
     * 渠道
     */
    private String channel;
    /**
     * 渠道用户id
     */
    private String cuid;

    /**
     * 解绑卡流水号
     */
    private String unBindCardSerial;

    /**
     * 授信流水号
     */
    private String channelCreditSerial;

    /**
     * 解绑卡银行卡号
     */
    private String bankCardNo;

    /**
     * 解绑卡状态
     */
    private  UnBindCardStatus unBindCardStatus;

    /**
     * 还呗uid
     */
    private String uid;

    /**
     * 响应code
     */
    private Integer code;

    /**
     * 响应描述
     */
    private String msg;
}
