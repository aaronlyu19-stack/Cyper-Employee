package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 额度变更类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum QuotaChangeType {
    /**
     * 提额
     */
    UP(1001, "提额"),
    /**
     * 降额
     */
    DOWN(1002, "降额");
    private final Integer code;
    private final String msg;
}
