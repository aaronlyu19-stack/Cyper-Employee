package cn.caijiajia.channelcore.difference.hello.entity.webvo.card;

import java.util.List;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xun.wang
 * @description QueryCardsRequest
 * @date 2020/7/17 2:29 下午
 */
@Data
@NoArgsConstructor
public class HelloQueryCardResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1253948126009563623L;

    private List<CardResponse> result;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CardResponse{
        private String bankCard;//银行编号-银行卡开户行（例如：ICBC,CMB等）,还呗支持的银行列表见附录

        public static CardResponse build(String cardNo){
            return new CardResponse(cardNo);
        }
    }

}
