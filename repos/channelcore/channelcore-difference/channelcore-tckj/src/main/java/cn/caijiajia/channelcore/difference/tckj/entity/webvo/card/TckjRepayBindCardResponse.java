package cn.caijiajia.channelcore.difference.tckj.entity.webvo.card;

import cn.caijiajia.channelcore.difference.tckj.constants.card.CardBindStatus;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;


/**
 * <pre>
 * 58同城还款二次绑卡响应
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TckjRepayBindCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 429287147736753280L;
    /**
     * 发送验证码状态
     * @see CardBindStatus
     */
    private Integer status;
    /**
     * 描述
     */
    private String desc;
    /**
     * 短信验证码长度
     * 默认6位
     */
    private Integer codeLength = 6;

}
