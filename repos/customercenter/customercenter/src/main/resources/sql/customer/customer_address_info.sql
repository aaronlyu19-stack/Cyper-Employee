/*
 客户中心：客户地址信息表
*/

-- ----------------------------
-- Table structure for customer_address_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_address_info`;
CREATE TABLE `customer_address_info`
(
    `id`             bigint(20) unsigned NOT NULL AUTO_INCREMENT comment '主键自增ID',
    `uid`            varchar(64)         NOT NULL comment '用户ID',
    `customer_no`    varchar(64)                  DEFAULT NULL comment '客户ID',
    `channel`        varchar(25)         NOT NULL comment '渠道',
    `address_id`     varchar(64)         NOT NULL comment '地址ID',
    `address_type`   varchar(20)                  DEFAULT NULL comment '地址类型:申请LBS地址、借款LBS地址、户籍地址、工作单位地址、通讯地址、居住地址',
    `address`        varchar(200)                 DEFAULT NULL comment '地址,所在城市',
    `detail_address` varchar(200)                 DEFAULT NULL comment '详细地址',
    `province`       varchar(100)                 DEFAULT NULL COMMENT '地址所在-省',
    `city`           varchar(200)                 DEFAULT NULL COMMENT '地址所在-市',
    `country_town`   varchar(200)                 DEFAULT NULL COMMENT '地址所在-区',
    `longitude`       varchar(50)                  DEFAULT NULL COMMENT '经度（LBS）',
    `latitude`       varchar(50)                  DEFAULT NULL COMMENT '纬度（LBS）',
    `created_at`     datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`     datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_customer_no` (`customer_no`),
    KEY `idx_uid_channel` (`uid`, `channel`),
    KEY `idx_address_id` (`address_id`),
    KEY `idx_updated_at` (`updated_at`)

) ENGINE = InnoDB
    COMMENT = '客户地址信息表'
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC;
