/*
 客户中心：客户联系人信息表
*/

-- ----------------------------
-- Table structure for customer_contact_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_contact_info`;
CREATE TABLE `customer_contact_info`
(
    `id`                  bigint(20) unsigned NOT NULL AUTO_INCREMENT comment '自增主键ID',
    `uid`                 varchar(64)         NOT NULL comment '用户ID',
    `customer_no`         varchar(64)                  DEFAULT NULL comment '客户ID',
    `channel`             varchar(25)         NOT NULL comment '渠道',
    `contact_type`        varchar(32)         NOT NULL comment '联系人类型：普通联系人、亲密联系人、紧急联系人',
    `contact_name`        varchar(64)         NOT NULL comment '联系人姓名',
    `contact_mobile`      varchar(50)            NOT NULL comment '联系人手机号码',
    `contact_relation`    varchar(32)         NOT NULL comment '联系人关系',
    `contact_source_type` char(1)                      DEFAULT NULL comment '联系人信息获取方式(R:通讯录获取,O:手填,T:推荐联系人)',
    `contact_order`       tinyint unsigned    NOT NULL default 1 COMMENT '联系人顺位:1，2，3，4等',
    `is_valid`            boolean             NOT NULL default true comment '联系人是否有效，例如是否能正常触达',
    `contact_info_remark` varchar(200)                 DEFAULT NULL comment '联系人备注',
    `created_at`          datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`          datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_customer_no` (`customer_no`),
    KEY `idx_contact_mobile` (`contact_mobile`),
    KEY `idx_uid_channel` (`uid`, `channel`),
    KEY `idx_updated_at` (`updated_at`)
) ENGINE = InnoDB
    COMMENT = '客户联系人信息表(用户手填第一第二等联系人)'
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4;
