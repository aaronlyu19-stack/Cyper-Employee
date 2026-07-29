package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 绑卡签约状态；
 1.表示预绑卡成功，已发送短信验证码；
 2预绑卡失败；
 3.绑卡成功，无需发送验证码。（不调用3.8接口）
 其他-都做失败处理
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum NwdBindCardStatus {
    /**
     * 签约绑卡成功
     */
    SUCCESS(1, "绑卡成功"),
    /**
     * 绑卡中
     */
    BINDING(4, "绑卡中"),
    /**
     * 等待签约
     */
    SIGNING(3, "等待签约"),
    /**
     * 绑卡失败
     */
    CARD_ERROR(2, "绑卡失败"),

    ;
    private final Integer code;
    private final String msg;
}
