package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 绑卡状态,
 0.成功；（真正的绑卡成功）
 2.失败；
 * </pre>
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum NwdSigningCardStatus {
    /**
     * 签约绑卡成功
     */
    SUCCESS(0, "成功"),
    /**
     * 绑卡发码失败
     */
    BIND_CARD_ERROR(2, "短信验证码发送失败"),
    /**
     * 绑卡验证失败
     */
    CARD_ERROR(2, "绑卡失败"),
    /**
     * 交易-绑卡发码失败
     */
    TRADE_BIND_CARD_ERROR(3, "短信验证码发送失败"),
    /**
     * 交易-绑卡验证失败
     */
    TRADE_SIGN_CARD_ERROR(1, "绑卡失败")

    ;
    private final Integer code;
    private final String msg;
}
