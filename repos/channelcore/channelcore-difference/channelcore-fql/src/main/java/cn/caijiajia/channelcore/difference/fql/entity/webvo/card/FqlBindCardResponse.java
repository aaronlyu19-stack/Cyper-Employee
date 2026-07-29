package cn.caijiajia.channelcore.difference.fql.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;


/**
 * <pre>
 * 绑卡响应
 *
 * </pre>
 *
 * @author admin
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlBindCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 6872686549732168584L;
    /**
     * 短信发送状态
     */
    private Integer sendState;

    /**
     * 失败原因
     */
    private String reason;

    /**
     * 绑卡流水号
     */
    private String token;

}
