package cn.caijiajia.channelcoreapi.domain.card;

import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.SecondBindCardMode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 二次绑卡检查BO
 *
 * @author liuchenglong
 * @date 2025-02-26 15:15
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ReBindCardCheckBO {
    /**
     * 渠道
     */
    private String channel;

    /**
     * 内部用户id
     */
    private String uid;
    /**
     * 资方
     */
    private String bank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 银行卡号
     */
    private String bankCardNo;

    /**
     * 二次绑卡绑卡模式
     */
    private SecondBindCardMode secondBindCardMode;

    /**
     * 绑卡场景
     */
    private BindCardScene bindScene;

}
