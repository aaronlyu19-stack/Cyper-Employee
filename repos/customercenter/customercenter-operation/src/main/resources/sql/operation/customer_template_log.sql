/*
 客户中心：客户信息模版表日志
*/

CREATE TABLE `customer_template_log`
(
    `id`            bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `tenant_id`     varchar(64) NOT NULL COMMENT '租户id',
    `code`          varchar(64) NOT NULL COMMENT '修改的模板字段编码',
    `change_attr`   varchar(64) NOT NULL COMMENT '修改的字符安编码属性',
    `template_type` varchar(64) NOT NULL COMMENT '模版分类',
    `action`        varchar(20)          DEFAULT NULL COMMENT '新建/更新/追加/删除',
    `biz_serial`    varchar(45)          DEFAULT NULL COMMENT '业务流水号',
    `last_info`     varchar(512)         DEFAULT NULL COMMENT '修改前数据',
    `curr_info`     varchar(512)         DEFAULT NULL COMMENT '修改后数据',
    `created_by`    varchar(45)          DEFAULT NULL COMMENT '创建人姓名',
    `created_uid`   varchar(45)          DEFAULT NULL COMMENT '创建人UID',
    `created_at`    datetime             DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`    datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY             `idx_created_at` (`created_at`),
    KEY             `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户信息模版表修改日志';