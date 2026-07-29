package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 0：匹配成功;
 1:匹配失败;

 其他-都做失败处理
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum NwdLendTrailStatus {
    /**
     * 匹配成功
     */
    SUCCESS(0, "匹配成功"),
    /**
     * 匹配失败
     */
    FAILED(1, "匹配失败"),

    ;
    private final Integer code;
    private final String msg;
}
