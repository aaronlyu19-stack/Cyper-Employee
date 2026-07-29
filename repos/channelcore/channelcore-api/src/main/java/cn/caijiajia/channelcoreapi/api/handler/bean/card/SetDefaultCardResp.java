package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.card.SetDefaultCardStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 设置默认卡返回
 *
 * @author 黄士民
 * @date 2025/2/11 20:12
 */
@Getter
@Setter
@Accessors(chain = true)
public class SetDefaultCardResp extends BaseResp {

    private static final long serialVersionUID = -2943546196610493019L;
    /**
     * 设置默认卡流水号
     */
    private String changeDefaultCardSerial;

    /**
     * 设置默认卡状态
     * S：成功
     * F：失败
     */
    private SetDefaultCardStatus changeDefaultCardStatus;
}
