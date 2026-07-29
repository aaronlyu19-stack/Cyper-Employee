
---
# 一、放款部分

### Fundcore配置

| 名称 | 类型 |
| :--: | :--: |
| `bank_support_biz_conf` | 修改 |
| `fundcore_lend_bsKey_config` | |
| `fundcore_obtain_data_config` | `QINNOBANK/CREDIT`、`QINNOBANK/QUOTA` |
| `fundcore_seq_generate_rule` |  |
| `fundcore_fund_darkness` | `QINNOBANK` |
| `fundgw_mapping_config` |
|`fundcore_loan_use_config`||
|`fundcore_card_support_banks`|
|`fundcore_support_pre_crt_credit_apply_no_bank`||

| `fundcore_bank_esign_mapping` | |
| `fundcore_bank_esign_info` | |
|`funcore_obtain_data_by_self_config`|
|`fundcore_lend_file_trans_config`|
|`fundcore_bank_biz_decision`||


| `fundcore_support_bank_config` | `fundcoreb`|
| `fundcore_biz_flow_job_bskey` | |



| `fundcore_channel_config` | `"SRCBANK": "HB"` |
|`bank_merchant_no_config`|``|
| `fundcore_contaract_upload_bsKey` | |
| `fundcore_query_timeout_config` | |
| `fundcore_bank_info_config` | `ZBANK` |

### Job
| 名称 | |
| :--: | :--: |
|`srcbankLendReconJob`||
|`srcbankESignSecondSignJob`||



# 二、还款部分

### Fundcore配置

| 名称 | 类型 |
| :--: | :--: |

| `fundcore_pre_repay_check_config` |  |
| `fundcore_repay_channel_config_v2` | 
| `fundcore_repay_grace_period_config` |  |
| `fundcore_repay_biz_key` ||
|`fundcore_bank_biz_decision`||
|`fundcore_bank_info_config`||

| `fundcore_biz_flow_job_bskey` | |
| `fundcore_seq_generate_rule` |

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





