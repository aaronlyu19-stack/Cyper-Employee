package cn.caijiajia.channelcore.difference.yqg.constants.access;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 是否准入
 * 0：否
 * 1：是
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum AccessStatus {
    /**
     * 允许准入
     */
    ALLOW(1),
    /**
     * 不允许准入
     */
    REJECT(0);
    private final Integer code;
}
