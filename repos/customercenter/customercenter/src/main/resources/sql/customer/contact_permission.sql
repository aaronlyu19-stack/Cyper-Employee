/*
 号码服务应用权限表
 */
CREATE TABLE `contact_permission`
(
    `id`                bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `authorized_system` varchar(20) NOT NULL COMMENT '被授权的系统',
    `phone_type`        varchar(40) NOT NULL COMMENT '号码类型',
    `usage_scene`       varchar(100)         DEFAULT NULL COMMENT '使用场景',
    `purpose`           varchar(100)         DEFAULT NULL COMMENT '用途',
    `created_by`        varchar(40) NOT NULL COMMENT '创建人',
    `valid`             tinyint(4) NOT NULL DEFAULT '1' COMMENT '是否有效  1：有效 0：无效',
    `created_at`        timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`        timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY                 `idx_avp` (`authorized_system`,`valid`,`phone_type`),
    KEY                 `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='号码服务应用权限表';