/*
 客户中心：客户名下公司信息表
企业名称
企业地址
注册日期
企业性质
行业分类
单位性质
年营业额
*/

-- ----------------------------
-- Table structure for customer_company_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_company_info`;
CREATE TABLE `customer_company_info`
(
    `id`                         bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键自增ID',
    `uid`                        varchar(64) NOT NULL COMMENT '用户ID',
    `customer_no`                varchar(64)          DEFAULT NULL COMMENT '客户ID',
    `channel`                    varchar(25)          DEFAULT NULL COMMENT '渠道',
    `unified_social_credit_code` varchar(60)          DEFAULT NULL COMMENT '统一社会信用代码',
    `company_name`               varchar(60)          DEFAULT NULL COMMENT '企业名称',
    `legal_name`                 varchar(60)          DEFAULT NULL COMMENT '法定代表人',
    `cert_number`                varchar(60)          DEFAULT NULL COMMENT '证照编号',
    `register_capital`           bigint(20) DEFAULT NULL COMMENT '注册资本',
    `nature_of_business`         varchar(20)          DEFAULT NULL COMMENT '企业类型:个体户、法定代表人、股东、实控人',
    `establish_date`             datetime             DEFAULT NULL COMMENT '成立日期',
    `expire_date`                datetime             DEFAULT NULL COMMENT '营业期限到期日',
    `business_scope`             varchar(45)          DEFAULT NULL COMMENT '经营范围',
    `industry`                   varchar(30)          DEFAULT NULL COMMENT '行业分类',
    `industry_code`              varchar(30)          DEFAULT NULL COMMENT '行业分类代码',
    `company_address`            varchar(64)          DEFAULT NULL COMMENT '企业地址',
    `register_auth`              varchar(64)          DEFAULT NULL COMMENT '登记机关',
    `register_date`              datetime             DEFAULT NULL COMMENT '登记日期',
    `register_status`            varchar(64)          DEFAULT NULL COMMENT '登记状态',
    `turnover`                   bigint(20) DEFAULT NULL COMMENT '年营业额，单位万元',
    `business_license_img_id`    varchar(45)          DEFAULT NULL COMMENT '营业执照影像id',
    `supplier_name`              varchar(45)          DEFAULT NULL COMMENT '供应商ID',
    `created_at`                 datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`                 datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY                          `idx_uid_channel` (`uid`,`channel`),
    KEY                          `idx_customer_no` (`customer_no`),
    KEY                          `idx_unified_social_credit_code` (`unified_social_credit_code`),
    KEY                          `idx_updated_at` (`updated_at`)

) ENGINE = InnoDB
    COMMENT = '客户名下公司信息表'
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC;
