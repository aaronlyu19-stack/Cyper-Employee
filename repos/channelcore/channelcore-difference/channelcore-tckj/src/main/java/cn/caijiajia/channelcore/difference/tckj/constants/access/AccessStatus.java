package cn.caijiajia.channelcore.difference.tckj.constants.access;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 撞库状态
 * 0：允许准入。1:不允许准入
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
    ALLOW(0),
    /**
     * 不允许准入
     */
    REJECT(1);
    private final Integer code;
}
