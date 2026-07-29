package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.domain.card.BindCardInfoBO;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 绑定的银行卡列表返回
 *
 * @author 黄士民
 * @date 2025/2/11 15:01
 */
@Getter
@Setter
@Accessors(chain = true)
public class QueryBindCardResp extends BaseResp {

    private static final long serialVersionUID = -5787708322026931776L;
    /**
     * 渠道
     */
    private String channel;

    /**
     * 渠道uid
     */
    private String cuid;

    /**
     * 银行卡列表
     */
    private List<BindCardInfoBO> bankCardList;
}
