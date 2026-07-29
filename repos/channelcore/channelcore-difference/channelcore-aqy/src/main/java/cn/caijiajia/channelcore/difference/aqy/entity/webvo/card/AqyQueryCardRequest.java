package cn.caijiajia.channelcore.difference.aqy.entity.webvo.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 查询银行卡列表请求
 * </pre>
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyQueryCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 475255798529696556L;

    /**
     * 卡类型
     *
     * @see CardType
     */
    private String cardType;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String userId;

}
