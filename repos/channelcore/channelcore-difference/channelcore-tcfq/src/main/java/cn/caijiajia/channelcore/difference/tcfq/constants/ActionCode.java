package cn.caijiajia.channelcore.difference.tcfq.constants;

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
public enum ActionCode {

    /**
     * 请求
     */
    REQUEST("0"),
    /**
     * 应答
     */
    RESPONSE("1");
    private final String code;
}
