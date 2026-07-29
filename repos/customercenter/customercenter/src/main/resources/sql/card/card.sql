/*
 客户中心：绑定卡信息表
*/
CREATE TABLE `card`
(
    `id`                   bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `uid`                  varchar(45) NOT NULL COMMENT '用户id',
    `card_id`              varchar(45) NOT NULL COMMENT '银行卡uuid（内部生产）',
    `card_no`              varchar(45) NOT NULL COMMENT '银行卡四要素_银行卡卡号（卡四要素）',
    `customer_no`          varchar(64) NOT NULL COMMENT '客户号',
    `card_type`            varchar(45) NOT NULL COMMENT '卡片类型：CREDIT（信用卡）, DEBIT(储蓄卡)',
    `account_type`         varchar(45)          DEFAULT NULL COMMENT '卡账户类型（1类户，2类户）',
    `mobile`               varchar(45)          DEFAULT NULL COMMENT '银行卡四要素_银行预留手机号',
    `name`            varchar(45)          DEFAULT NULL COMMENT '银行卡四要素_用户或客户姓名',
    `certificate_no`       varchar(45)          DEFAULT NULL COMMENT '银行卡四要素_证件号',
    `certificate_type`     varchar(16)          DEFAULT NULL COMMENT '证件类型，1：身份证',
    `owner`                tinyint(1) DEFAULT NULL COMMENT '该卡是否属于当前用户',
    `card_bin`             varchar(20) NOT NULL COMMENT '发卡行识别码',
    `credit_card_limit`    int(11) DEFAULT NULL COMMENT '信用卡额度',
    `credit_card_due_date` varchar(45)          DEFAULT NULL COMMENT '信用卡还款日',
    `data_source`          varchar(45)          DEFAULT NULL COMMENT '数据来源',
    `created_at`           timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`           timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uniq_card_no_uid` (`card_no`,`uid`),
    KEY                    `idx_card_id` (`card_id`),
    KEY                    `idx_uid` (`uid`),
    KEY                    `idx_customer_no` (`customer_no`),
    KEY                    `idx_updated_at` (`updated_at`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC COMMENT ='绑定卡信息表';
