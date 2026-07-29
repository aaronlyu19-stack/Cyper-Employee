/*
  行政区地址信息表
 */

CREATE TABLE `district_area_info`
(
    `id`          bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `code_type`   varchar(20) DEFAULT NULL COMMENT '代码类型（PROVINCE、CITY、AREA）',
    `code`        varchar(10) DEFAULT NULL COMMENT '省/城市/区域代码',
    `district`     varchar(45) DEFAULT NULL COMMENT '省/城市/区域名称',
    `parent_code` varchar(10) DEFAULT NULL COMMENT '父节点代码',
    `version`     int(11) DEFAULT '0' COMMENT '版本（默认按照10间隔递增）',
    `year`        int(11) DEFAULT NULL COMMENT '年份',
    `is_deleted`  tinyint(1) DEFAULT '0' COMMENT '是否删除（1：是，0：否）',
    `created_at`  datetime    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  datetime    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`  varchar(50) DEFAULT 'system' COMMENT '创建人',
    `updated_by`  varchar(50) DEFAULT 'system' COMMENT '更新人',
    PRIMARY KEY (`id`) USING BTREE,
    KEY           `idx_code` (`code`) USING BTREE,
    KEY           `idx_parent_code` (`parent_code`) USING BTREE,
    KEY           `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB
    COMMENT = '行政区地址信息表'
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC;