/*
 客户中心：客户主信息变更明细记录表
*/

-- ----------------------------
-- Table structure for customer_change_detail
-- ----------------------------
DROP TABLE IF EXISTS `customer_change_detail`;
create table `customer_change_detail`
(
    `id`                     bigint unsigned not null AUTO_INCREMENT comment '主键ID',
    `uid`                    varchar(64) NOT NULL COMMENT '用户ID',
    `biz_serial`             varchar(64)          DEFAULT NULL COMMENT '业务流水号',
    `name`                   varchar(200)         DEFAULT NULL COMMENT '客户姓名',
    `gender`                 varchar(10)          DEFAULT NULL COMMENT '性别,男、女、未知',
    `nationality`            varchar(25) NOT NULL DEFAULT '中国' COMMENT '国籍，中国',
    `certificate_type`       varchar(20)          DEFAULT '身份证' COMMENT '证件类型，身份证、护照',
    `certificate_no`         varchar(25)          DEFAULT NULL COMMENT '证件号码，目前只有身份证号码',
    `nation`                 varchar(30)          DEFAULT NULL COMMENT '客户民族',
    `birth_place`            varchar(200)         DEFAULT NULL COMMENT '籍贯',
    `identification_address` varchar(200)         DEFAULT NULL COMMENT '身份证地址',
    `certificate_valid_from` varchar(20)          DEFAULT NULL COMMENT '证件有效期开始',
    `certificate_valid_to`   varchar(20)          DEFAULT NULL COMMENT '证件有效期结束',
    `issue_group`            varchar(45)          DEFAULT NULL COMMENT '发证机关',
    `certificate_front_id`   varchar(45)          DEFAULT NULL COMMENT '正面imageId',
    `certificate_back_id`    varchar(45)          DEFAULT NULL COMMENT '反面imageId',
    `latest_mobile`          varchar(20)          DEFAULT NULL COMMENT '最新联系手机号码',
    `latest_detail_address`  varchar(200)         DEFAULT NULL COMMENT '最新联系地址',
    `data_type`              varchar(32)          DEFAULT NULL COMMENT '数据类型：before_change变更前|after_change变更后',
    `created_at`             datetime             DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`             datetime             DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY                      `idx_uid` (`uid`),
    key                      `idx_updated_at` (`updated_at`)
) COMMENT='客户主信息变更明细记录表';