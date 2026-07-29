SET MODE MYSQL;

DROP TABLE IF EXISTS `audit_policy`;
CREATE TABLE `audit_policy` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                `policy_code` varchar(64) NOT NULL COMMENT '策略编码',
                                `policy_name` varchar(128) NOT NULL COMMENT '策略名称',
                                `policy_desc` varchar(255) NOT NULL DEFAULT '' COMMENT '策略描述',
                                `policy_config` text NOT NULL COMMENT '策略详细配置',
                                `status` varchar(32) NOT NULL COMMENT '策略状态「已上线、已下线、已删除」',
                                `priority` int(11) NOT NULL COMMENT '审批优先级，0为不启用，从1开始计数',
                                `policy_match_action` varchar(32) NOT NULL COMMENT '规则匹配后执行操作「通过、拒绝、处理中」',
                                `policy_edition` int(11) NOT NULL COMMENT '策略版本',
                                `extend` text NOT NULL COMMENT '扩展信息',
                                `edition` int(11) NOT NULL DEFAULT '0' COMMENT '版本号，用于乐观锁控制',
                                `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `created_by` varchar(64) NOT NULL COMMENT '创建者',
                                `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                `updated_by` varchar(64) NOT NULL COMMENT '更新者',
                                PRIMARY KEY (`id`)
) ;

-- ----------------------------
-- Table structure for audit_record
-- ----------------------------
DROP TABLE IF EXISTS `audit_record`;
CREATE TABLE `audit_record` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                `audit_submit_no` varchar(64) NOT NULL COMMENT '审核提交号',
                                `biz_serial` varchar(64) NOT NULL COMMENT '上游请求业务流水号',
                                `uid` varchar(64) NOT NULL COMMENT '用户uid',
                                `applicant_type` varchar(32) NOT NULL COMMENT '申请人类型「用户、客服」',
                                `applicant_id` varchar(64) NOT NULL DEFAULT '' COMMENT '申请人id',
                                `audit_biz_type` varchar(64) NOT NULL COMMENT '审核业务类型「提前结清」',
                                `repay_category` varchar(64) NOT NULL COMMENT '还款类型',
                                `repay_element_no` varchar(64) NOT NULL COMMENT '借款订单号或还享花账期',
                                `policy_code` varchar(64) NOT NULL COMMENT '策略编码',
                                `policy_capture_info` text NOT NULL COMMENT '审批策略相关用户信息',
                                `policy_match_action` varchar(32) NOT NULL COMMENT '规则匹配后执行操作「通过、拒绝、处理中」',
                                `audit_status` varchar(32) NOT NULL COMMENT '审批状态「PROCESSING，REJECTED，SUCCESS」',
                                `audit_status_code` varchar(64) NOT NULL COMMENT '审批状态码「NORMAL、AUDIT_TIMEOUT_REJECTED」',
                                `approver_type` varchar(64) NOT NULL COMMENT '审批人类型「系统、客服」',
                                `approver_id` varchar(64) NOT NULL DEFAULT '' COMMENT '审批人id',
                                `approver_remark` varchar(255) NOT NULL DEFAULT '' COMMENT '审批人备注',
                                `audit_submit_time` datetime NOT NULL COMMENT '审批申请时间',
                                `audit_finish_time` datetime NOT NULL COMMENT '审批处理完成时间',
                                `extend` text NOT NULL COMMENT '扩展信息',
                                `edition` int(11) NOT NULL DEFAULT '0' COMMENT '版本号，用于乐观锁控制',
                                `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `created_by` varchar(64) NOT NULL COMMENT '创建者',
                                `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                `updated_by` varchar(64) NOT NULL COMMENT '更新者',
                                PRIMARY KEY (`id`)
) ;

-- ----------------------------
-- Table structure for bf_flow_info
-- ----------------------------
DROP TABLE IF EXISTS `bf_flow_info`;
CREATE TABLE `bf_flow_info` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
                                `biz_key` varchar(60) NOT NULL COMMENT '业务key',
                                `biz_serial` varchar(60) NOT NULL COMMENT '业务流水',
                                `facts` text NOT NULL COMMENT '输入项',
                                `request_param` text COMMENT '请求参数',
                                `exec_status` varchar(10) NOT NULL COMMENT '执行状态',
                                `node` text COMMENT '节点信息',
                                `handled_times` int(11) DEFAULT '0' COMMENT '已处理次数',
                                `next_handle_time` datetime DEFAULT NULL COMMENT '下次处理时间',
                                `label` varchar(60) DEFAULT '' COMMENT '标签',
                                `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                PRIMARY KEY (`id`)
) ;

-- ----------------------------
-- Table structure for bf_process_info
-- ----------------------------
DROP TABLE IF EXISTS `bf_process_info`;
CREATE TABLE `bf_process_info` (
                                   `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
                                   `biz_key` varchar(60) NOT NULL COMMENT '业务key',
                                   `biz_serial` varchar(60) NOT NULL COMMENT '业务流水',
                                   `exec_status` varchar(10) NOT NULL COMMENT '执行状态',
                                   `name` varchar(60) NOT NULL COMMENT '节点名称',
                                   `bean_name` varchar(250) NOT NULL COMMENT '任务处理类名',
                                   `facts` text COMMENT '输入项',
                                   `param` text COMMENT '任务处理参数',
                                   `node` text COMMENT '当前节点信息',
                                   `order_number` int(11) DEFAULT NULL COMMENT '序号',
                                   `handled_times` int(11) NOT NULL DEFAULT '0' COMMENT '已处理次数',
                                   `last_handle_msg` varchar(512) DEFAULT NULL COMMENT '上次处理消息',
                                   `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                   `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                   PRIMARY KEY (`id`)
) ;

-- ----------------------------
-- Table structure for biz_map
-- ----------------------------
DROP TABLE IF EXISTS `biz_map`;
CREATE TABLE `biz_map` (
                           `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                           `key` varchar(64) NOT NULL COMMENT 'map-key',
                           `value` varchar(255) NOT NULL COMMENT 'map-value',
                           `extend` text NOT NULL COMMENT '扩展信息',
                           `edition` int(11) NOT NULL DEFAULT '0' COMMENT '版本号，用于乐观锁控制',
                           `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                           `created_by` varchar(64) NOT NULL COMMENT '创建者',
                           `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                           `updated_by` varchar(64) NOT NULL COMMENT '更新者',
                           PRIMARY KEY (`id`)
) ;

-- ----------------------------
-- Table structure for unify_operation_log
-- ----------------------------
DROP TABLE IF EXISTS `unify_operation_log`;
CREATE TABLE `unify_operation_log` (
                                       `id` bigint(20)  NOT NULL AUTO_INCREMENT COMMENT '主键',
                                       `biz_type` varchar(32) NOT NULL COMMENT '业务类型',
                                       `biz_no` varchar(45) NOT NULL COMMENT '业务编号',
                                       `action` varchar(32) NOT NULL COMMENT '动作',
                                       `action_desc` varchar(512) DEFAULT NULL COMMENT '动作说明',
                                       `before` text COMMENT '操作业务参数，修改前',
                                       `after` text COMMENT '操作业务参数，修改后',
                                       `remark` text COMMENT '扩展字段',
                                       `system_code` varchar(32) NOT NULL COMMENT '系统编码',
                                       `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                       `created_by` varchar(64) DEFAULT NULL COMMENT '创建人',
                                       `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                       `updated_by` varchar(64) DEFAULT NULL COMMENT '更新人',
                                       PRIMARY KEY (`id`)
) ;