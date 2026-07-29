/*
 客户中心：用户地址解析信息表
*/

-- ----------------------------
-- Table structure for customer_address_parse_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_address_parse_info`;
CREATE TABLE `customer_address_parse_info`
(
    `id`            bigint(20)  NOT NULL AUTO_INCREMENT COMMENT '自增主键ID',
    `uid`           varchar(45)       DEFAULT NULL COMMENT '用户uid',
    `customer_no`   varchar(64)       DEFAULT NULL comment '客户ID',
    `channel`       varchar(25) NOT NULL comment '渠道',
    `parse_type`    SMALLINT          DEFAULT NULL COMMENT '解析类型（1：身份证号码，2：身份证地址，3：手机号，4：LBS地址等）',
    `parse_value`   varchar(100)      DEFAULT NULL COMMENT '解析的值（身份证号码、身份证地址、手机号、LBS地址等）',
    `province_name` varchar(45)       DEFAULT NULL COMMENT '省份名称',
    `province_code` varchar(10)       DEFAULT NULL COMMENT '省份代码',
    `city_name`     varchar(45)       DEFAULT NULL COMMENT '城市名称',
    `city_code`     varchar(10)       DEFAULT NULL COMMENT '城市代码',
    `district_name` varchar(45)       DEFAULT NULL COMMENT '区/县名称',
    `district_code` varchar(10)       DEFAULT NULL COMMENT '区/县代码',
    `detail_address`       varchar(200)      DEFAULT NULL COMMENT '详细地址',
    `version`       SMALLINT unsigned DEFAULT NULL COMMENT '数据版本',
    `is_deleted`    tinyint(1)        DEFAULT 0 COMMENT '是否删除（1：是，0：否）',
    `created_at`    datetime          NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`    datetime          NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_uid_parse_type` (`uid`, `parse_type`),
    KEY `idx_updated_at` (`updated_at`),
    KEY `idx_created_at` (`created_at`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户地址解析信息表';
