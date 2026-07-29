package cn.caijiajia.channelcore.difference.tckj.entity.webvo.card;

import cn.caijiajia.channelcore.difference.tckj.constants.card.CardBindError;
import cn.caijiajia.channelcore.difference.tckj.constants.card.CardBindStatus;
import cn.caijiajia.channelcore.difference.tckj.constants.card.SignCardStatus;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;


/**
 * <pre>
 * 58同城绑卡签约响应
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
public class TckjSignCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 2285185618172182260L;
    /**
     * 签约状态
     *
     * @see SignCardStatus
     */
    private Integer status;
    /**
     * 描述
     */
    private String desc;

}
