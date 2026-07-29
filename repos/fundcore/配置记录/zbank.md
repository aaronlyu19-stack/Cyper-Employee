
---
# 一、放款部分

### Fundcore配置

| 名称 | 类型 |
| :--: | :--: |
| `fundcore_sync_flow_config` | 新增 |
| `bank_support_biz_conf` | 修改 |
| `fundcore_lend_bsKey_config` | |
| `fundcore_support_bank_config` | |
| `lend_card_type` | |
| `fundcore_fund_darkness` | `ZBANK` |
| `fundcore_seq_generate_rule` | 前缀与渠道编号要保持一致，注意修改字符串长度 |
| `fundcore_obtain_data_config` | `ZBANK/CREDIT`、`ZBANK/QUOTA` |
| `fundcore_channel_config` | `"ZBANK": "HB"` |
| `fundgw_mapping_config` | `ZBANK_CONTRACT_NOTIFY`、`ZBANK_CREDIT_APPLY`、`ZBANK_CREDIT_QUERY`、`ZBANK_QUOTA_HANDLE`、`ZBANK_LEND_QUERY`、`ZBANK_REPAY_PLAN_QUERY` |
| `fundcore_repay_sync_config` | `ZBANK` |
| `fundcore_biz_flow_job_bskey` | |
| `fundcore_bank_esign_mapping` | `ZBANK` |
| `fundcore_bank_esign_info` | `zbank.zxcxsqs.contract`、`zbank.sfshcx.contract`、`zbank.grxfdkht.contract`、`zbank.grxfdkedht.contract`、`zbank.wtdbht.contract`、`zbank.jkfuxy.contract`、`zbank.zhwtkksqs.contract` |
| `fundcore_first_order_recharge_bank_template` | |
| `fundcore_contaract_upload_bsKey` | |
| `fundcore_query_timeout_config` | |
| `fundcore_once_credit_apply`|`ZBANK`|
| `fundcore_bank_info_config` | `ZBANK` |

### Job
| 名称 | |
| :--: | :--: |
| `zbankESignSecondSignJob` | |
| `cebTrustContractUploadTransferJob` | |

### Fundgw配置

| 名称 | 类型 |
| :--: | :--: |
| `gw_app_po` | `fundcore.zbank` |
| `gw_inst_po` | `fundcore.zbank` |
| `gw_communication_po` | `zbank.file.notify.communication`、`zbank.credit.apply.communication`、`zbank.credit.query.communication`、`zbank.lend.apply.communication`、`zbank.lend.query.communication`、`zbank.repayplan.query.communication` |
| `gw_cert_algomap_po` | `zbank.cert.code` |
| `gw_message_process_po` | `zbank.file.notify.process`、`zbank.credit.apply.process`、`zbank.credit.query.process`、`zbank.lend.apply.process`、`zbank.lend.query.process`、`zbank.repay.plan.process` |
| `gw_interface_po` | `zbank.contract.notify.interface`、`zbank.credit.apply.interface`、`zbank.credit.query.interface`、`zbank.lend.apply.interface`、`zbank.lend.query.interface`、`zbank.repayplan.query.interface` |
| `gw_app_interface_map_po` | `fundcore.zbank/zbank.contract.notify.interface`、`fundcore.zbank/zbank.credit.apply.interface`、`fundcore.zbank/zbank.credit.query.interface`、`fundcore.zbank/zbank.lend.apply.interface`、`fundcore.zbank/zbank.lend.query.interface`、`fundcore.zbank/zbank.repayplan.query.interface` |
| `gw_cert_config_po` | `zbank.cert.code` |

### FileGW配置  

| 名称 | 配置内容 | 类型 |
| :--: | :--: | :--: |
| `gw_file_path` | `u.zbank.id.back`、`u.zbank.id.front`、`u.zbank.livephoto`、`d.zbank.reconcil.lend`、`u.zbank.zhwtkksqs.contract`、`u.zbank.wtdb.contract`、`d.zbank.lend.contract.recharge`、`d.zbank.credit.recharge` |  |
| `gw_file_interface` | `u.zbank.id.back` 、 `u.zbank.id.front`、`u.zbank.livephoto`、`d.zbank.reconcil.lend`、`u.zbank.zhwtkksqs.contract`、`u.zbank.wtdb.contract`、`d.zbank.lend.contract.recharge`、`d.zbank.credit.recharge` | |
| `gw_file_resource` | `zbank.sftp` | |
| `gw_file_event_trigger` | `d.zbank.reconcil.lend` | |

### 取数
`r_fundcore_r_lend_common_params`  
`r_fundcore_r_common_divisioncode`
`r_card_r_card_API`
`r_fundcore_r_hb_credit_limit_API`

### 决策流
`fundcore_zbank_lend`

### seq
| 名称 |
| :--: |
| file_transfer_seq_no |
| lend_query_seq_no |
| credit_query_seq_no |
| repay_plan_seq_no |


---
# 二、还款部分

### FundCore配置项

| 名称 | 类型 | 
| :--: | :--: |
| `fundcore_bank_info_config` | `ZBANK` |
| `fundcore_pre_repay_check_config` |`SETTLE_ADVANCE`,`DUE_SETTLE` |
|`fundcore_split_warranty_fee`|`ZBANK`|
|`fundcore_repay_trial_bsKey_config`|`fundcore_repay_trail_by_settle`|
|`funcore_obtain_data_by_self_config`|`ZBANK/REPAY_TRAIL`|
|`fundcore_repay_channel_config_v2`|`ALL_CASE:ZBANK`|
|`fundgw_mapping_config`|`ZBANK_REPAY_TRIAL`,`ZBANK_REPAY`,`ZBANK_REPAY_ALL`,`ZBANK_REPAY_QUERY`|
|`fundcore_repay_biz_key`|`fundcore_zbank_repay`|
|`fundcore_biz_flow_job_bskey`|`ZBANK:fundcore_zbank_repay`|

### Fundgw配置

| 名称 | 类型 |
| :--: | :--: |

| `gw_communication_po` |`zbank.repaySingle.apply.communication` ,`zbank.repayAll.apply.communication`,`zbank.repay.query.communication `,`zbank.repay.trial.communication`|
| `gw_interface_po` |`zbank.repaySingle.apply.interface `,`zbank.repayAll.apply.interface`,`zbank.repay.query.interface`,`zbank.repay.trial.interface` |
| `gw_message_process_po` | `zbank.repaySingle.apply.process `,`zbank.repayAll.apply.process`,`zbank.repay.query.process`,`zbank.repay.trial.process` |
| `gw_app_interface_map_po` | `fundcore.zbank/zbank.repaySingle.apply.interface `,`fundcore.zbank/zbank.repayAll.apply.interface`,`fundcore.zbank/zbank.repay.query.interface`,`fundcore.zbank/zbank.repay.trial.interface`|

### FileGW配置  

| 名称 | 配置内容 | 类型 |
| :--: | :--: | :--: |
| `gw_file_path` |`d.zbank.reconcil.repay`,`d.zbank.reconcil.compensatory`|
| `gw_file_interface` | `d.zbank.reconcil.repay`,`d.zbank.reconcil.compensatory`|
| `gw_file_event_trigger` | `d.zbank.reconcil.repay`,`d.zbank.reconcil.compensatory`|

### 输入项
`planMarginCheck`


### Job
| 名称 | |
| :--: | :--: |
| `zbankLendReconJob` | |
| `zbankRepayReconJob` | |
| `zbankCompensatoryReconJob` | |

### seq
| 名称 |
| :--: |
| repay_trial_seq_no |
