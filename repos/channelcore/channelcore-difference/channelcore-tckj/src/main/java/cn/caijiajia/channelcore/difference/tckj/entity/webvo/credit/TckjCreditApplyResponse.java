package cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.tckj.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;


/**
 * <pre>
 * 58同城授信响应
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
public class TckjCreditApplyResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -5268703129704746599L;
    /**
     * 状态
     *
     * @see CreditApplyStatus
     */
    private Integer status;
    /**
     * 描述
     */
    private String desc;
}
