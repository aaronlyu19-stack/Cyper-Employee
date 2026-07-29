package cn.caijiajia.channelcoreapi.domain.card;

import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 绑卡业务确认对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class BindCardConfirmBO extends BaseBO {


    /**
     * 渠道
     */
    @NotBlank(message = "渠道")
    private String channel;

    /**
     * 绑卡流水号
     */
    @NotBlank(message = "绑卡流水号不能为空")
    private String channelBindCardSerial;

    /**
     * 绑卡短信流水号
     */
    @NotBlank(message = "绑卡短信流水号不能为空")
    private String transSerial;

    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String verifyCode;

    /**
     * 借款流水号
     * 借款二次绑卡场景时需要触发借款提交可传
     */
    private String channelLendSerial;

    /**
     * 还款流水号
     * 还款二次绑卡场景时需要触发还款提交可传
     */
    private String channelRepaySerial;

    /**
     * 验证成功后有值
     */
    private String cardId;

    /**
     * 签约状态
     */
    private SignStatus signStatus;
}
