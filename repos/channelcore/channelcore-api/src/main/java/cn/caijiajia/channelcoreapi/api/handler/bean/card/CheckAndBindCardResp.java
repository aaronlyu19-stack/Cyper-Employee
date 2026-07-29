package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 校验绑卡响应结果
 *
 * @author 黄士民
 * @date 2025/1/18 15:34
 */
@Getter
@Setter
@Accessors(chain = true)
public class CheckAndBindCardResp extends BindCardResp {

    private static final long serialVersionUID = -7830346242403507599L;

    /**
     * 校验绑卡状态
     * Y: 需要绑卡
     * N: 不需要绑卡
     */
    private Indicator checkBindStatus;

}
