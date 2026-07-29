/*
 客户中心：号码服务表
*/

-- ----------------------------
-- Table structure for customer_contact_collection
-- ----------------------------
DROP TABLE IF EXISTS `customer_contact_collection`;
CREATE TABLE `customer_contact_collection`
(
    `id`                bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `uid`               varchar(36) NOT NULL COMMENT '用户id',
    `customer_no`       varchar(64)          DEFAULT NULL comment '客户ID',
    `channel`           varchar(25) NOT NULL COMMENT '渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段',
    `mobile`             varchar(50) NOT NULL COMMENT '手机号码',
    `mobile_md5`         varchar(32) NOT NULL COMMENT '手机号码md5',
    `mobile_sha256`      varchar(256)         DEFAULT NULL COMMENT '手机号码的sha256',
    `phone_category`    varchar(10)          DEFAULT NULL COMMENT '号码类别',
    `phone_type`        varchar(40) NOT NULL COMMENT '号码类型',
    `source_scene`      varchar(40)          DEFAULT NULL COMMENT '来源场景',
    `source_system`     varchar(20) NOT NULL COMMENT '来源应用',
    `use_relation`      varchar(40)          DEFAULT NULL COMMENT '号码使用者和用户关系',
    `use_name`          varchar(50)          DEFAULT NULL COMMENT '号码使用者姓名',
    `extend_info`       varchar(500)         DEFAULT NULL COMMENT '扩展信息',
    `phone_type_latest` char(1)     NOT NULL default '1' COMMENT '最新记录标识 1：最新 其他：不是最新',
    `created_at`        timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`        timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY                 `idx_updated_at` (`updated_at`),
    KEY                 `idx_upn` (`uid`, `phone_type`, `phone_type_latest`),
    KEY                 `idx_customer_no` (`customer_no`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='号码服务表(主要是贷后写入的号码)';
