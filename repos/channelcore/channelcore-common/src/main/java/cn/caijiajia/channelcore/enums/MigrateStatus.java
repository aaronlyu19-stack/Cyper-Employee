package cn.caijiajia.channelcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * API渠道接口迁移状态枚举
 *
 * @author liuchenglong
 * @date 2025-06-27 14:53
 */
@Getter
@AllArgsConstructor
public enum MigrateStatus {
    /**
     * 迁移中
     */
    MIGRATING,
    /**
     * 已迁移
     */
    MIGRATED,
    /**
     * 迁移失败
     */
    MIGRATE_FAILED,

}
