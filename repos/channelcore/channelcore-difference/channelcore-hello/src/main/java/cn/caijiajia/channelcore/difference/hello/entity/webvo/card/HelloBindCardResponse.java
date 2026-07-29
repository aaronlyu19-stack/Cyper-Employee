package cn.caijiajia.channelcore.difference.hello.entity.webvo.card;

import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloResponseBody;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Tolerate;

/**
 * @author xun.wang
 * @description QueryCardsRequest
 * @date 2020/7/17 2:29 下午
 */
@Data
@NoArgsConstructor
public class HelloBindCardResponse extends HelloResponseBody {
    private static final long serialVersionUID = 1253948126009563624L;

    private String memFlowNo;


}
