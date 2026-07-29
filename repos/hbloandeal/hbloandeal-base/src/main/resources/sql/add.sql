CREATE TABLE `lend_trans_log` (
  `id` int(11) unsigned NOT NULL AUTO_INCREMENT,
  `trans_log_id` char(45) NOT NULL DEFAULT '' COMMENT '交易日志唯一编号：同步loan中的trans_log_id',
  `uid` char(45) NOT NULL DEFAULT '' COMMENT '用户编号',
  `order_no` varchar(500) DEFAULT NULL,
  `business_type` varchar(32) DEFAULT NULL COMMENT '业务类型：还呗白条、信用卡代还、现金贷',
  `card_bank_name` varchar(32) DEFAULT '' COMMENT '银行卡名称：招商银行',
  `card_no` varchar(45) DEFAULT '' COMMENT '银行卡号：1234034534522452',
  `status` varchar(32) DEFAULT '' COMMENT '交易状态：借款成功、失败等',
  `amount` int(11) DEFAULT NULL COMMENT '交易金额：10001（实际金额为100.01）',
  `bank` varchar(45) DEFAULT '' COMMENT '资方',
  `assetId` varchar(45) DEFAULT '' COMMENT '放款产品',
  `product` varchar(45) DEFAULT '' COMMENT '产品',
  `parent_log_id` char(45) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `trans_log_id_unique` (`trans_log_id`),
  KEY `idx_uid` (`uid`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE,
  KEY `idx_parent_log_id` (`parent_log_id`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `pending_lend_request` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `lend_token` varchar(36) DEFAULT NULL COMMENT '借款流水(loanLifeToken)',
  `uid` varchar(36) DEFAULT NULL COMMENT '用户编号',
  `requested_principal` int(11) DEFAULT NULL COMMENT '借款金额',
  `actual_principal` int(11) DEFAULT NULL COMMENT '实际借款金额',
  `principal_description` varchar(36) DEFAULT NULL COMMENT '授信额度不足/满额动支',
  `principal_strategy` varchar(32) DEFAULT NULL COMMENT '动支金额策略（满额动支，用户输入金额）',
  `stage` int(11) DEFAULT NULL COMMENT '分期',
  `lend_card_id` varchar(55) DEFAULT NULL COMMENT '借款卡ID',
  `repay_card_id` varchar(55) DEFAULT NULL COMMENT '还款卡ID',
  `business_type` varchar(32) DEFAULT NULL COMMENT '业务类型',
  `coupon_id` varchar(36) DEFAULT NULL COMMENT '优惠券ID',
  `lend_type` varchar(32) DEFAULT NULL COMMENT '预借款、还呗无忧',
  `asset_bank` varchar(55) DEFAULT NULL COMMENT '放款资方',
  `asset_id` varchar(55) DEFAULT NULL COMMENT '放款产品',
  `order_no` varchar(500) DEFAULT NULL COMMENT '订单号',
  `user_status` varchar(32) DEFAULT NULL COMMENT '用户状态（提交借款时的状态）',
  `status` varchar(32) DEFAULT NULL COMMENT '借款状态(INIT,PROCESSING,LEND_FAILED,LEND_SUCCESS)',
  `fail_reason` varchar(55) DEFAULT NULL COMMENT '借款失败原因（FAILED_BY_CARD_UNBIND/FAILED_BY_SUBMIT_PRE_LOAN/FAILED_BY_CREDIT_LIMIT/FAILED_BY_AUDIT_DENIED）',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `lend_card_no` varchar(55) DEFAULT NULL COMMENT '借款卡号',
  `repay_card_no` varchar(55) DEFAULT NULL COMMENT '还款卡号',
  PRIMARY KEY (`id`),
  KEY `idx_uid` (`uid`) USING BTREE,
  KEY `idx_lend_token` (`lend_token`) USING BTREE,
  KEY `idx_order_no` (`order_no`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COMMENT='预借款交易流水表';

CREATE TABLE `repay_log` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `uid` varchar(36) DEFAULT NULL COMMENT '用户编号',
  `submit_no` varchar(36) DEFAULT NULL COMMENT '还款提交流水',
  `parent_submit_no` varchar(36) DEFAULT NULL COMMENT '还款提交流水',
  `repay_amount` int(11) DEFAULT NULL COMMENT '还款金额',
  `success_amount` int(11) DEFAULT NULL COMMENT '还款成功金额',
  `repay_card_id` varchar(55) DEFAULT NULL COMMENT '还款卡ID',
  `business_type` varchar(32) DEFAULT NULL COMMENT '业务类型',
  `status` varchar(32) DEFAULT NULL COMMENT '还款状态',
  `fail_cause` varchar(200) DEFAULT NULL COMMENT '还款失败原因',
  `extend` text DEFAULT NULL COMMENT '扩展字段',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_uid` (`uid`) USING BTREE,
  KEY `idx_submit_no` (`submit_no`) USING BTREE,
  KEY `idx_parent_submit_no` (`parent_submit_no`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COMMENT='还款款交易流水表';

CREATE TABLE `repay_log_his` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `uid` varchar(36) DEFAULT NULL COMMENT '用户编号',
  `submit_no` varchar(36) DEFAULT NULL COMMENT '还款提交流水',
  `parent_submit_no` varchar(36) DEFAULT NULL COMMENT '还款提交流水',
  `repay_amount` int(11) DEFAULT NULL COMMENT '还款金额',
  `success_amount` int(11) DEFAULT NULL COMMENT '还款成功金额',
  `repay_card_id` varchar(55) DEFAULT NULL COMMENT '还款卡ID',
  `business_type` varchar(32) DEFAULT NULL COMMENT '业务类型',
  `status` varchar(32) DEFAULT NULL COMMENT '还款状态',
  `fail_cause` varchar(200) DEFAULT NULL COMMENT '还款失败原因',
  `extend` text DEFAULT NULL COMMENT '扩展字段',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_uid` (`uid`) USING BTREE,
  KEY `idx_submit_no` (`submit_no`) USING BTREE,
  KEY `idx_parent_submit_no` (`parent_submit_no`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COMMENT='还款款交易流水历史表';

alter table supplement_loan_log
            add column loan_life_token varchar(45) DEFAULT NULL COMMENT '借款Token';
alter table supplement_loan_log
            add column code_supp varchar(45) DEFAULT NULL COMMENT '是否需要补充动码验证';
alter table supplement_loan_log
            add column code_supp_time datetime DEFAULT NULL COMMENT '动码验证补件完成时间';

alter table repay_log
            add column failed_code varchar(200) DEFAULT NULL COMMENT '存储失败code,以'，'隔开';
alter table repay_log
            add column repay_token varchar(36) DEFAULT NULL COMMENT '还款Token';
