/*
 客户中心：枚举约束配置表
*/

CREATE TABLE `constraint_config`
(
    `id`            bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `tenant_id`     varchar(64) NOT NULL COMMENT '租户id',
    `template_code` varchar(64)          DEFAULT NULL COMMENT '信息模板字段编',
    `constraint_key`           varchar(64) NOT NULL COMMENT '信息编码，存储枚举Key',
    `name`          varchar(64) NOT NULL COMMENT '信息名称, 存储枚举Name',
    `template_type` varchar(64) NOT NULL COMMENT '配置分类,枚举的属性，如职业，收入，性别',
    `is_enable`        tinyint(1) NOT NULL COMMENT '启用状态， 1-启用，0-禁用',
    `description`   varchar(128)         DEFAULT '' COMMENT '说明',
    `created_by`    varchar(45)          DEFAULT NULL COMMENT '创建人',
    `updated_by`    varchar(45)          DEFAULT NULL COMMENT '更新人',
    `created_at`    datetime             DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`    datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY             `idx_created_at` (`created_at`),
    KEY             `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='约束配置表';
