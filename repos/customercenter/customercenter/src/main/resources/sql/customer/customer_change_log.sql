/*
 客户中心：客户信息变更记录
*/

-- ----------------------------
-- Table structure for customer_change_log
-- ----------------------------
DROP TABLE IF EXISTS `customer_change_log`;
CREATE TABLE `customer_change_log`
(
    `id`                    bigint(20) unsigned NOT NULL AUTO_INCREMENT comment '主键自增ID',
    `uid`                   varchar(64) NOT NULL comment '用户ID',
    `biz_serial`            varchar(64)          DEFAULT NULL comment '业务流水号',
    `channel`               varchar(25)          DEFAULT NULL comment '渠道',
    `scene`                 varchar(64)          DEFAULT NULL comment '变更场景:进件、重申、捞回、贷中补件、静默贷中补件、通用补件、客服修改、人审、资信',
    `reason`                varchar(64)          DEFAULT NULL comment '补身份证、补婚姻、补学历、补收入、补联系人、补地址、补房产、补车辆、补工作、补保险、补工作单位、补公司、补公积金、注销、管制',
    `action`                varchar(5)           DEFAULT NULL comment '新建/更新/追加/删除',
    `data_recognition_type` varchar(256)         default null comment '识别类型',
    `last_info`             json                 DEFAULT NULL comment '修改前数据',
    `curr_info`             json                 DEFAULT NULL comment '修改后数据',
    `modify_by`             varchar(64)          DEFAULT NULL comment '修改系统，比如applycenter',
    `operator`              varchar(256)         default null comment '操作人',
    `process_result`        varchar(64) not null comment '处理结果:SUCCESS|ERROR',
    `error_msg`             varchar(64)          default null comment '异常信息',
    `created_at`            datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
    `updated_at`            datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY                     `idx_uid_channel` (`uid`, `channel`),
    KEY                     `idx_biz` (`biz_serial`),
    KEY                     `idx_created_at` (`created_at`),
    KEY                     `idx_updated_at` (`updated_at`)
) ENGINE = InnoDB
    COMMENT = '客户信息变更记录'
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC;
