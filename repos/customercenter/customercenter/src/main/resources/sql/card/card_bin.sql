/*
 客户中心：卡bin表
*/
CREATE TABLE `card_bin`
(
    `id`                 bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `card_bin`           varchar(45) NOT NULL COMMENT '发卡行识别码',
    `length`             int(8) NOT NULL COMMENT '卡号长度',
    `card_name`          varchar(45) DEFAULT NULL COMMENT '卡名(eg.中银JCB卡金卡)',
    `card_type`          varchar(45) DEFAULT NULL COMMENT '卡片类型：CREDIT（信用卡）, DEBIT(储蓄卡)',
    `bank_name`          varchar(45) DEFAULT NULL COMMENT '银行名称',
    `unipay_bank_code`   varchar(45) DEFAULT NULL COMMENT '银联银行代码',
    `baofu_bank_code`    varchar(45) DEFAULT NULL COMMENT '银行英文简称',
    `supernet_bank_code` varchar(45) DEFAULT NULL COMMENT '总行英文简称',
    `supernet_bank_no`   varchar(45) DEFAULT NULL COMMENT '总行行号',
    `valid`              tinyint(1) DEFAULT '1' COMMENT '是否有效（1：有效，0：无效）',
    `data_source`        varchar(32) DEFAULT 'system' COMMENT '来源（system：系统，paymentengine：支付引擎）',
    `created_at`         timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`         timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_card_bin` (`card_bin`,`length`),
    KEY                  `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='卡bin表';
