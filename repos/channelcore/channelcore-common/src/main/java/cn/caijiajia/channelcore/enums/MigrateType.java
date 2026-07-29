package cn.caijiajia.channelcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * API渠道接口迁移类型枚举
 *
 * @author liuchenglong
 * @date 2025-06-27 14:55
 */
@Getter
@AllArgsConstructor
public enum MigrateType {

    /**
     * 历史用户
     */
    HISTORY_USER,
    /**
     * 新用户
     */
    NEW_USER,
}
