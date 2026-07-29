package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 动码前缀
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/10
 */
@Getter
@AllArgsConstructor
public enum VcodePreFix {

    /**
     * payment发送动码
     */
    PAYMENT("PAYMENT_"),
    /**
     * vcode直接发送动码
     */
    VCODE("VCODE_")
    ;

    private final String prefix;
}
