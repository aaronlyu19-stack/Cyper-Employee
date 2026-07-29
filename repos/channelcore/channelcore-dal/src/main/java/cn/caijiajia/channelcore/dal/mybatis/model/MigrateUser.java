package cn.caijiajia.channelcore.dal.mybatis.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

/**
 * 存量渠道迁移新流程-灰度迁移表
 *
 * @author liuchenglong
 * @date 2025-06-27 13:51
 */
@Getter
@Setter
@ToString
public class MigrateUser {

    /**
     * 主键
     */
    private Long id;

    /**
     * 用户 ID
     */
    private String uid;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 迁移状态（MIGRATING:迁移中|MIGRATED:已迁移|MIGRATE_FAILED:迁移失败）
     */
    private String migrateStatus;

    /**
     * 迁移类型（HISTORY_USER:历史用户|NEW_USER：新用户）
     */
    private String migrateType;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

}