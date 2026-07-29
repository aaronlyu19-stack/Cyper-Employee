/*
  行政区划变更信息表
 */
CREATE TABLE `district_area_change_info`
(
    `id`             bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `code_type`      varchar(50) DEFAULT NULL COMMENT '代码类型（PROVINCE、CITY、AREA）',
    `code`           varchar(10) DEFAULT NULL COMMENT '代码',
    `old_district`        varchar(50) DEFAULT NULL COMMENT '原省市区',
    `newest_code`    varchar(10) DEFAULT NULL COMMENT '最新的代码',
    `newest_district` varchar(50) DEFAULT NULL COMMENT '新省市区',
    `is_deleted`     tinyint(1) DEFAULT '0' COMMENT '是否删除（1：是，0：否）',
    `created_at`     datetime    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     datetime    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`     varchar(50) DEFAULT 'system' COMMENT '创建人',
    `updated_by`     varchar(50) DEFAULT 'system' COMMENT '更新人',
    PRIMARY KEY (`id`),
    KEY              `idx_code` (`code`) USING BTREE,
    KEY              `idx_newest_district` (`newest_district`) USING BTREE
) ENGINE=InnoDB
    COMMENT = '行政区划变更信息表'
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC;