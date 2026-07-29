package cn.caijiajia.channelcore.difference.fql.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * @description: 绑卡签约请求返回
 * @author: xiajiyun
 * @createDate: 2023-03-30 5:16 下午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlSignCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 8505387715289325608L;
    /**
     * 银行卡绑定状态
     * 1-绑定成功
     * 2-绑定失败
     */
    private Integer bindState;

    /**
     * 失败原因说明
     */
    private String reason;

}
