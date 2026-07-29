/*
 客户中心：姓名黑名单
*/

CREATE TABLE `customer_invalid_black_name`
(
    `id`         bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
    `name`       varchar(32)       DEFAULT NULL COMMENT '姓名',
    `created_at` datetime          DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY          `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='姓名黑名单';