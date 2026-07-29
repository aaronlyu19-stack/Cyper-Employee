/*
 客户中心：注销用户绑定卡信息表
*/
CREATE TABLE `card_backup`
(
    `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `uid` varchar(45) NOT NULL COMMENT '用户id',
    `card_id` varchar(45) NOT NULL COMMENT '银行卡uuid（内部生产）',
    `card_no` varchar(45) NOT NULL COMMENT '银行卡卡号',
    `customer_no` varchar(64) NOT NULL COMMENT '客户号',
    `card_type` varchar(45) NOT NULL COMMENT '卡片类型：CREDIT（信用卡）, DEBIT(储蓄卡)',
    `account_type` varchar(45) DEFAULT NULL COMMENT '卡账户类型（1类户，2类户）',
    `bind_channels` varchar(500) DEFAULT NULL COMMENT '绑定渠道，多个以逗号分隔',
    `mobile` varchar(45) DEFAULT NULL COMMENT '银行预留手机号',
    `name` varchar(45) DEFAULT NULL COMMENT '用户或客户姓名',
    `card_bin` varchar(20) NOT NULL COMMENT '发卡行识别码',
    `credit_card_limit` int(11) DEFAULT NULL COMMENT '信用卡额度',
    `credit_card_due_date` varchar(45) DEFAULT NULL COMMENT '信用卡还款日',
    `certificate_no` varchar(45) DEFAULT NULL COMMENT '证件号（卡四要素）',
    `certificate_type` varchar(16) DEFAULT NULL COMMENT '证件类型，1：身份证',
    `owner` tinyint(1) DEFAULT NULL COMMENT '该卡是否属于当前用户',
    `data_source` varchar(45) DEFAULT NULL COMMENT '数据来源',
    `closed_at` timestamp NULL DEFAULT NULL COMMENT '注销时间',
    `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY                    `idx_card_id` (`card_id`),
    KEY                    `idx_card_no` (`card_no`),
    KEY                    `idx_uid` (`uid`),
    KEY                    `idx_customer_no` (`customer_no`),
    KEY                    `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='绑卡注销备份表';
