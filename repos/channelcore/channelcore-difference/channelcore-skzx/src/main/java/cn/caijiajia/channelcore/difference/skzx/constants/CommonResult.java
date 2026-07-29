package cn.caijiajia.channelcore.difference.skzx.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 通用结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/26
 */
@Getter
@AllArgsConstructor
public enum CommonResult {
    /**
     * 成功
     */
    S("成功"),
    /**
     * 失败
     */
    F("失败"),

    ;

    /**
     * 响应信息
     */
    private final String msg;
}
