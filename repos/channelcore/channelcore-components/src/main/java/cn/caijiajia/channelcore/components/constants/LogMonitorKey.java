package cn.caijiajia.channelcore.components.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 日志监控枚举
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum LogMonitorKey {

    /**
     * 外部综合费率超限
     */
    EXTERNAL_COMPREHENSIVE_RATE_EXCEED("external_comprehensive_rate_exceed", "外部综合费率超限"),

    /**
     * 账务同步外部综合费率超限
     */
    LOAN_SYNC_EXTERNAL_RATE_EXCEED("loan_sync_external_comprehensive_rate_exceed", "账务同步外部综合费率超限"),
    ;

    /**
     * 日志监控bizKey
     */
    private final String key;
    /**
     * 日志监控desc
     */
    private final String desc;
}
