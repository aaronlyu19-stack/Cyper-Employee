package cn.caijiajia.channelcore.difference.tckj.entity.webvo.card;

import cn.caijiajia.channelcore.difference.tckj.constants.card.BindCardBizType;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 58同城绑卡签约请求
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
public class TckjSignCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 6111624675045839996L;
    /**
     * 订单编号
     */
    private Long orderId;
    /**
     * 验证码流水id
     */
    private Long serialid;
    /**
     * 短信验证码
     */
    @NotBlank(message = "短信验证码不能为空")
    private String verifyCode;
    /**
     * 绑卡id
     */
    private Long bindNo;
    /**
     * 还款订单id
     */
    private Long repayNo;
    /**
     * 业务类型
     *
     * @see BindCardBizType
     */
    @NotNull(message = "业务类型不能为空")
    private Integer busiType;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String openId;

}
