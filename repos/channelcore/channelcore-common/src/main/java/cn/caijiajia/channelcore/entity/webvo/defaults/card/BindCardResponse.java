package cn.caijiajia.channelcore.entity.webvo.defaults.card;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xun.wang
 * @description QueryCardsRequest
 * @date 2020/7/17 2:29 下午
 */
@Data
@NoArgsConstructor
public class BindCardResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 4121430812337621210L;

    /**
     * 绑卡状态，Y，N
     */
    private String signStatus;

    /**
     * 用户id
     */
    private String userId;

    /**
     * 绑卡短信流水号
     */
    private String seqNo;


}
