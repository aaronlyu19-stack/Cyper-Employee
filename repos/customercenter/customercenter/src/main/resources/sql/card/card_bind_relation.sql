CREATE TABLE `card_bind_relation`
(
    `id`           bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `uid`          varchar(45)          DEFAULT NULL COMMENT '用户id',
    `card_id`      varchar(45) NOT NULL COMMENT '银行卡id',
    `bind_channel` varchar(45)          DEFAULT NULL COMMENT '绑定渠道',
    `asset_bank`   varchar(45)          DEFAULT NULL COMMENT '绑定资方',
    `asset_id`     varchar(45)          DEFAULT NULL COMMENT '绑定资方对应资金包',
    `default_card` tinyint(1) DEFAULT NULL COMMENT '是否是默认卡',
    `created_at`   timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY            `idx_card_id` (`card_id`),
    KEY            `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='卡-资方绑定关系表';
