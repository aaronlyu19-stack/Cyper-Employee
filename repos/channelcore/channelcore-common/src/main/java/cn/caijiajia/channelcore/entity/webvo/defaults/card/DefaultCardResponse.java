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
public class DefaultCardResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 4121430821237621210L;

    private String signStatus;

    private String userId;

    private String seqNo;


}
