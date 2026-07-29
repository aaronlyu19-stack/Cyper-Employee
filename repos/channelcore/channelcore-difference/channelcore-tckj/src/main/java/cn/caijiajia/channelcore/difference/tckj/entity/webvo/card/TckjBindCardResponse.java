package cn.caijiajia.channelcore.difference.tckj.entity.webvo.card;

import cn.caijiajia.channelcore.difference.tckj.constants.card.CardBindError;
import cn.caijiajia.channelcore.difference.tckj.constants.card.CardBindStatus;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;


/**
 * <pre>
 * 58同城绑卡响应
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
public class TckjBindCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 5497344089122215401L;
    /**
     * 绑卡状态
     *
     * @see CardBindStatus
     */
    private Integer bindStatus;
    /**
     * 绑卡错误码
     * 当bindStatus=1时，必填；
     *
     * @see CardBindError
     */
    private String errorCode;
    /**
     * 绑卡信息
     */
    private String bindDesc;
    /**
     * 短信验证码长度
     */
    private Integer codeLength = 6;

}
