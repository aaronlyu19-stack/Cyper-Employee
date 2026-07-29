/*
 客户中心：运营端用户操作日志表，信安要求；保存半年数据即可
*/
CREATE TABLE `user_operation_log`
(
    `id`               bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `uid`              varchar(64) NOT NULL AUTO_INCREMENT COMMENT '客户UID',
    `customer_no`      varchar(64) DEFAULT NULL AUTO_INCREMENT COMMENT '客户号',
    `operation_by`     varchar(64)       DEFAULT NULL COMMENT '操作人UID index',
    `operator_name`    varchar(64)       DEFAULT NULL COMMENT '操作人者姓名',
    `operation_type`   varchar(64)       DEFAULT 'QUERY' COMMENT '操作类型: QUERY(查询) MODIFY(修改)',
    `operator_ip`      varchar(64)       DEFAULT NULL COMMENT '操作人IP',
    `data_type`        varchar(64)       DEFAULT NULL COMMENT '访问数据类型',
    `operation_result` json              DEFAULT NULL COMMENT '访问结果',
    `created_at`       datetime          DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`       datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_id` (`id`),
    KEY                `idx_uid` (`uid`),
    KEY                `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='运营端用户操作日志表';