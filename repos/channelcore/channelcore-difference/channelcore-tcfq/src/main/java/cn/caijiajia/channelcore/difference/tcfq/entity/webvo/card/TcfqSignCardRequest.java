package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card;

import cn.caijiajia.channelcore.difference.tcfq.constants.card.BindCardBizType;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 甜橙分期绑卡签约请求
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
public class TcfqSignCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 4792467176581816627L;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String userId;
    /**
     * 业务类型
     *
     * @see BindCardBizType
     */
    @NotBlank(message = "业务类型不能为空")
    private String sceneType;
    /**
     * 卡号
     */
    @NotBlank(message = "卡号不能为空")
    private String cardNo;
    /**
     * 短信验证码
     */
    @NotBlank(message = "短信验证码不能为空")
    private String verifyCode;
    /**
     * 外部订单号
     */
    @Deprecated
    private String thirdOrderNo;
    /**
     * 绑卡流水号
     */
    @NotBlank(message = "绑卡流水号不能为空")
    private String bindNo;
    /**
     * 还款流水号
     */
    @Deprecated
    private String repaySerial;


}
