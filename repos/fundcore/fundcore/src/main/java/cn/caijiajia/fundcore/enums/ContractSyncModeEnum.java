package cn.caijiajia.fundcore.enums;

import org.apache.commons.lang3.StringUtils;

/**
 * 协议号同步 Job 的执行模式枚举。
 *
 * @author 黄昊
 * @date 2026/4/13
 */
public enum ContractSyncModeEnum {

    /** 正常分页同步：从 stage_order 表按游标分页扫描 */
    NORMAL,
    /** 补偿重试：消费 Redis 重试队列，重试一次，不再入队 */
    RETRY,
    /** 指定订单：按订单号逐条同步，用于运维手动补偿 */
    ORDER;

    /**
     * 从参数字符串转换，无法识别时默认 NORMAL。
     */
    public static ContractSyncModeEnum of(String value) {
        if (StringUtils.isBlank(value)) {
            return NORMAL;
        }
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return NORMAL;
        }
    }
}
