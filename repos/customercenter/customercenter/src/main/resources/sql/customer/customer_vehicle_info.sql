/*
 客户中心：客户名下车辆信息表
*/

-- ----------------------------
-- Table structure for customer_vehicle_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_vehicle_info`;
CREATE TABLE `customer_vehicle_info`
(
    `id`                            bigint(20) unsigned NOT NULL AUTO_INCREMENT comment '主键自增ID',
    `uid`                           varchar(64) NOT NULL comment '用户ID',
    `customer_no`                   varchar(64)          DEFAULT NULL comment '客户ID',
    `channel`                       varchar(25)          DEFAULT NULL comment '渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段',
    `owner_name`                    varchar(20)          DEFAULT NULL comment '所有人姓名',
    `driving_license_address`       varchar(64)          DEFAULT NULL comment '行驶证地址',
    `vehicle_type`                  varchar(20)          DEFAULT NULL comment '车辆类型',
    `use_character`                 varchar(20)          DEFAULT NULL comment '使用性质',
    `vehicle_model`                 varchar(45)          DEFAULT NULL comment '车牌品牌',
    `vehicle_identification_number` varchar(64)          DEFAULT NULL comment '车辆识别码',
    `vehicle_no`                    varchar(20)          DEFAULT NULL comment '车牌号',
    `engine_no`                     varchar(64)          DEFAULT NULL comment '发动机号码',
    `mile`                          int(11)               DEFAULT NULL comment '行驶里程',
    `register_date`                 date          DEFAULT NULL comment '行驶证注册时间',
    `vehicle_value`                 int(11)                  DEFAULT NULL comment '车辆价值：买入价格（分）',
    `remarks`                       varchar(45)          DEFAULT NULL comment '备注',
    `license_img_front_id`          varchar(45)          DEFAULT NULL comment '行驶证首页影像id',
    `license_img_back_id`           varchar(45)          DEFAULT NULL comment '行驶证尾页影像id',
    `created_at`                    datetime             DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`                    datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY                             `idx_uid_channel` (`uid`, `channel`),
    KEY                             `idx_customer_no` (`customer_no`),
    KEY                             `idx_vehicle_no` (`vehicle_no`),
    KEY                             `idx_updated_at` (`updated_at`)
) ENGINE = InnoDB
    COMMENT = '客户名下车辆信息表'
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC;
