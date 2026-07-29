/*
 客户中心：客户工作信息表
*/

-- ----------------------------
-- Table structure for customer_work_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_work_info`;
CREATE TABLE `customer_work_info`
(
    `id`              bigint(20) unsigned NOT NULL AUTO_INCREMENT comment '主键id',
    `uid`             varchar(64)         NOT NULL comment '用户ID',
    `customer_no`     varchar(64)                  DEFAULT NULL comment '客户ID',
    `channel`         varchar(25)         NOT NULL comment '渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段',
    `work_status`     varchar(5)          NOT NULL DEFAULT 99 comment '就业状况：11：国家公务员 13：专业技术人员 17：职员 21：企业管理人员 24：工人 27：农民 31：学生 37：现役军人 51：自由职业者 54：个体经营者 70：无业人员 80：退（离）休人员 90：其他 91：在职 99：未知',
    `work_company_name`  varchar(200)                 DEFAULT NULL comment '工作单位名称',
    `profession_type` varchar(25)                  DEFAULT NULL comment '单位所属行业',
    `work_address`      varchar(200)                 DEFAULT NULL comment '工作单位地址',
    `post_code`       varchar(200)                 DEFAULT NULL comment '工作单位邮编',
    `mobile`          varchar(20)                  DEFAULT NULL COMMENT '工作电话',
    `position`        varchar(30)                  DEFAULT NULL COMMENT '职称',
    `duty`            varchar(30)                  DEFAULT NULL COMMENT '担任职务',
    `work_from`       datetime                     DEFAULT NULL COMMENT '工作开始日期',
    `work_to`         datetime                     DEFAULT NULL COMMENT '工作更新日期',
    `created_at`      datetime                     DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`      datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_uid_channel` (`uid`, `channel`),
    KEY `idx_customer_no` (`customer_no`),
    KEY `idx_updated_at` (`updated_at`)
) ENGINE = InnoDB
    COMMENT = '客户工作信息表'
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC;
