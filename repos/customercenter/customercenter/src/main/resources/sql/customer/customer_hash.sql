CREATE TABLE `customer_hash`
(
    `id`                              bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键自增ID',
    `uid`                             varchar(36)                  DEFAULT NULL COMMENT '用户id',
    `name`                            varchar(45)                  DEFAULT NULL COMMENT '用户或客户姓名',
    `mobile`                          varchar(20)                  DEFAULT NULL COMMENT '用户手机号',
    `certificate_no`                  varchar(45)                  DEFAULT NULL COMMENT '身份证号',
    `certificate_no_md5`             varchar(32)                  DEFAULT NULL COMMENT '身份证md5',
    `mobile_md5`                     varchar(32)                  DEFAULT NULL COMMENT '手机号md5',
    `mobile_certificate_no_md5`      varchar(32)                  DEFAULT NULL COMMENT '手机号+身份证md5',
    `certificate_no_mobile_md5`      varchar(32)                  DEFAULT NULL COMMENT '身份证+手机号md5',
    `name_mobile_md5`                varchar(32)                  DEFAULT NULL COMMENT '姓名+手机号md5',
    `name_certificate_no_md5`        varchar(32)                  DEFAULT NULL COMMENT '姓名+身份证md5',
    `mobile_certificate_no_name_md5` varchar(32)                  DEFAULT NULL COMMENT '手机号+身份证+姓名md5',
    `certificate_no_sha256`           varchar(64)                  DEFAULT NULL COMMENT '身份证号Sha256',
    `created_at`                      datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`                      datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_uid` (`uid`),
    KEY `idx_certificate_no` (`certificate_no`) USING BTREE,
    KEY `idx_certificate_no_md5` (`certificate_no_md5`) USING BTREE,
    KEY `idx_mobile` (`mobile`) USING BTREE,
    KEY `idx_mobile_md5` (`mobile_md5`) USING BTREE,
    KEY `idx_name_mobile_md5` (`name_mobile_md5`) USING BTREE,
    KEY `idx_name_certificate_no_md5` (`name_certificate_no_md5`) USING BTREE,
    KEY `idx_mobile_certificate_no_name_md5` (`mobile_certificate_no_name_md5`) USING BTREE,
    KEY `idx_mobile_certificate_no_md5` (`mobile_certificate_no_md5`) USING BTREE,
    KEY `idx_certificate_no_mobile_md5` (`certificate_no_mobile_md5`) USING BTREE,
    KEY `idx_certificate_no_sha256` (`certificate_no_sha256`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8 COMMENT ='客户信息hash表，API撞库使用';