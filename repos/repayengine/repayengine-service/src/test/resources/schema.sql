
SET MODE MYSQL;-- ----------------------------
-- Table structure for bf_flow_info
-- ----------------------------
DROP TABLE
    IF
        EXISTS bf_flow_info;
CREATE TABLE bf_flow_info (
                              id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                              biz_key VARCHAR ( 60 ) NOT NULL,
                              biz_serial VARCHAR ( 60 ) NOT NULL,
                              facts text NOT NULL,
                              request_param MEDIUMTEXT,
                              exec_status VARCHAR ( 10 ) NOT NULL,
                              node text,
                              handled_times INT ( 11 ) DEFAULT NULL,
                              next_handle_time datetime DEFAULT NULL,
                              label VARCHAR ( 60 ),
                              created_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                              PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for bf_process_info
-- ----------------------------
DROP TABLE
    IF
        EXISTS bf_process_info;
CREATE TABLE bf_process_info (
                                 id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                                 biz_key VARCHAR ( 60 ) NOT NULL,
                                 biz_serial VARCHAR ( 60 ) NOT NULL,
                                 exec_status VARCHAR ( 10 ) NOT NULL,
                                 NAME VARCHAR ( 60 ) NOT NULL,
                                 bean_name VARCHAR ( 250 ) NOT NULL,
                                 facts text,
                                 param MEDIUMTEXT,
                                 node text,
                                 order_number INT ( 11 ) DEFAULT NULL,
                                 handled_times INT ( 11 ) DEFAULT 1,
                                 last_handle_msg VARCHAR ( 512 ) DEFAULT NULL,
                                 created_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 updated_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                                 PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for clearing_bill
-- ----------------------------
DROP TABLE
    IF
        EXISTS clearing_bill;
CREATE TABLE clearing_bill (
                               id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                               clearing_bill_no VARCHAR ( 64 ) NOT NULL,
                               uid VARCHAR ( 64 ) NOT NULL,
                               clearing_serial VARCHAR ( 64 ) NOT NULL,
                               repay_apply_no VARCHAR ( 64 ) NOT NULL,
                               repayment_bill_no VARCHAR ( 64 ) NOT NULL,
                               stage_order_no VARCHAR ( 64 ) NOT NULL,
                               asset_bank VARCHAR ( 64 ) NOT NULL,
                               asset_id VARCHAR ( 64 ) NOT NULL,
                               total_amount BIGINT ( 20 ) NOT NULL,
                               clearing_amount_result VARCHAR ( 4096 ) NOT NULL,
                               clearing_param VARCHAR ( 4096 ) NOT NULL,
                               clearing_system VARCHAR ( 64 ) NOT NULL,
                               extend text NOT NULL,
                               edition INT ( 11 ) NOT NULL DEFAULT 0,
                               created_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               created_by VARCHAR ( 64 ) NOT NULL,
                               updated_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                               updated_by VARCHAR ( 64 ) NOT NULL,
                               PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for deduct_bill
-- ----------------------------
DROP TABLE
    IF
        EXISTS deduct_bill;
CREATE TABLE deduct_bill (
                             id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                             deduct_bill_no VARCHAR ( 64 ) NOT NULL,
                             uid VARCHAR ( 64 ) NOT NULL,
                             repayment_bill_no VARCHAR ( 64 ) NOT NULL,
                             repay_apply_no VARCHAR ( 64 ) NOT NULL,
                             deduct_bill_type VARCHAR ( 32 ) NOT NULL,
                             pay_channel VARCHAR ( 16 ) NOT NULL,
                             deduct_amount INT ( 10 ) NOT NULL,
                             real_deduct_amount INT ( 10 ) NOT NULL,
                             deduct_status VARCHAR ( 16 ) NOT NULL,
                             deduct_desc VARCHAR ( 128 ),
                             asset_bank VARCHAR ( 16 ),
                             pay_type VARCHAR ( 16 ) NOT NULL,
                             pay_instrument_no VARCHAR ( 64 ) NOT NULL,
                             income_serial_no VARCHAR ( 64 ),
                             deduct_seq_no INT ( 3 ),
                             ext_info VARCHAR(4096) DEFAULT NULL,
                             edtion INT ( 10 ) NOT NULL DEFAULT 0,
                             create_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             create_by VARCHAR ( 32 ),
                             update_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                             update_by VARCHAR ( 32 ),
                             PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for deduct_bill_dts_a
-- ----------------------------
DROP TABLE
    IF
        EXISTS deduct_bill_dts_a;
CREATE TABLE deduct_bill_dts_a (
                                   id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                                   deduct_bill_no VARCHAR ( 64 ) NOT NULL,
                                   uid VARCHAR ( 64 ) NOT NULL,
                                   repayment_bill_no VARCHAR ( 64 ) NOT NULL,
                                   repay_apply_no VARCHAR ( 64 ) NOT NULL,
                                   deduct_bill_type VARCHAR ( 32 ) NOT NULL,
                                   pay_channel VARCHAR ( 16 ) NOT NULL,
                                   deduct_amount INT ( 10 ) NOT NULL,
                                   real_deduct_amount INT ( 10 ) NOT NULL,
                                   deduct_status VARCHAR ( 16 ) NOT NULL,
                                   deduct_desc VARCHAR ( 128 ),
                                   asset_bank VARCHAR ( 16 ),
                                   pay_type VARCHAR ( 16 ) NOT NULL,
                                   pay_instrument_no VARCHAR ( 64 ) NOT NULL,
                                   income_serial_no VARCHAR ( 64 ),
                                   deduct_seq_no INT ( 3 ),
                                   ext_info VARCHAR(4096) DEFAULT NULL,
                                   edtion INT ( 10 ) NOT NULL DEFAULT 0,
                                   create_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   create_by VARCHAR ( 32 ),
                                   update_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                                   update_by VARCHAR ( 32 ),
                                   PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for income_bill
-- ----------------------------
DROP TABLE
    IF
        EXISTS income_bill;
CREATE TABLE income_bill (
                             id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                             income_bill_no VARCHAR ( 64 ) NOT NULL,
                             uid VARCHAR ( 64 ) NOT NULL,
                             deduct_bill_no VARCHAR ( 64 ) NOT NULL,
                             repay_apply_no VARCHAR ( 64 ) NOT NULL,
                             repayment_bill_no VARCHAR ( 64 ) NOT NULL,
                             deduct_seq_no INT ( 11 ) NOT NULL,
                             coupon_amount BIGINT ( 20 ) NOT NULL,
                             repay_category VARCHAR ( 64 ) NOT NULL,
                             repay_contract_no VARCHAR ( 64 ) NOT NULL,
                             income_status VARCHAR ( 64 ) NOT NULL,
                             deduct_amount BIGINT ( 20 ) NOT NULL,
                             income_amount BIGINT ( 20 ) NOT NULL,
                             bgw_income_amount BIGINT ( 20 ) DEFAULT NULL,
                             income_component text NOT NULL,
                             bgw_income_component text,
                             early_settle VARCHAR ( 16 ) DEFAULT NULL,
                             income_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             extend text NOT NULL,
                             edition INT ( 11 ) NOT NULL DEFAULT 0,
                             created_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             created_by VARCHAR ( 64 ) NOT NULL,
                             updated_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                             updated_by VARCHAR ( 64 ) NOT NULL,
                             PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for refund_bill
-- ----------------------------
DROP TABLE
    IF
        EXISTS refund_bill;
CREATE TABLE refund_bill (
                             id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                             repay_apply_no VARCHAR ( 64 ) NOT NULL,
                             repayent_bill_no VARCHAR ( 64 ) NOT NULL,
                             refund_bill_no VARCHAR ( 64 ) NOT NULL,
                             uid VARCHAR ( 64 ) NOT NULL,
                             stage_order_no VARCHAR ( 64 ) NOT NULL,
                             refund_type VARCHAR ( 32 ) NOT NULL,
                             refund_amount INT ( 10 ),
                             refund_switch VARCHAR ( 255 ) DEFAULT NULL,
                             refund_status VARCHAR ( 16 ) NOT NULL,
                             refund_desc VARCHAR ( 256 ) DEFAULT NULL,
                             pay_off_datetime datetime DEFAULT NULL,
                             refund_submit_datetime datetime DEFAULT NULL,
                             refund_result_datetime datetime DEFAULT NULL,
                             asset_bank VARCHAR ( 16 ),
                             asset_id VARCHAR ( 30 ) DEFAULT NULL,
                             pay_type VARCHAR ( 16 ) NOT NULL,
                             card_no VARCHAR ( 32 ) NOT NULL,
                             income_serial_no VARCHAR ( 64 ),
                             refund_xamount INT ( 10 ) DEFAULT NULL,
                             refund_yamount INT ( 10 ) DEFAULT NULL,
                             ext_info VARCHAR(4096) DEFAULT NULL,
                             edtion INT ( 10 ) NOT NULL DEFAULT 0,
                             create_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             create_by VARCHAR ( 32 ) NOT NULL,
                             update_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                             update_by VARCHAR ( 32 ) NOT NULL,
                             PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for repay_apply
-- ----------------------------
DROP TABLE
    IF
        EXISTS repay_apply;
CREATE TABLE repay_apply (
                             id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                             repay_apply_no VARCHAR ( 64 ) NOT NULL,
                             uid VARCHAR ( 64 ) NOT NULL,
                             biz_serial VARCHAR ( 64 ) NOT NULL,
                             repay_type VARCHAR ( 16 ) NOT NULL,
                             repay_amount INT ( 10 ) NOT NULL,
                             repay_success_amount INT ( 10 ) NOT NULL DEFAULT 0,
                             repay_failure_amount INT ( 10 ) NOT NULL DEFAULT 0,
                             repay_status VARCHAR ( 16 ) NOT NULL,
                             status_desc VARCHAR ( 128 ),
                             repay_way VARCHAR ( 32 ) NOT NULL,
                             repay_lock_serial VARCHAR ( 64 ) NOT NULL,
                             favor_items VARCHAR(4096) DEFAULT NULL,
                             repay_tag VARCHAR ( 64 ),
                             ext_field VARCHAR(4096) DEFAULT NULL,
                             edtion INT ( 11 ) NOT NULL DEFAULT 0,
                             request_source VARCHAR ( 32 ) NOT NULL,
                             create_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             create_by VARCHAR ( 32 ),
                             update_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                             update_by VARCHAR ( 32 ),
                             PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for repay_apply_deduct_bill_item
-- ----------------------------
DROP TABLE
    IF
        EXISTS repay_apply_deduct_bill_item;
CREATE TABLE repay_apply_deduct_bill_item (
                                              id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                                              rpy_aly_no VARCHAR ( 64 ) NOT NULL,
                                              ddt_bil_no VARCHAR ( 64 ) NOT NULL,
                                              uid VARCHAR ( 64 ) NOT NULL,
                                              rpy_amt INT ( 10 ) NOT NULL,
                                              rpy_suc_amt INT ( 10 ) NOT NULL,
                                              rpy_sts VARCHAR ( 16 ) NOT NULL,
                                              sts_dsc VARCHAR ( 256 ) NOT NULL,
                                              rpy_tpy VARCHAR ( 32 ) NOT NULL,
                                              rpy_way VARCHAR ( 32 ) NOT NULL,
                                              rpy_dte datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                              rpy_bil_no VARCHAR ( 64 ) NOT NULL,
                                              ddt_bil_typ VARCHAR ( 32 ) NOT NULL,
                                              ddt_amt INT ( 10 ) NOT NULL,
                                              ddt_ral_amt INT ( 10 ) NOT NULL,
                                              ddt_sts VARCHAR ( 16 ) NOT NULL,
                                              ddt_dsc VARCHAR ( 256 ),
                                              ddt_seq_no INT ( 3 ),
                                              pay_chl VARCHAR ( 32 ) NOT NULL,
                                              pay_tpy VARCHAR ( 32 ) NOT NULL,
                                              ast_bnk VARCHAR ( 32 ),
                                              ast_id VARCHAR ( 32 ) DEFAULT NULL,
                                              rpy_chl VARCHAR ( 64 ) DEFAULT NULL,
                                              wx_sub_pay_chl VARCHAR ( 128 ) DEFAULT NULL,
                                              ddt_msg VARCHAR ( 1024 ) DEFAULT NULL,
                                              ely_stl VARCHAR ( 16 ) DEFAULT NULL,
                                              ely_stl_fee INT ( 10 ) DEFAULT NULL,
                                              is_lgh_ast VARCHAR ( 8 ) DEFAULT NULL,
                                              ddt_stt_dtm VARCHAR ( 32 ) DEFAULT NULL,
                                              ddt_end_dtm VARCHAR ( 32 ) DEFAULT NULL,
                                              rec_stt_dtm VARCHAR ( 32 ) DEFAULT NULL,
                                              rec_end_dtm VARCHAR ( 32 ) DEFAULT NULL,
                                              crt_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                              upd_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                                              PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for repay_apply_dts_a
-- ----------------------------
DROP TABLE
    IF
        EXISTS repay_apply_dts_a;
CREATE TABLE repay_apply_dts_a (
                                   id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                                   repay_apply_no VARCHAR ( 64 ) NOT NULL,
                                   uid VARCHAR ( 64 ) NOT NULL,
                                   biz_serial VARCHAR ( 64 ) NOT NULL,
                                   repay_type VARCHAR ( 16 ) NOT NULL,
                                   repay_amount INT ( 10 ) NOT NULL,
                                   repay_success_amount INT ( 10 ) NOT NULL,
                                   repay_failure_amount INT ( 10 ) NOT NULL,
                                   repay_status VARCHAR ( 16 ) NOT NULL,
                                   status_desc VARCHAR ( 128 ),
                                   repay_way VARCHAR ( 32 ) NOT NULL,
                                   repay_lock_serial VARCHAR ( 64 ) NOT NULL,
                                   favor_items VARCHAR(4096) DEFAULT NULL,
                                   repay_tag VARCHAR ( 64 ),
                                   ext_field VARCHAR(4096) DEFAULT NULL,
                                   edtion INT ( 11 ) NOT NULL DEFAULT 0,
                                   request_source VARCHAR ( 32 ) NOT NULL,
                                   create_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   create_by VARCHAR ( 32 ),
                                   update_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                                   update_by VARCHAR ( 32 ),
                                   PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for repay_apply_pay_item
-- ----------------------------
DROP TABLE
    IF
        EXISTS repay_apply_pay_item;
CREATE TABLE repay_apply_pay_item (
                                      id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                                      repay_apply_no VARCHAR ( 64 ) NOT NULL,
                                      pay_type VARCHAR ( 16 ) NOT NULL,
                                      pay_instrument_no VARCHAR ( 64 ) NOT NULL,
                                      pay_amount INT ( 10 ) NOT NULL,
                                      ext_info VARCHAR(4096) DEFAULT NULL,
                                      create_at datetime DEFAULT CURRENT_TIMESTAMP,
                                      create_by VARCHAR ( 32 ),
                                      update_at datetime AS CURRENT_TIMESTAMP,
                                      update_by VARCHAR ( 32 ),
                                      PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for repay_apply_stage_plan_item
-- ----------------------------
DROP TABLE
    IF
        EXISTS repay_apply_stage_plan_item;
CREATE TABLE repay_apply_stage_plan_item (
                                             id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                                             repay_apply_no VARCHAR ( 64 ) NOT NULL,
                                             stage_plan_no VARCHAR ( 64 ) NOT NULL,
                                             stage_no SMALLINT ( 6 ) NOT NULL,
                                             stage_order_no VARCHAR ( 64 ) NOT NULL,
                                             amount INT ( 10 ) NOT NULL,
                                             create_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                             create_by VARCHAR ( 32 ),
                                             update_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                                             update_by VARCHAR ( 32 ),
                                             PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for repay_data_for_delete
-- ----------------------------
DROP TABLE
    IF
        EXISTS repay_data_for_delete;
CREATE TABLE repay_data_for_delete ( id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT, rpy_apy_id BIGINT ( 20 ) NOT NULL, ext_tab_ids VARCHAR(4096) NOT NULL, PRIMARY KEY ( id ) );-- ----------------------------
-- Table structure for repay_trial_bill
-- ----------------------------
DROP TABLE
    IF
        EXISTS repay_trial_bill;
CREATE TABLE repay_trial_bill (
                                  id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                                  repay_trial_bill_no VARCHAR ( 64 ) NOT NULL,
                                  uid VARCHAR ( 64 ) NOT NULL,
                                  repay_apply_no VARCHAR ( 64 ) NOT NULL,
                                  repay_contract_no VARCHAR ( 64 ) NOT NULL,
                                  repayment_bill_no VARCHAR ( 64 ) NOT NULL,
                                  repay_way VARCHAR ( 64 ) NOT NULL,
                                  repay_category VARCHAR ( 64 ) NOT NULL,
                                  trial_request text,
                                  early_settle VARCHAR ( 16 ) DEFAULT NULL,
                                  trial_result_amount BIGINT ( 20 ) NOT NULL,
                                  trial_result_component text NOT NULL,
                                  loan_trial_result text NOT NULL,
                                  bgw_trial_result text NOT NULL,
                                  ext_info text NOT NULL,
                                  edition INT ( 11 ) NOT NULL DEFAULT 0,
                                  created_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  created_by VARCHAR ( 64 ) NOT NULL,
                                  updated_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                                  updated_by VARCHAR ( 64 ) NOT NULL,
                                  PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for repayment_bill
-- ----------------------------
DROP TABLE
    IF
        EXISTS repayment_bill;
CREATE TABLE repayment_bill (
                                id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                                repayment_bill_no VARCHAR ( 64 ) NOT NULL,
                                uid VARCHAR ( 64 ) NOT NULL,
                                repay_apply_no VARCHAR ( 64 ) NOT NULL,
                                repay_type VARCHAR ( 16 ) NOT NULL,
                                repayment_bill_type VARCHAR ( 32 ) NOT NULL,
                                repay_amount INT ( 10 ) NOT NULL,
                                left_deduct_amount INT ( 10 ) NOT NULL,
                                repay_status VARCHAR ( 16 ) NOT NULL,
                                status_desc VARCHAR ( 128 ),
                                repay_by_seq TINYINT ( 1 ) DEFAULT NULL,
                                edtion INT ( 10 ) NOT NULL DEFAULT 0,
                                create_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                create_by VARCHAR ( 32 ),
                                update_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                                update_by VARCHAR ( 32 ),
                                PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for repayment_pay_item
-- ----------------------------
DROP TABLE
    IF
        EXISTS repayment_pay_item;
CREATE TABLE repayment_pay_item (
                                    id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                                    repayment_bill_no VARCHAR ( 64 ) NOT NULL,
                                    pay_type VARCHAR ( 16 ) NOT NULL,
                                    pay_instrument_no VARCHAR ( 64 ) NOT NULL,
                                    pay_amount INT ( 10 ) NOT NULL,
                                    ext_info VARCHAR(4096) DEFAULT NULL,
                                    create_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    create_by VARCHAR ( 32 ),
                                    update_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                                    update_by VARCHAR ( 32 ),
                                    PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for repayment_stage_plan_item
-- ----------------------------
DROP TABLE
    IF
        EXISTS repayment_stage_plan_item;
CREATE TABLE repayment_stage_plan_item (
                                           id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                                           repayment_bill_no VARCHAR ( 64 ) NOT NULL,
                                           stage_plan_no VARCHAR ( 64 ) NOT NULL,
                                           stage_no SMALLINT ( 6 ),
                                           stage_order_no VARCHAR ( 64 ) NOT NULL,
                                           amount INT ( 10 ) NOT NULL,
                                           create_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                           create_by VARCHAR ( 32 ),
                                           update_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                                           update_by VARCHAR ( 32 ),
                                           PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for t_event
-- ----------------------------
DROP TABLE
    IF
        EXISTS t_event;
CREATE TABLE t_event (
                         id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                         biz_serial VARCHAR ( 64 ) NOT NULL,
                         event_no CHAR ( 64 ) NOT NULL,
                         event_type VARCHAR ( 64 ) NOT NULL,
                         event_data_json_str text,
                         handle_status VARCHAR ( 32 ) NOT NULL,
                         finish_time datetime DEFAULT NULL,
                         next_handle_time datetime NOT NULL,
                         handled_times INT ( 6 ) NOT NULL,
                         last_handle_time datetime DEFAULT NULL,
                         last_handle_msg VARCHAR ( 512 ) DEFAULT NULL,
                         relation_event_no VARCHAR ( 64 ) DEFAULT NULL,
                         relation_biz_no VARCHAR ( 64 ) NOT NULL,
                         system_no VARCHAR ( 32 ) NOT NULL,
                         edtion INT ( 11 ) NOT NULL DEFAULT 0,
                         create_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         create_by VARCHAR ( 32 ),
                         update_at datetime NOT NULL AS CURRENT_TIMESTAMP,
                         update_by VARCHAR ( 32 ),
                         PRIMARY KEY ( id )
);-- ----------------------------
-- Table structure for t_event_his
-- ----------------------------
DROP TABLE
    IF
        EXISTS t_event_his;
CREATE TABLE t_event_his (
                             id BIGINT ( 20 ) NOT NULL AUTO_INCREMENT,
                             event_no CHAR ( 64 ) NOT NULL,
                             biz_serial VARCHAR ( 64 ) DEFAULT NULL,
                             event_type VARCHAR ( 64 ) NOT NULL,
                             event_data_json_str MEDIUMTEXT,
                             handle_status VARCHAR ( 32 ) NOT NULL,
                             finish_time datetime DEFAULT NULL,
                             next_handle_time datetime NOT NULL,
                             handled_times INT ( 6 ) NOT NULL,
                             last_handle_time datetime DEFAULT NULL,
                             last_handle_msg VARCHAR ( 512 ) DEFAULT NULL,
                             insert_time datetime NOT NULL,
                             relation_event_no VARCHAR ( 64 ) DEFAULT NULL,
                             relation_biz_no VARCHAR ( 64 ) NOT NULL,
                             system_no VARCHAR ( 32 ) NOT NULL,
                             create_at datetime NOT NULL,
                             create_by VARCHAR ( 64 ),
                             update_at datetime NOT NULL,
                             update_by VARCHAR ( 64 ),
                             PRIMARY KEY ( id )
);