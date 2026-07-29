/*
 客户中心：客户名下投保信息表
*/

-- ----------------------------
-- Table structure for customer_insurance_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_insurance_info`;
CREATE TABLE `customer_insurance_info`
(
    `id`                    bigint(20) unsigned NOT NULL AUTO_INCREMENT comment '主键自增ID',
    `uid`                   varchar(64)         NOT NULL comment '用户ID',
    `customer_no`           varchar(64)                  DEFAULT NULL comment '客户ID',
    `channel`               varchar(25)         NOT NULL comment '渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段',
    `insurance_type`        varchar(20)                  DEFAULT NULL comment '保单类型：寿险、意外保险',
    `payment_amount_yearly` int                          DEFAULT NULL comment '缴费金额(分)',
    `insurance_img_id`      varchar(45)                  DEFAULT NULL comment '保单影像id',
    `created_at`            datetime                     DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`            datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_uid_channel` (`uid`, `channel`),
    KEY `idx_customer_no` (`customer_no`),
    KEY `idx_updated_at` (`updated_at`)
) ENGINE = InnoDB
    COMMENT = '客户名下投保信息表'
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC;
