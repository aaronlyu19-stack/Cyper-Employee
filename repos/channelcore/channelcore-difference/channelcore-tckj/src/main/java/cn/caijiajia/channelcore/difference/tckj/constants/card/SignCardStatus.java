package cn.caijiajia.channelcore.difference.tckj.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 状态码
 * 0:验证码成功；1:验证码失败;2:发送成功需重新发送下一条短信(仅支持1绑卡阶段)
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
