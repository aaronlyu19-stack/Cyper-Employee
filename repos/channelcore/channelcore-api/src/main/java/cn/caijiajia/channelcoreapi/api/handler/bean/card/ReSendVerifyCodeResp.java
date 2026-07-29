package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 重发验证码响应
 *
 * @author liuchenglong
 * @date 2025-04-15 11:54
 */
@Getter
@Setter
@Accessors(chain = true)
public class ReSendVerifyCodeResp extends BaseResp {

    private static final long serialVersionUID = -4168197032871557926L;
    /**
     * 绑卡流水号
     */
    private String channelBindCardSerial;

    /**
     * 绑卡状态
     */
    private BindCardStatus bindStatus;

    /**
     * 绑卡短信流水号
     * 绑卡成功时返回，签约时传回
     */
    private String transSerial;

    /**
     * 创建响应
     *
     * @param responseEnum 响应枚举
     * @param bindStatus   绑卡状态
     * @return ReSendVerifyCodeResp
     */
    public static ReSendVerifyCodeResp createResp(ResponseEnum responseEnum, BindCardStatus bindStatus) {
        ReSendVerifyCodeResp reSendVerifyCodeResp = new ReSendVerifyCodeResp();
        reSendVerifyCodeResp.setBindStatus(bindStatus);
        reSendVerifyCodeResp.setCode(responseEnum.getCode());
        reSendVerifyCodeResp.setMsg(responseEnum.getMsg());
        return reSendVerifyCodeResp;
    }

    /**
     * 创建绑卡失败响应
     *
     * @param bindSerial 绑卡流水号
     * @return ReSendVerifyCodeResp
     */
    public static ReSendVerifyCodeResp buildErrorBindCardResp(String bindSerial) {
        return (ReSendVerifyCodeResp) new ReSendVerifyCodeResp()
                .setChannelBindCardSerial(bindSerial)
                .setBindStatus(BindCardStatus.F)
                .setCode(ResponseEnum.SYS_ERROR.getCode())
                .setMsg(ResponseEnum.SYS_ERROR.getMsg());
    }
}
