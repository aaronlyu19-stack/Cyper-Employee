package cn.caijiajia.channelcore.difference.aqy.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 利率变更类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/02/07
 */
@Getter
@AllArgsConstructor
public enum RateChangeType {

    /**
     * 无变化
     */
    NO_CHANGE(0),
    /**
     * 提高利率
     */
    CHANGE_UP(1),
    /**
     * 降低利率
     */
    CHANGE_DOWN(2);

    private final Integer code;
}
