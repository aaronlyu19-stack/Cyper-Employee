package cn.caijiajia.channelcore.difference.skzx.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 绑卡原因码
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/13
 */
@Getter
@AllArgsConstructor
public enum SignCardReasonCode {

    /**
     * 系统异常
     */
    ICE3729("系统异常"),
    /**
     * 验证码不正确
     */
    ICE3728("验证码不正确"),
    /**
     * 验证码过期
     */
    ICE3727("验证码过期"),
    /**
     * 其他失败(具体原因)
     */
    ICE3726("其他失败(具体原因)"),

    ;

    /**
     * 响应信息
     */
    private final String msg;
}
