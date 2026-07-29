/*
 客户中心：敏感信息访问日志表
*/
CREATE TABLE `sensitive_access_log`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `uid`         varchar(64)  NOT NULL COMMENT 'uid index',
    `access_uid`  varchar(64)  NOT NULL COMMENT '访问用户UID',
    `access_bpm`  varchar(64)           DEFAULT NULL COMMENT '访问BPM工单',
    `description` varchar(128) NOT NULL COMMENT '访问说明',
    `created_at`  datetime              DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `id` (`id`),
    KEY           `idx_uid` (`uid`),
    KEY           `idx_created_at` (`created_at`),
    KEY           `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='系统配置';