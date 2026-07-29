package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.domain.card.SupportBankBO;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author 黄士民
 * @date 2025/2/11 17:32
 */
@Getter
@Setter
@Accessors(chain = true)
public class QuerySupportBankResp extends BaseResp {

    private static final long serialVersionUID = 3201586888151538659L;
    /**
     * 渠道
     */
    private String channel;

    /**
     * 渠道uid
     */
    private String cuid;

    /**
     * 支持的银行卡
     */
    private List<SupportBankBO> bankList;
}
