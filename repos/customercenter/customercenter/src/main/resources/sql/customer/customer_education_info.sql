/*
 客户中心：客户渠道信息表/教育信息表
*/

-- ----------------------------
-- Table structure for customer_education_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_education_info`;
create table `customer_education_info`
(
    `id`               bigint unsigned not null AUTO_INCREMENT comment '主键ID',
    `uid`              varchar(64) NOT NULL comment '用户ID',
    `customer_no`      varchar(64) DEFAULT NULL comment '客户ID',
    `channel`          varchar(25) NOT NULL comment '渠道',
    `education`        varchar(64) NOT NULL comment '学历',
    `major`            varchar(64) DEFAULT NULL COMMENT '专业',
    `school`           varchar(128) comment '毕业院校',
    `school_system`    varchar(128) comment '教育性质',
    `education_img_id` varchar(256) comment '学历证书影像件ID',
    `created_at`       datetime    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`       datetime    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY                `idx_customer_no` (`customer_no`),
    KEY                `idx_channel_uid` (`uid`, `channel`),
    KEY                `idx_updated_at` (`updated_at`)
) COMMENT = '客户教育信息表';