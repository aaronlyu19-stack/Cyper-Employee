/*
 客户中心：客户渠道信息表/二级信息表
*/

-- ----------------------------
-- Table structure for customer_channel_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_channel_info`;
CREATE TABLE `customer_channel_info`
(
    `id`                   bigint(20) unsigned NOT NULL AUTO_INCREMENT comment '主键自增ID',
    `uid`                  varchar(64) NOT NULL comment '用户ID',
    `customer_no`          varchar(64)          DEFAULT NULL comment '客户ID',
    `channel`              varchar(25) NOT NULL comment '渠道',
    `mobile`               varchar(20)          DEFAULT NULL COMMENT '渠道给的手机号，可能是空',
    `face_ids`             varchar(200)         DEFAULT NULL comment '人脸id列表3~4张,多张用英文逗号分隔',
    `certificate_front_id` varchar(45)          DEFAULT NULL comment '证件影像最新正面imageId',
    `certificate_back_id`  varchar(45)          DEFAULT NULL comment '证件影像最新反面imageId',
    `marriage`             varchar(45)          DEFAULT NULL COMMENT '婚姻状态：未婚、已婚、其他',
    `academic`             varchar(45)          DEFAULT NULL COMMENT '学历：小学、初中、高中（职高，高技、中专）、大专、本科、硕士研究生、博士研究生',
    `degree`               varchar(32)          DEFAULT NULL comment '学位信息:博士|硕士|学士',
    `income`               varchar(64)          DEFAULT NULL COMMENT '个人收入等级，L1：1千及以下、L2：1～3千、L3：3～5千、L4：5千～1万、L5：1～2万、L6：2万以上',
    `income_lower_limit`   int                  default null comment '收入下限',
    `income_upper_limit`   int                  default null comment '收入上限',
    `email`                varchar(200)         DEFAULT NULL COMMENT '邮箱账号',
    `wechat_account`       varchar(100)         DEFAULT NULL COMMENT '微信帐号',
    `alipay_account`       varchar(100)         DEFAULT NULL COMMENT '支付宝账号',
    `address`              varchar(200)         DEFAULT NULL COMMENT '渠道给的地址',
    `detail_address`       varchar(200)         DEFAULT NULL COMMENT '渠道给的详细地址',
    `province`             varchar(200)         DEFAULT NULL COMMENT '省（LBS）',
    `city`                 varchar(200)         DEFAULT NULL COMMENT '城市（LBS）',
    `country_town`         varchar(200)         DEFAULT NULL COMMENT '镇(LBS)',
    `longitude`            varchar(50)          DEFAULT NULL COMMENT '经度（LBS）',
    `latitude`             varchar(50)          DEFAULT NULL COMMENT '纬度（LBS）',
    `created_at`           datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`           datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY                    `idx_customer_no` (`customer_no`),
    KEY                    `idx_channel_uid` (`uid`, `channel`),
    KEY                    `idx_created_at` (`created_at`),
    KEY                    `idx_updated_at` (`updated_at`)
) ENGINE = InnoDB
    COMMENT = '客户中心渠道表(二级信息表)'
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC;
