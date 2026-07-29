/*
 客户中心：客户名下房产信息表
*/

-- ----------------------------
-- Table structure for customer_house_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_house_info`;
CREATE TABLE `customer_house_info`
(
    `id`             bigint(20) unsigned NOT NULL AUTO_INCREMENT comment '主键自增ID',
    `uid`            varchar(64)         NOT NULL comment '用户ID',
    `customer_no`    varchar(64)                  DEFAULT NULL comment '客户ID',
    `channel`        varchar(25)         NOT NULL comment '渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段',
    `house_detail_address`       varchar(200)                 DEFAULT NULL comment '房产地址',
    `house_property` varchar(200)                 DEFAULT NULL comment '房产属性：居住、金融、学区、户籍',
    `house_period`   int(2)                       DEFAULT NULL comment '产权：70、50',
    `license_img_id` varchar(45)                  DEFAULT NULL comment '产证影像id',
    `purchase_date`  datetime                     DEFAULT NULL comment '房产购买时间',
    `created_at`     datetime                     DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`     datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_uid_channel` (`uid`, `channel`),
    KEY `idx_customer_no` (`customer_no`),
    KEY `idx_updated_at` (`updated_at`)
) ENGINE = InnoDB
    COMMENT = '客户名下房产信息表'
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC;
