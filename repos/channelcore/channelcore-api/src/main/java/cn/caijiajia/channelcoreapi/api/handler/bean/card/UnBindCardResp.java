package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.card.UnBindCardStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 解绑卡返回
 *
 * @author 黄士民
 * @date 2025/2/14 17:56
 */
@Getter
@Setter
@Accessors(chain = true)
public class UnBindCardResp extends BaseResp {

    private static final long serialVersionUID = 881309663526248156L;
    private String unBindCardSerial;

    private UnBindCardStatus unBindCardStatus;
}
