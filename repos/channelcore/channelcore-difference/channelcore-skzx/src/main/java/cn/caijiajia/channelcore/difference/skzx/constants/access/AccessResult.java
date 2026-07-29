package cn.caijiajia.channelcore.difference.skzx.constants.access;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 撞库结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/26
 */
@Getter
@AllArgsConstructor
public enum AccessResult {
    /**
     * 成功
     */
    ACCEPT("可申请"),
    /**
     * 业务异常
     */
    REJECT("不可申请"),

    ;

    /**
     * 响应信息
     */
    private final String msg;
}
