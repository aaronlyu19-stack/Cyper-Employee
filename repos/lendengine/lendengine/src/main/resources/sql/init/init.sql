use
lendengine;

CREATE TABLE `t_lend_apply` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `lend_apply_no` char(45) NOT NULL COMMENT '申请编号',
  `uid` char(45) NOT NULL COMMENT '用户编号',
  `order_no` varchar(64) DEFAULT NULL COMMENT '核心订单号',
  `parent_biz_serial` varchar(64) DEFAULT NULL COMMENT '根业务序列号',
  `biz_serial` varchar(64) NOT NULL COMMENT '业务序列号',
  `biz_type` varchar(32) DEFAULT NULL COMMENT '业务类型：信用卡代还、现金贷',
  `lend_type` varchar(16) NOT NULL COMMENT '借款类型：借款，预借款',
  `lend_card_id` varchar(64) DEFAULT '' COMMENT '借款卡id',
  `repay_card_id` varchar(64) DEFAULT '' COMMENT '借款卡id',
  `asset_product_id` varchar(32) DEFAULT '' COMMENT '放款放产品编号',
  `asset_bank` varchar(32) DEFAULT '' COMMENT '放款方编号',
  `apply_time` datetime NOT NULL COMMENT '借款申请时间',
  `apply_status` varchar(32) NOT NULL COMMENT '申请状态',
  `lend_amount` int(11) NOT NULL COMMENT '借款金额，单位分',
  `stage` tinyint(4) unsigned DEFAULT NULL COMMENT '分期数',
  `source` varchar(16) NOT NULL COMMENT '申请来源:app,h5,外呼等',
  `channel` varchar(100) DEFAULT NULL COMMENT '渠道名称',
  `lend_purpose` varchar(64) DEFAULT '' COMMENT '借款用途',
  `interest_type` varchar(32) DEFAULT '' COMMENT '计息方式',
  `fee_rate` decimal(10,6) DEFAULT NULL COMMENT '费率',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
  `version_number` int(10) unsigned NOT NULL DEFAULT '1' COMMENT '版本号',
  `status_desc` varchar(64) DEFAULT NULL COMMENT '状态说明',
  `account_type` varchar(32) DEFAULT NULL COMMENT '真实账户',
  `ext_no` char(64) DEFAULT NULL COMMENT '大字段码',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `lend_fee_rate` decimal(10,2) DEFAULT NULL COMMENT '真实借款利率',
  `customer_irr` decimal(10,2) DEFAULT NULL COMMENT '客户年化利率',
  `coupon_id` varchar(64) DEFAULT NULL COMMENT '优惠券Id',
  `coupon_type` varchar(64) DEFAULT NULL COMMENT '优惠券类型',
  `biz_type_tag` varchar(64) DEFAULT '' COMMENT '业务类型标签',
  `hold_time` datetime DEFAULT NULL COMMENT '被hold住的时间点',
  `cus_order_no` varchar(64) DEFAULT NULL COMMENT '客户订单号',
  `corporate_payment_flag` tinyint(1) DEFAULT '0' COMMENT '对公打款标识(1对公打款)',
  `corporate_merchant_no` varchar(64) DEFAULT NULL COMMENT '对公打款的商户代码',
  `cut_line_mode` varchar(50) DEFAULT NULL COMMENT '断直连模式:CUT_LINE_FOCUS_LOAN_MIX_MODE小贷融合模|CUT_LINE_ZHX_MIX_MODE中禾信融合模式|NORMAL_MODE非断直连的正常模式',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_lend_apply_no` (`lend_apply_no`),
  UNIQUE KEY `uk_biz_serial` (`biz_serial`),
  KEY `idx_uid` (`uid`),
  KEY `idx_updated_at` (`updated_at`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_parent_biz_serial` (`parent_biz_serial`),
  KEY `idx_hold_time` (`hold_time`)
) ENGINE=InnoDB AUTO_INCREMENT=33228711 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='借款申请表';


CREATE TABLE `t_lend_record` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `biz_type` varchar(32) NOT NULL COMMENT '业务类型：信用卡代还、现金贷',
  `uid` char(45) NOT NULL COMMENT '用户编号',
  `order_no` varchar(64) DEFAULT NULL COMMENT '核心订单号',
  `biz_serial` varchar(64) NOT NULL COMMENT '业务序列号',
  `asset_bank` varchar(32) DEFAULT '' COMMENT '放款方编号',
  `asset_product_id` varchar(32) DEFAULT '' COMMENT '放款放产品编号',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `version_number` int(10) unsigned NOT NULL DEFAULT '1' COMMENT '版本号',
  `status_desc` varchar(64) DEFAULT NULL COMMENT '状态说明',
  `lend_status` varchar(16) NOT NULL COMMENT '借款状态',
  `lend_snapshot` text COMMENT '借款快照',
  `lend_card_id` varchar(64) DEFAULT NULL COMMENT '借款卡id',
  `fund_tag` varchar(128) DEFAULT NULL COMMENT '资金标签',
  `lend_amount` int(11) DEFAULT NULL COMMENT '借款金额，单位分',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bizserial` (`biz_serial`),
  KEY `uk_orderNo_asset` (`order_no`,`asset_bank`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=116948 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='放款记录表';

CREATE TABLE `t_extension` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `ext_no` char(64) NOT NULL COMMENT '字段编码',
  `content` text NOT NULL COMMENT '字段内容',
  `create_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `risk_te_flag` varchar(11) GENERATED ALWAYS AS (json_unquote(json_extract(`content`,'$.teFlag'))) VIRTUAL COMMENT '风控实时交易码',
  `apply_principal` bigint(11) GENERATED ALWAYS AS (json_unquote(json_extract(`content`,'$.applyPrincipal'))) VIRTUAL COMMENT '使用券前申请金额',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ext_no` (`ext_no`)
) ENGINE=InnoDB AUTO_INCREMENT=33211164 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='大字段信息表';


CREATE TABLE `t_lend_trans`
(
    `id`                int(11) unsigned NOT NULL AUTO_INCREMENT,
    `lend_trans_id`     char(45)    NOT NULL DEFAULT '' COMMENT '交易日志唯一编号：同步loan中的trans_log_id',
    `uid`               char(45)    NOT NULL DEFAULT '' COMMENT '用户编号',
    `order_no`          varchar(500)         DEFAULT NULL,
    `biz_type`          varchar(32)          DEFAULT NULL COMMENT '业务类型：还呗白条、信用卡代还、现金贷',
    `card_bank_name`    varchar(32)          DEFAULT '' COMMENT '银行卡名称：招商银行',
    `card_no`           varchar(45)          DEFAULT '' COMMENT '银行卡号：1234034534522452',
    `trans_time`        datetime             DEFAULT NULL COMMENT '交易时间',
    `lend_amount`       int(11) DEFAULT NULL COMMENT '交易金额：10001（实际金额为100.01）',
    `total_stage`       tinyint(4) unsigned DEFAULT NULL COMMENT '总期数，在打包还款中使用',
    `trans_status`      varchar(32) NOT NULL COMMENT '交易状态',
    `created_at`        datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`        datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `version_number`    int(10) NOT NULL DEFAULT '1',
    `trans_status_desc` varchar(128)         DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_lend_trans_id` (`lend_trans_id`),
    KEY                 `idx_uid` (`uid`),
    KEY                 `idx_updated_at` (`updated_at`),
    KEY                 `idx_order_no` (`order_no`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8mb4;

CREATE TABLE `t_lend_trans_extend`
(
    `id`            int(11) unsigned NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `lend_trans_id` char(45)    NOT NULL COMMENT '交易记录外键',
    `key`           varchar(64) NOT NULL COMMENT '扩展字段的名称',
    `value`         text COMMENT '扩展字段',
    `created_at`    datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY             `idx_lend_trans_id` (`lend_trans_id`),
    KEY             `IDX_UPDATED_AT` (`updated_at`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8mb4;


CREATE TABLE `t_lendengine_log`
(
    `id`         int(11) unsigned NOT NULL AUTO_INCREMENT,
    `biz`        varchar(32) NOT NULL COMMENT '业务',
    `biz_no`     varchar(45) NOT NULL COMMENT '业务编号',
    `action`     varchar(32) NOT NULL COMMENT '动作',
    `action_msg` varchar(512)         DEFAULT NULL COMMENT '动作说明',
    `ext_field`  varchar(2048)        DEFAULT NULL COMMENT '扩展字段',
    `created_at` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `created_by` varchar(64)          DEFAULT NULL COMMENT '创建人',
    PRIMARY KEY (`id`),
    KEY          `idx_doc_no` (`biz_no`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8mb4 COMMENT='借款引擎通用日志表';




