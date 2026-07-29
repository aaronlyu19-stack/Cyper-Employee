package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 查询绑定的银行卡列表
 *
 * @author 黄士民
 * @date 2025/2/11 15:00
 */
@Getter
@Setter
@Accessors(chain = true)
public class QueryBindCardReq extends BaseReq {

    private static final long serialVersionUID = -4881737298402678247L;
    /**
     * 授信流水号
     */
    private String channelCreditSerial;

    /**
     * 绑卡场景
     */
    private BindCardScene bindScene;

    /**
     * 是否筛选卡结果
     */
    private Indicator filterCardResult = Indicator.N;
}
