package cn.caijiajia.channelcore.difference.yqg.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * <pre>
 * 绑卡签约状态
 * 0：验证码校验成功，业务成功
 * 1：验证码校验失效，机构需向用户重新发送验证码
 * 2：验证码校验成功，但需要多轮验证，机构需向用户重新发送验证码
 * 3：验证码校验失败，机构无需向用户重新发送验证码
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum SignCardStatus {
    /**
     * 验证码成功
     */
    SUCCESS(0),
    /**
     * 验证码失败
     */
    FAILED(1),
    /**
     * 送成功需重新发送下一条短信
     */
    BIND_AGAIN(2),
    ;
    private final Integer code;

}
