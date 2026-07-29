/*
 客户中心：客户信息模版表字段配置表
*/
CREATE TABLE `customer_template_properties`
(
    `id`                           bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `tenant_id`                    varchar(64) NOT NULL COMMENT '租户id',
    `code`                         varchar(64) NOT NULL COMMENT '信息字段编码',
    `name`                         varchar(64) NOT NULL COMMENT '信息字段名称',
    `template_type`                varchar(64) NOT NULL COMMENT '模版分类， 基本信息， 联系人信息， 工作信息， 地址信息',
    `level`                        varchar(64) NOT NULL COMMENT '信息分级',
    `description`                  varchar(500)         DEFAULT NULL COMMENT '信息含义',
    `is_channel_diff`              tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否区分渠道',
    `is_required_after_real_named` tinyint(1) NOT NULL DEFAULT '0' COMMENT '实名后必填',
    `is_customer_no_unique`        tinyint(1) NOT NULL DEFAULT '0' COMMENT '客户编号唯一',
    `maintenance_department`       varchar(256)         DEFAULT NULL COMMENT '来源部门，多个以逗号隔开',
    `is_enum_data_required`        tinyint(1) NOT NULL DEFAULT '0' COMMENT '枚举值要求',
    `update_limit`                 int(11) DEFAULT NULL COMMENT '最大更新频率（每天）',
    `report_type`                  varchar(256)         DEFAULT NULL COMMENT
        '字段上报类型，如：credit征信上报，focusloan_report小贷金融办办上报，guarantee_report融担金融办办上报',
    `is_sensitive_data`            tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否敏感数据',
    `sensitive_data_level`         varchar(45) NOT NULL COMMENT '敏感数据等级',
    `feature_key`                  varchar(45)          DEFAULT NULL COMMENT '关联取值输入项Key',
    `feature_key_description`      varchar(500)         DEFAULT NULL COMMENT '输入项说明',
    `created_by`                   varchar(45)          DEFAULT NULL COMMENT '创建人',
    `updated_by`                   varchar(45)          DEFAULT NULL COMMENT '更新人',
    `created_uid`                  varchar(45)          DEFAULT NULL COMMENT '创建人UID',
    `updated_uid`                  varchar(45)          DEFAULT NULL COMMENT '更新人UID',
    `created_at`                   datetime             DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`                   datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY                            `idx_code_tenant_id` (`code`,`tenant_id`),
    KEY                            `idx_created_at` (`created_at`),
    KEY                            `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='客户信息模版表字段配置表';

