-- auto-generated definition
CREATE TABLE account_config (
                                id bigint PRIMARY KEY AUTO_INCREMENT COMMENT '主键id',
                                account_id varchar(64) NOT NULL COMMENT '账户编号',
                                account_name varchar(50) NOT NULL COMMENT '账户名称',
                                loan_principal_limit int NOT NULL COMMENT '在贷本金上限',
                                loan_int_rate_upper_limit decimal(12, 8) NOT NULL COMMENT '订单定价上限',
                                loan_int_rate_lower_limit decimal(12, 8) NOT NULL COMMENT '订单定价下限',
                                loan_year_limit int NOT NULL COMMENT '订单年限',
                                loan_term_limit int NOT NULL COMMENT '订单期数上限',
                                created_by varchar(32) NOT NULL COMMENT '创建人',
                                created_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                updated_by varchar(32) NOT NULL COMMENT '更新人',
                                updated_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
                                jpa_version int NOT NULL COMMENT '乐观锁版本号'
);
CREATE INDEX idx_ac_001 ON account_config (updated_at);

INSERT INTO account_config ( id, account_id, account_name, loan_principal_limit, loan_int_rate_upper_limit
                           , loan_int_rate_lower_limit, loan_year_limit, loan_term_limit, created_by, created_at
                           , updated_by, updated_at, jpa_version)
VALUES ( 1, 'CASH', '小额信用现金账户', 100000001, 0.11990000
       , 0.08990000, 3, 361, 'SYS_AUTO', '2024-09-03 10:12:08'
       , 'SYS_AUTO', '2024-09-06 19:30:51', 0);
INSERT INTO account_config ( id, account_id, account_name, loan_principal_limit, loan_int_rate_upper_limit
                           , loan_int_rate_lower_limit, loan_year_limit, loan_term_limit, created_by, created_at
                           , updated_by, updated_at, jpa_version)
VALUES ( 2, 'ENJOY_PAY', '小额信用消费账户', 100000000, 0.11990000
       , 0.08990000, 3, 36, 'SYS_AUTO', '2024-09-03 10:12:09'
       , 'SYS_AUTO', '2024-09-03 10:12:09', 0);
