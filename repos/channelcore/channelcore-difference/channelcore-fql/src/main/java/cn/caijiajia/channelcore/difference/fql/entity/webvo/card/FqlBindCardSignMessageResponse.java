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
public class FqlBindCardSignMessageResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -5016888466989548030L;
    /**
     * 认证状态
     * 1-认证成功
     * 2-认证失败
     */
    private Integer verifyState;

    /**
     * 失败原因说明
     */
    private String reason;


}
