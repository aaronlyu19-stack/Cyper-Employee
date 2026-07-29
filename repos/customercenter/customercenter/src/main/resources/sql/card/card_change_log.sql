/*
 客户中心：卡操作记录表
*/
CREATE TABLE `card_change_log`
(
    `id`               bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `uid`              varchar(45) NOT NULL COMMENT '用户id',
    `customer_no`      varchar(64)          DEFAULT '' COMMENT '客户号',
    `card_id`          varchar(45)          DEFAULT '' COMMENT '银行卡id',
    `card_no`          varchar(45) NOT NULL DEFAULT '' COMMENT '银行卡卡号',
    `card_type`        varchar(45)          DEFAULT NULL COMMENT '卡类型 CREDIT, DEBI',
    `old_mobile`       varchar(45)          DEFAULT NULL COMMENT '旧手机号（修改手机号时）',
    `new_mobile`       varchar(45)          DEFAULT NULL COMMENT '新手机号（修改手机号时）',
    `change_type`      varchar(50)          DEFAULT NULL COMMENT '操作类型（BIND, UNBIND, ADD_FUNCTION, REMOVE_FUNCTION，CLOSE_ACCOUNT）',
    `change_source`    varchar(50)          DEFAULT NULL COMMENT '操作来源',
    `change_status`    varchar(45)          DEFAULT NULL COMMENT '变更状态，部分变更场景需要落入状态',
    `change_scene`     varchar(45)          DEFAULT NULL COMMENT '变更场景',
    `change_channel`   varchar(45)          DEFAULT NULL COMMENT '变更渠道（绑定/解绑渠道）',
    `change_serial`    varchar(45)          DEFAULT NULL COMMENT '变更关联业务流水号',
    `asset_bank`       varchar(45)          DEFAULT NULL COMMENT '变更卡所属资方',
    `asset_product_id` varchar(50)          DEFAULT NULL COMMENT '变更卡所属资金包',
    `reason`           varchar(50)          DEFAULT NULL COMMENT '变更原因/变更失败原因',
    `created_at`       timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`       timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY                `idx_updated_at` (`updated_at`),
    KEY                `idx_card_id` (`card_id`),
    KEY                `idx_customer_no` (`customer_no`),
    KEY                `idx_uid` (`uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='卡操作记录表';
