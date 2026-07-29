
---
# 一、放款部分

### Fundcore配置

| 名称 | 类型 |
| :--: | :--: |
| `bank_support_biz_conf` | 修改 |
| `fundcore_lend_bsKey_config` | |
| `fundcore_once_credit_apply`|`SRCBANK`|
| `fundcore_channel_config` | `"SRCBANK": "HB"` |
| `fundcore_obtain_data_config` | `SRCBANK/CREDIT`、`SRCBANK/QUOTA` |
| `fundcore_seq_generate_rule` |  |
|`bank_merchant_no_config`|``|
| `fundcore_fund_darkness` | `SRCBANK` |
| `fundcore_contaract_upload_bsKey` | |
| `fundcore_query_timeout_config` | |
| `fundgw_mapping_config` |
| `fundcore_bank_esign_mapping` | |
| `fundcore_bank_esign_info` | |
| `fundcore_support_bank_config` | `fundcorec`|
| `fundcore_biz_flow_job_bskey` | |
|`fundcore_loan_use_config`||


| `fundcore_bank_info_config` | `ZBANK` |

### Job
| 名称 | |
| :--: | :--: |
|`srcbankLendReconJob`||
|`srcbankESignSecondSignJob`||

### Fundgw配置

| 名称 | 类型 |
| :--: | :--: |
| `gw_app_po` | |
| `gw_inst_po` |  |
| `gw_communication_po` ||
| `gw_cert_algomap_po` | |
| `gw_message_process_po` ||
| `gw_interface_po` | |
| `gw_app_interface_map_po` | |
| `gw_cert_config_po` |  |

### FileGW配置  

| 名称 | 配置内容 | 类型 |
| :--: | :--: | :--: |
| `gw_file_path` | |
| `gw_file_interface` | |
| `gw_file_resource` | `srcbank.sftp` | |



| `gw_file_event_trigger` | `d.zbank.reconcil.lend` | |

### 取数
`r_fundcore_r_lend_common_params`  
`r_fundcore_r_common_divisioncode`
`r_card_r_card_API`
`r_fundcore_r_hb_credit_limit_API`

### 决策流
`fundcore_srcbank_lend`
`fundcore_esign_upload`

### seq
| 名称 |
| :--: |


# 二、还款部分

### Fundcore配置

| 名称 | 类型 |
| :--: | :--: |
| `fundcore_repay_grace_period_config` |  `"SRCBANK":3` |
| `fundcore_pre_repay_check_config` |  `"SRCBANK": ["SETTLE_ADVANCE","DUE_SETTLE"]` |
| `fundcore_repay_biz_key` |  `"SRCBANK": "fundcore_srcb_repay",` |
| `fundcore_repay_channel_config_v2` |  `,"SRCBANK": {
                                             "ALL_CASE": "PAYMENT"
                                           }` |
| `fundcore_repay_result_handle_support` |  `"fundcored": [
                                                 "SRCBANK"
                                               ]` |
| `fundcore_seq_generate_rule` |  `"SRCBANK": {
                                         "prefix": "SRCB",
                                         "dateStyle": "yyyyMMdd",
                                         "length": 32
                                       }` |
| `fundcore_fund_darkness` |  `"SRCBANK": {
                                   "begin": {
                                     "hour": 22,
                                     "minute": 15
                                   },
                                   "end": {
                                     "hour": 1,
                                     "minute": 0
                                   }
                                 }` |
| `fundcore_biz_flow_job_bskey` | |

### Job
| 名称 | |
| :--: | :--: |
|`srcbRepayReconJob`||

### Fundgw配置

| 名称 | 类型 |
| :--: | :--: |
| `gw_message_process_po` ||
| `gw_interface_po` | |
| `gw_app_interface_map_po` | |

### FileGW配置  

| 名称 | 配置内容 | 类型 |
| :--: | :--: | :--: |
| `gw_file_path` | |
| `gw_file_interface` | |
| `gw_file_event_trigger` | `d.zbank.reconcil.repay` | |

### 取数

### 决策流
`fundcore_srcb_repay`

### seq
| 名称 |
| :--: |
| `fundcore_seq_generate_rule` |





