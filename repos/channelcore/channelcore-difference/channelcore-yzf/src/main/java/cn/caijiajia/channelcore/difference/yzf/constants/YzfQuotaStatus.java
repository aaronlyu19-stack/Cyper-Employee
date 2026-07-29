package cn.caijiajia.channelcore.difference.yzf.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 翼支付调额调价变更类型
 */
@Getter
@AllArgsConstructor
public enum YzfQuotaStatus {
    /**
     * 提额；
     */
    LIMIT_UP("01", "提额"),
    /**
     * 降额
     */
    LIMIT_DOWN("02", "降额"),
    /**
     * 延长有效期
     */
    PROLONG_PERIOD("03", "延长有效期"),
    /**
     * 缩短有效期
     */
    SHORTEN_PERIOD("04", "缩短有效期"),
    /**
     * 利率
     */
    RATE_CHANGE("05", "利率");
    private final String code;
    private final String msg;
}
