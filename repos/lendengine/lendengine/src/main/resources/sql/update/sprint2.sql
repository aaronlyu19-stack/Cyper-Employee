use
lendengine;


-- 大字段信息表
DROP TABLE IF exists `t_extension`;
CREATE TABLE `t_extension`
(
    `id`        bigint(20) NOT NULL AUTO_INCREMENT,
    `ext_no`    char(64) NOT NULL COMMENT '字段编码',
    `content`   text     NOT NULL COMMENT '字段内容',
    `create_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_ext_no` (`ext_no`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COMMENT='大字段信息表';

-- 修改借款申请表字段
ALTER TABLE `t_lend_apply` DROP ext_field;
ALTER TABLE `t_lend_apply`
    add ext_no char(64) DEFAULT NULL COMMENT '大字段码';

ALTER TABLE `t_lend_apply`
    add account_type varchar(32) DEFAULT NULL COMMENT '真实账户类型';
ALTER TABLE `t_lend_trans`
    add account_type varchar(32) DEFAULT NULL COMMENT '真实账户类型';

--添加索引
ALTER TABLE t_lend_record
    add index `idx_create_at` (`created_at`);

-- 异常借款记录表
DROP TABLE IF exists `t_block_lend`;
CREATE TABLE `t_block_lend`
(
    `id`                    int(11) unsigned NOT NULL AUTO_INCREMENT,
    `created_at`            datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`            datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_by`             varchar(64) NOT NULL,
    `update_by`             varchar(64) NOT NULL,
    `order_no`              varchar(64) NOT NULL COMMENT '核心订单号',
    `asset_bank`            varchar(32) NOT NULL DEFAULT '' COMMENT '放款方编号',
    `apply_time`            datetime    NOT NULL COMMENT '借款申请时间',
    `block_status`          varchar(32) NOT NULL COMMENT '阻塞状态',
    `block_desc`            varchar(128)         DEFAULT NULL COMMENT '阻塞说明',
    `asset_bank_biz_serial` varchar(64) NOT NULL COMMENT '放款方业务凭证号',
    `block_handle_type`     varchar(32) NOT NULL COMMENT '阻塞解决方式',
    `handle_msg`            varchar(128)         DEFAULT NULL COMMENT '处理说明',
    `version_number`        int(10) unsigned NOT NULL DEFAULT '1' COMMENT '版本控制',
    `lend_source`           varchar(32) NOT NULL,
    `asset_product_id`      varchar(32)          DEFAULT '' COMMENT '放款放产品编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_asset_bank_biz_serial` (`asset_bank_biz_serial`) USING BTREE,
    KEY                     `idx_create_at` (`created_at`) USING BTREE,
    KEY                     `idx_order_no` (`order_no`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4;