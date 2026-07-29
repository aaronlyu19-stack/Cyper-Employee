/*
 客户中心：客户管制表
*/

CREATE TABLE `customer_block`
(
    `id`               bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `uid`              varchar(64) NOT NULL COMMENT '用户ID',
    `customer_no`      varchar(64) NOT NULL COMMENT 'customer_no index',
    `block_start_time` datetime    NOT NULL COMMENT '管制生效时间',
    `block_end_time`   datetime    NOT NULL COMMENT '管制终止时间',
    `block_status`     varchar(64) NOT NULL COMMENT '管制状态， INIT(初始化), BLOCK（管制中）, UNBLOCK（接触管制，管制失效）',
    `block_type`       varchar(64) NOT NULL COMMENT '管制类型,身份证，人脸等',
    `block_reason`    varchar(64)          DEFAULT NULL COMMENT '管制原因',
    `created_by`       varchar(45)          DEFAULT NULL COMMENT '创建人',
    `updated_by`       varchar(45)          DEFAULT NULL COMMENT '更新人',
    `created_at`       datetime             DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`       datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `id` (`id`),
    KEY                `idx_uid` (`uid`),
    KEY                `idx_customer_no` (`customer_no`),
    KEY                `idx_created_at` (`created_at`),
    KEY                `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='客户管制表';