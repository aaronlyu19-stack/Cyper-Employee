package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 甜橙分期查询银行卡列表请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqQueryCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 4085842682939004595L;
    /**
     * 卡类型
     * @see CardType
     */
    private String cardType;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String userId;

}
