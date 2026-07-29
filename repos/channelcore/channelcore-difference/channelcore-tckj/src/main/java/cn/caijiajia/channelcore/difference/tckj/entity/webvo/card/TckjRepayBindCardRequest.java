package cn.caijiajia.channelcore.difference.tckj.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 58同城还款二次绑卡请求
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
public class TckjRepayBindCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 1723440756665913758L;
    /**
     * 订单编号
     */
    @NotNull(message = "订单编号不能为空")
    private Long orderId;
    /**
     * 验证码流水id
     */
    @NotNull(message = "验证码流水id不能为空")
    private Long serialid;
    /**
     * 还款幂等id
     */
    @NotNull(message = "还款幂等id不能为空")
    private Long repayNo;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String openId;

}
