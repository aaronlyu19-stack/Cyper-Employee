package cn.caijiajia.channelcore.difference.liantong.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LiantongBindCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 1121212333130012L;

    /** 短验业务码 */
    private String verifyBizNo;
}
