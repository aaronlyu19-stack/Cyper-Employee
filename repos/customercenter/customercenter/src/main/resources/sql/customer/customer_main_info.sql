/*
 客户中心：客户信息主表
*/

-- ----------------------------
-- Table structure for customer_main_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_main_info`;
CREATE TABLE `customer_main_info`
(
    `id`                     bigint(20) unsigned NOT NULL AUTO_INCREMENT comment '主键自增ID',
    `uid`                    varchar(64) NOT NULL comment '用户ID',
    `customer_no`            varchar(64)          DEFAULT NULL comment '客户ID',
    `name`                   varchar(200)         DEFAULT NULL comment '客户姓名',
    `gender`                 varchar(10)          DEFAULT NULL comment '性别,男、女、未知',
    `nationality`            varchar(25) NOT NULL DEFAULT '中国' comment '国籍，中国',
    `certificate_type`       varchar(20)          DEFAULT NULL DEFAULT '身份证' comment '证件类型，身份证、护照',
    `certificate_no`         varchar(25)          DEFAULT NULL comment '证件号码，目前只有身份证号码',
    `nation`                 varchar(30)          DEFAULT NULL comment '客户民族',
    `birthday`               varchar(20)          DEFAULT NULL comment '出生日期，格式：1998-09-01',
    `birth_place`            varchar(200)         DEFAULT NULL comment '籍贯',
    `identification_address` varchar(200)         DEFAULT NULL comment '身份证地址',
    `certificate_valid_from` varchar(20)          DEFAULT NULL comment '证件有效期开始',
    `certificate_valid_to`   varchar(20)          DEFAULT NULL comment '证件有效期结束',
    `issue_group`            varchar(45)          DEFAULT NULL comment '发证机关',
    `face_ids`               varchar(200)         DEFAULT NULL comment '人脸id列表3~4张,多张用英文逗号分隔',
    `certificate_front_id`   varchar(45)          DEFAULT NULL comment '证件影像质量最好正面imageId',
    `certificate_back_id`    varchar(45)          DEFAULT NULL comment '证件影像质量最好反面imageId',
    `profession_code`        varchar(25)          DEFAULT NULL comment '职业，1：国家机关、党群组织、企业、事业单位负责人 2：专业技术人员 3：办事人员和有关人员 4：商业、服务业人员 5：农、林、牧、渔、水利业生产人员 6：生产、运输设备操作人员及有关人员 X：军人 Y：不便分类的其他从业人员 Z：未知',
    `mobile_code`            varchar(10) NOT NULL DEFAULT '86' comment '手机国籍区号，中国:86',
    `latest_mobile`          varchar(20)          DEFAULT NULL comment '最新联系手机号码，首次记录为注册手机',
    `latest_detail_address`  varchar(200)         DEFAULT NULL comment '最新联系地址，首次记录为申请地址',
    `highest_degree`         varchar(32)          DEFAULT NULL comment '最高学位信息:博士|硕士|学士',
    `income_lower_limit`     int                  DEFAULT NULL comment '最新收入下限',
    `income_upper_limit`     int                  DEFAULT NULL comment '最新收入上限',
    `residence_status`       varchar(10)          DEFAULT NULL COMMENT '居住状况：自置、按揭、亲属楼宇、集体宿舍、租房、共有住宅、其他',
    `work_company_name`      varchar(200)         DEFAULT NULL COMMENT '当前工作单位',
    `has_dead`               boolean              DEFAULT FALSE NOT NULL comment '是否死亡',
    `death_certificate`      varchar(256)         DEFAULT NULL comment '死亡证明影响件ID',
    `realname`               boolean              DEFAULT FALSE NOT NULL comment '实名状态: true:已实名 false:未实名',
    `realname_time`          datetime             DEFAULT NULL comment '实名时间',
    `status`                 varchar(10)          DEFAULT NULL comment '客户状态（ACTIVE:正常、 CLOSED:注销、 BLOCKED:管制）',
    `created_at`             datetime             DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`             datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY                      `idx_uid` (`uid`),
    KEY                      `idx_customer_no` (`customer_no`),
    KEY                      `idx_certificate_no` (`certificate_no`),
    KEY                      `idx_realname_time` (`realname_time`),
    KEY                      `idx_latest_mobile` (`latest_mobile`),
    KEY                      `idx_created_at` (`created_at`),
    KEY                      `idx_updated_at` (`updated_at`)
) ENGINE = InnoDB
    COMMENT = '客户中心主表(一级信息表)'
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC;
