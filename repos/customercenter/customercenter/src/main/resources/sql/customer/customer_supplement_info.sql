/*
 客户中心：客户补件信息表
*/

-- ----------------------------
-- Table structure for customer_supplement_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_supplement_info`;
CREATE TABLE `customer_supplement_info`
(
    `id`                  bigint(20) unsigned NOT NULL auto_increment COMMENT '主键id',
    `customer_no`         varchar(64) NULL COMMENT '客户ID',
    `uid`                 char(36)    NOT NULL COMMENT '用户id',
    `channel`             varchar(50) NOT NULL COMMENT '渠道',
    `biz_serial`          varchar(50) NOT NULL COMMENT '业务流水号',
    `type`                varchar(50) NULL COMMENT '补件类型',
    `scene`               varchar(50) NULL COMMENT '场景一级',
    `sec_scene`           varchar(50) NULL COMMENT '二级场景',
    `tag`                 varchar(50) NULL COMMENT '标签',
    `supplement_info`     text        NOT NULL COMMENT '补件信息',
    `data_isolation_flag` tinyint unsigned NULL COMMENT '数据隔离标志（1：隔离，0：不隔离）',
    `created_at`          datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`          datetime NULL DEFAULT CURRENT_TIMESTAMP on update CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY                   `idx_uid_channel` (`uid`,`channel`) USING BTREE,
    KEY                   `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='客户补件表';