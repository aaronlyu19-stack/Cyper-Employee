/*
 客户中心：客户电话号码信息表
*/

-- ----------------------------
-- Table structure for customer_mobile_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_mobile_info`;
CREATE TABLE `customer_mobile_info`
(
    `id`          bigint(20) unsigned NOT NULL AUTO_INCREMENT comment '主键自增ID',
    `uid`         varchar(64)         NOT NULL comment '用户ID',
    `customer_no` varchar(64)                  DEFAULT NULL comment '客户ID',
    `channel`     varchar(25)         NOT NULL comment '渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段',
    `mobile`      varchar(20)                  DEFAULT NULL COMMENT '客户手机号码',
    `mobile_type` varchar(50)                  DEFAULT NULL comment '号码类型:常用手机、单位座机、备用号码、家庭号码、银行卡号码、注册号码',
    `is_valid`    boolean             NOT NULL default true comment '号码是否有效，例如是否能正常触达',
    `created_at`  datetime                     DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`  datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_customer_no` (`customer_no`),
    KEY `idx_uid_channel` (`uid`, `channel`),
    KEY `idx_mobile` (`mobile`),
    KEY `idx_updated_at` (`updated_at`)
) ENGINE = InnoDB
    COMMENT = '客户电话号码信息表'
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC;
