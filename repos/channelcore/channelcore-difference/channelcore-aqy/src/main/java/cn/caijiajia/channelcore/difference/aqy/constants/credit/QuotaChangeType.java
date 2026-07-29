package cn.caijiajia.channelcore.difference.aqy.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 额度变更类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/02/07
 */
@Getter
@AllArgsConstructor
public enum QuotaChangeType {

    /**
     * 无变化
     */
    NO_CHANGE(0),
    /**
     * 提额
     */
    CHANGE_UP(1),
    /**
     * 降额
     */
    CHANGE_DOWN(2);

    private final Integer code;
}
