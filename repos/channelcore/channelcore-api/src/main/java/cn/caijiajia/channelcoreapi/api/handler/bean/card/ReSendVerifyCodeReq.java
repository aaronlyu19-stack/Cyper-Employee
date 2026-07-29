package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.card.ReSendCardSceneEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 重新发送验证码
 *
 * @author liuchenglong
 * @date 2025-04-15 11:47
 */
@Getter
@Setter
@Accessors(chain = true)
public class ReSendVerifyCodeReq extends BaseReq {

    private static final long serialVersionUID = 7858704072887051892L;
    /**
     * 重新发送验证码场景
     */
    @NotNull(message = "重新发送验证码场景不能为空")
    ReSendCardSceneEnum reSendCardScene;

    /**
     * 绑卡流水号
     */
    @NotBlank(message = "绑卡流水号不能为空")
    private String channelBindCardSerial;

    /**
     * 渠道订单号，关联具体的贷款订单。
     */
    private String channelLoanId;

    /**
     * 借款流水号
     */
    private String channelLendSerial;

    /**
     * 还款流水号，用于唯一标识每一笔还款记录。
     */
    private String channelRepaySerial;
}
