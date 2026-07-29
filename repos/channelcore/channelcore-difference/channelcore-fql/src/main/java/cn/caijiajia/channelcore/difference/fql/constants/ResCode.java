package cn.caijiajia.channelcore.difference.fql.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 交易动作代码
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/2
 */
@Getter
@AllArgsConstructor
public enum ResCode {

    /**
     * 成功
     */
    SUCCESS(0, "成功"),
    /**
     * 系统错误
     */
    FAIL(1, "失败"),

    ;
    private final Integer code;
    private final String msg;
}
