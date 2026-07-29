-- auto-generated definition
CREATE TABLE account_mapping (
                                 id bigint PRIMARY KEY AUTO_INCREMENT COMMENT '主键id',
                                 account_id varchar(64) NOT NULL COMMENT '账户编号',
                                 product_cd varchar(32) NOT NULL COMMENT '产品代码',
                                 asset_id varchar(45) NULL COMMENT '资产',
                                 channel varchar(20) NULL COMMENT '渠道',
                                 created_by varchar(32) NOT NULL COMMENT '创建人',
                                 created_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 updated_by varchar(32) NOT NULL COMMENT '更新人',
                                 updated_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
                                 jpa_version int NOT NULL COMMENT '乐观锁版本号'
);
CREATE INDEX idx_am_001 ON account_mapping (account_id);
CREATE INDEX idx_am_002 ON account_mapping (updated_at);


INSERT INTO account_mapping ( id, account_id, product_cd, asset_id, channel
                            , created_by, created_at, updated_by, updated_at, jpa_version)
VALUES ( 1, 'CASH', 'CASH', 'FZXD_GM', 'SHHB'
       , 'SYS_AUTO', '2024-09-03 10:12:09', 'SYS_AUTO', '2024-09-03 15:19:55', 0);
INSERT INTO account_mapping ( id, account_id, product_cd, asset_id, channel
                            , created_by, created_at, updated_by, updated_at, jpa_version)
VALUES ( 2, 'ENJOY_PAY', 'ENJOY_PAY', 'FZXD_GM', 'SHHB'
       , 'SYS_AUTO', '2024-09-03 10:12:09', 'SYS_AUTO', '2024-09-03 15:19:55', 0);