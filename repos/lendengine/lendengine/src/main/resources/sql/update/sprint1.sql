use
lendengine;

CREATE TABLE `t_event`
(
    `id`                  bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `create_time`         datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_by`           varchar(64)          DEFAULT NULL COMMENT '创建人',
    `biz_serial`          varchar(64) NOT NULL COMMENT '业务序列号',
    `modify_time`         datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录修改时间，YYYYMMDDHHmmSS，默认时间表示',
    `modify_by`           varchar(32)          DEFAULT NULL COMMENT '修改记录的操作人编号',
    `event_no`            char(64)    NOT NULL COMMENT '编号',
    `event_type`          varchar(64) NOT NULL COMMENT '类型',
    `event_data_json_str` mediumtext COMMENT '事件数据',
    `next_handle_time`    datetime    NOT NULL COMMENT '下次处理时间',
    `handled_times`       int(6) NOT NULL COMMENT '已处理次数',
    `finish_time`         datetime             DEFAULT NULL COMMENT '处理完成时间',
    `last_handle_time`    datetime             DEFAULT NULL COMMENT '上次处理时间',
    `last_handle_msg`     varchar(512)         DEFAULT NULL COMMENT '上次处理消息',
    `handled`             varchar(32) NOT NULL COMMENT '是否已处理',
    `system_no`           varchar(32)          DEFAULT NULL COMMENT '系统编号',
    `fversion`            int(11) NOT NULL DEFAULT '1' COMMENT '版本号',
    `relation_event_no`   varchar(64)          DEFAULT NULL COMMENT '关联事件编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_event_no` (`event_no`) USING BTREE,
    UNIQUE KEY `uk_biz_serial` (`biz_serial`) USING BTREE,
    KEY                   `idx_event_create_at` (`create_time`) USING BTREE,
    KEY                   `idx_event_next_handle_time` (`next_handle_time`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8mb4;

CREATE TABLE `t_event_his`
(
    `event_no`            char(64)    NOT NULL COMMENT '编号',
    `biz_serial`          varchar(64)  DEFAULT NULL COMMENT '业务序列号',
    `create_time`         datetime    NOT NULL COMMENT '创建时间',
    `create_by`           varchar(64)  DEFAULT NULL COMMENT '创建人',
    `modify_time`         datetime    NOT NULL COMMENT '记录修改时间，YYYYMMDDHHmmSS，默认时间表示',
    `modify_by`           varchar(64)  DEFAULT NULL COMMENT '修改记录的操作人编号',
    `event_type`          varchar(64) NOT NULL COMMENT '类型',
    `event_data_json_str` mediumtext COMMENT '事件数据',
    `next_handle_time`    datetime    NOT NULL COMMENT '下次处理时间',
    `handled_times`       int(6) NOT NULL COMMENT '已处理次数',
    `finish_time`         datetime     DEFAULT NULL COMMENT '处理完成时间',
    `last_handle_time`    datetime     DEFAULT NULL COMMENT '上次处理时间',
    `last_handle_msg`     varchar(512) DEFAULT NULL COMMENT '上次处理消息',
    `handled`             varchar(32) NOT NULL COMMENT '是否已处理',
    `system_no`           varchar(32) NOT NULL COMMENT '系统编号',
    `insert_time`         datetime    NOT NULL COMMENT '插入时间',
    `relation_event_no`   varchar(64)  DEFAULT NULL COMMENT '关联事件编号',
    PRIMARY KEY (`event_no`),
    KEY                   `idx_event_create_at` (`create_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

alter table t_lend_record
    add column `lend_snapshot` text;

-- ----------------------------
-- Table structure for t_lend_fail_log
-- ----------------------------
DROP TABLE IF EXISTS `t_lend_fail_log`;
CREATE TABLE `t_lend_fail_log`
(
    `id`               bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `uid`              char(45)    NOT NULL COMMENT '用户id',
    `order_no`         varchar(64) NOT NULL COMMENT '订单号',
    `asset_bank`       varchar(32)          DEFAULT NULL,
    `asset_product_id` varchar(32)          DEFAULT NULL,
    `failed_reason`    varchar(256)         DEFAULT NULL COMMENT '失败原因',
    `content`          text COMMENT 'message',
    `created_at`       datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`       datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY                `idx_order_no` (`order_no`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

