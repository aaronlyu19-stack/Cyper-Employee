CREATE TABLE `approval_log`
(
    `id`              bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `tenant_id`       varchar(64) NOT NULL COMMENT '租户id',
    `code`            varchar(64)          DEFAULT NULL COMMENT '信息字段编码',
    `template_type`   varchar(64) NOT NULL COMMENT '模版分类， 基本信息 联系人信息，工作信息，地址信息',
    `approval_type`   varchar(64) NOT NULL DEFAULT 'CUSTOMER_TEMPLATE' COMMENT '审批类型 CUSTOMER_TEMPLATE',
    `approval_no`     varchar(255)         DEFAULT NULL COMMENT '审批编号',
    `biz_serial`      varchar(255)         DEFAULT NULL COMMENT '流水号',
    `request_config`  json                 DEFAULT NULL COMMENT '请求的配置参数',
    `original_config` json                 DEFAULT NULL COMMENT '原有的配置',
    `approval_status` varchar(20)          DEFAULT NULL COMMENT '状态：AUDITED(审批通过(不生效))/REFUSE(审批拒绝)/SUCCESS(生效)',
    `created_by`      varchar(45)          DEFAULT NULL COMMENT '创建人',
    `created_uid`     varchar(45)          DEFAULT NULL COMMENT '创建人UID',
    `created_at`      datetime             DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`      datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY               `idx_code_tenant_id` (`code`,`tenant_id`),
    KEY               `idx_created_at` (`created_at`),
    KEY               `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='审批记录表';