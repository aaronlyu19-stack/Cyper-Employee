package cn.caijiajia.channelcore.difference.fql.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * @author wuxiaoxing
 * @date 2023/4/4 19:14
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlBindCardSendMessageResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 4242131496292173411L;
    /**
     * 发送状态
     * 1-发送成功
     * 0-发送失败
     */
    private Integer sendState;

    /**
     * 失败原因
     */
    private String reason;

    /**
     * 时间戳
     */
    private String token;

    /**
     * 短信验证码位数
     */
    private Integer codeNum;
}
