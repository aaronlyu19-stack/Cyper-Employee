
---
# 一、放款部分

### BankEnum 配置
| 名称 | 操作类型 | value |
| :--: | :--: | :--: |
| loan-util.`BankEnum` | 新增 | BOBANK("fundCoreService",FundPayWay.SUPER_NET,"蓝海银行"); |
| loan-util-boot.`BankEnum` | 新增 | BOBANK("fundCoreService",FundPayWay.SUPER_NET,"蓝海银行"); |
| loan-util-boot-enum.`BankEnum` | 新增 | BOBANK("fundCoreService",FundPayWay.SUPER_NET,"蓝海银行"); |


### Fundcore配置
| 名称 | 类型 | value | 作用 |
| :--: | :--: | :--: | :--: |

| `bank_support_biz_conf` | 修改 | "BOBANK": [ "LEND" ] | 当前资方支持的业务类型（放款）|

| `fundcore_lend_bsKey_config` | 修改 | "BOBANK": "fundcore_bobank_lend" | 当前资方放款对应的业务流 |

| `fundcore_unite_risk_control_ext_param` | 修改 | "BOBANK":{"esignFilegwInterfaces":[{"esignInterfaceId":"bobank.sxht.contract"},{"esignInterfaceId":"bobank.sfzxsqxy.contract"},{"esignInterfaceId":"bobank.rhzxsqxy.contract"}]} | 联合风控需要生成的协议 |

| `fundcore_bank_esign_info` | 修改 | "bobank.rhzxsqxy.contract":{"interfaceId":"bobank.rhzxsqxy.contract","templateCode":"bobank_rhzxsqxy","assembleClassTemplate":"","assembleClassName":"boBankRhzxsqxyESignService","needTransfer":true,"fileGwTransferId":"u.bobank.rhzxsqxy"},"bobank.sfzxsqxy.contract":{"interfaceId":"bobank.sfzxsqxy.contract","templateCode":"bobank_sfzxsqxy","assembleClassTemplate":"","assembleClassName":"boBankSfzxsqxyESignService","needTransfer":true,"fileGwTransferId":"u.bobank.sfzxsqxy"},"bobank.jkht.contract":{"interfaceId":"bobank.jkht.contract","templateCode":"bobank_jkht","assembleClassTemplate":"","assembleClassName":"boBankJkhtESignService","needTransfer":true,"fileGwTransferId":"u.bobank.jkht","needRecharge":true,"rechargeFileGwTransferId":"d.bobank.jkht.contract.recharge"},"bobank.sxht.contract":{"interfaceId":"bobank.sxht.contract","templateCode":"bobank_sxht","assembleClassTemplate":"","assembleClassName":"boBankSxhtESignService","needTransfer":true,"fileGwTransferId":"u.bobank.sxht","needRecharge":true,"rechargeFileGwTransferId":"d.bobank.sxht.contract.recharge"},"bobank.dbht.contract":{"interfaceId":"bobank.dbht.contract","templateCode":"bobank_dbht","assembleClassTemplate":"","assembleClassName":"boBankDbhtESignService","needTransfer":true,"fileGwTransferId":"u.bobank.dbht"},"bobank.shfwxy.contract":{"interfaceId":"bobank.shfwxy.contract","templateCode":"bobank_shfwxy","assembleClassTemplate":"","assembleClassName":"boBankShfwxyESignService","needTransfer":true,"fileGwTransferId":"u.bobank.shfwxy"},"bobank.wtdksqs.contract":{"interfaceId":"bobank.wtdksqs.contract","templateCode":"bobank_wtdksqs","assembleClassTemplate":"","assembleClassName":"boBankWtdksqsESignService","needTransfer":true,"fileGwTransferId":"u.bobank.wtdksqs"} |  资方生成合同配置 |

// todo-gzz: error  fundcore_bank_esign_interface_trans 新增需要关联到fundcorea,fundcoreb,fundcorec,fundcored
| `fundcore_bank_esign_interface_trans` | 新增 | {"BOBANK":{"creditTemCode":["bobank_rhzxsqxy","bobank_sxht","bobank_sfzxsqxy"],"lendTemCode":["bobank_jkht","bobank_wtdksqs"],"allTemCode":["bobank_rhzxsqxy","bobank_sxht","bobank_sfzxsqxy","bobank_jkht","bobank_wtdksqs"]}} | 分阶段需要通过接口方式传输给资方的协议 |

| `fundcore_fund_darkness` | 修改 | "BOBANK":{"begin":{"hour":23,"minute":30},"end":{"hour":00,"minute":30}} | 黑暗期配置 |

|`funcore_obtain_data_by_self_config` | 修改 | "BOBANK/COLLECTION_FILE_UPLOAD":[{"fetchEnum":"CONSTANT","outputKey":"fileName","inputKey":"CJ000028_%s_01.zip"}],"BOBANK/REPAY_TRAIL":[{"fetchEnum":"SPEL","outputKey":"repayCardInfo","inputKey":"@cardFCService.defaultRepayCardInfo(#this.getOrderNo(),null,null)"}], | 体系化取数 |

|`fundcore_lend_file_trans_config` | 修改 | u.bobank.trans.file | 体系化取数 |

|`fundcore_obtain_data_config` | 体系化取数 | "BOBANK/CREDIT":[{"tmplKey":"r_fundcore_r_lend_common_params","order":1,"paramKeys":["uid","cardNo"]},{"tmplKey":"r_fundcore_r_common_divisioncode","order":2,"paramKeys":["province","city","area","idAddress"]},{"tmplKey":"r_fundcore_r_hb_credit_limit_API","order":3,"paramKeys":["uid"]}],"BOBANK/UPDATE":[{"tmplKey":"r_fundcore_r_query_user_photo","order":1,"paramKeys":["uid"]}],"BOBANK/QUOTA":[{"tmplKey":"r_fundcore_r_lend_common_params","order":1,"paramKeys":["uid","cardNo"]},{"tmplKey":"r_fundcore_r_common_divisioncode","order":2,"paramKeys":["province","city","area","idAddress"]}], | 注意：需要查看下魔方中key是否授权 |

| `fundcore_seq_generate_rule` | 放款 还款生成申请号 | "LEND":{"BOBANK":{"prefix":"bole","dateStyle":"yyyyMMdd","length":25}}        还款："REPAY":{"BOBANK":{"prefix":"bore","dateStyle":"yyyyMMdd","length":32}} |r_fundcore_r_query_user_photo

| `fundcore_query_timeout_config` | 查询时间超时设置 | "BOBANK": 30 |

| `fundcore_bank_esign_mapping` | 修改 | "BOBANK.CREDIT":{"bank":"BOBANK","interfaceId":["bobank.sxht.contract","bobank.sfzxsqxy.contract","bobank.rhzxsqxy.contract"]},"BOBANK.LEND":{"bank":"BOBANK","interfaceId":["bobank.jkht.contract","bobank.wtdksqs.contract"]},"BOBANK.LEND_QUERY":{"bank":"BOBANK","interfaceId":["bobank.shfwxy.contract","bobank.dbht.contract"]},"BOBANK":{"bank":"BOBANK","interfaceId":["bobank.rhzxsqxy.contract","bobank.sxht.contract","bobank.sfzxsqxy.contract","bobank.shfwxy.contract","bobank.jkht.contract","bobank.dbht.contract","bobank.wtdksqs.contract"]} | 需要生成的协议 |

| `fundcore_lend_success_gen_contract_map` | 修改 | "BOBANK": "fundcore_bobank_upload_lend_esign" | 放款成功后生成协议 |

|`fundcore_support_bank_config` | 修改 | "BOBANK" | 当前应用支持的资方 |

| `lend_card_type` | 修改 | "CREDIT": [ "BOBANK" ] | 支持的放款卡，储蓄卡、信用卡均支持 |

|`fundcore_repay_grace_period_config` | 修改 | "BOBANK": 3 | 宽限期 |

|`fundcore_biz_flow_job_bskey` | 业务流重新拉起 | "BOBANK":["fundcore_bobank_upload_lend_esign","fundcore_file_merge_transfer","fundcore_bobank_file_gen","fundcore_bobank_repay","fundcore_file_gen"] | 业务流重新拉起 |

|`fundcore_file_callback_config` | filegw回调通知 | "BOBANK": [ "d.bobank.jkht.contract.recharge" ] | filegw回调通知 |

| `fundgw_mapping_config` | 网关配置信息 | "BOBANK_CREDIT_APPLY":{"interfaceId":"bobank.credit.apply","appId":"fundcore.bobank"},"BOBANK_CREDIT_QUERY":{"interfaceId":"bobank.credit.query","appId":"fundcore.bobank"},"BOBANK_QUOTA_HANDLE":{"interfaceId":"bobank.lend.apply","appId":"fundcore.bobank"},"BOBANK_LEND_QUERY":{"interfaceId":"bobank.lend.query","appId":"fundcore.bobank"},"BOBANK_REPAY_PLAN_QUERY":{"interfaceId":"bobank.repay.plan.query","appId":"fundcore.bobank"},"BOBANK_REPAY_TRIAL":{"interfaceId":"bobank.repay.trial","appId":"fundcore.bobank"},"BOBANK_REPAY_APPLY":{"interfaceId":"bobank.repay.apply","appId":"fundcore.bobank"},"BOBANK_REPAY_QUERY":{"interfaceId":"bobank.repay.query","appId":"fundcore.bobank"}, |

// todo-gzz: error 工单
### bankgateway
| 名称 | 描述 |
| :--: | :--: | :--: |
| `loan_adjust_repay_date_banks` | BOBANK | 对客还款日早一条 |


### Job
| 名称 | 描述 |
| :--: | :--: |
| `bobankLendReconJob` | 放款对账 |
| `bobankRepayReconJob` | 蓝海还款对账 |
| `bobankRepayFileTransferJob` | 还款文件 |
| `bobankRepayDetailFileTransferJob` | 代偿文件 |


### Fundgw配置
| 名称 | 组名称 | keyName | value |
| :--: | :--: | :--: | :--: |
| `gw_group_param` | `bobank-fundcore` | creditFailCodes | '0002|0004|0024|0031|0033|0034|0036|0037|0038|0041|0043|0045|0054' | 授信失败 |

| `gw_group_param` | `bobank-fundcore` | creditNoExistCodes | '0021' | 授信结果不存在 |

| `gw_group_param` | `bobank-fundcore` | lendFailApplyCodes | 21|07 | 放款状态失败 |

| `gw_group_param` | `bobank-fundcore` | lendFailCodes | 0024|0031|0033|0036 | 放款code失败 |

| `gw_group_param` | `bobank-fundcore` | lendNoExistCodes | | 放款不存在 |

| `gw_group_param` | `bobank-fundcore` | repayFailCodes | | 还款失败 |

| `gw_group_param` | `bobank-fundcore` | repayTrialFailCodes | |


### FileGW配置  
| 名称 | 配置内容 | 类型 |
| :--: | :--: | :--: |
|`d.bobank.reconcil.lend` | `后续需要将合作方编号改成生产的` |
|`d.bobank.repay.recon.file` | `后续需要将合作方编号改成生产的` |
| 脚本及配置项添加 | `后续需要将合作方编号改成生产的` |


### 取数
需要注意是否授权给fundcoreb
r_fundcore_r_lend_common_params
r_fundcore_r_common_divisioncode
r_fundcore_r_hb_credit_limit_API
r_fundcore_r_query_user_photo
r_fundcore_r_lend_common_params
r_fundcore_r_apply_citiccfc_personas_card


### 决策流
`fundcore_bobank_lend`  --over
`fundcore_unite_risk_esign_push`  -- 联合风控
`fundcore_bobank_file_upload`  --over
`fundcore_lend_based_credit`  -- 线上已经有的
`fundcore_esign_push`         -- 线上已经有的
`fundcore_bobank_upload_lend_esign`  --over
`fundcore_bobank_repay`  --over


生产出口IP：
阿里云生产出口：123.57.61.128，
AWS生产出口IP(双活)：54.223.72.100、54.223.87.159
AWS生产SFTP：54.223.89.43 




# 二、还款部分
### FundCore配置项
| 名称 | 类型 | value |
| :--: | :--: | :--: |
| `fundcore_pre_repay_check_config` | 还款校验 | "BOBANK":["REPAY_ADVANCE","DUE_SETTLE","SETTLE_ADVANCE"] |

| `fundcore_need_dark_period_byscene` | 还款黑暗期配置 | {"REPAY_TRIAL":["BOBANK"],"REPAY":["BOBANK"]} |

| `fundcore_repay_biz_key` | 还款业务流 | "BOBANK": "fundcore_bobank_repay" |

| `fundcore_seq_generate_rule` | 还款生成申请号 | "BOBANK":{"prefix":"bore","dateStyle":"yyyyMMdd","length":32} |


db脚本:
    stage_order.loanReceiptNo 添加索引
    stage_plan.loanReceiptNo 添加索引loan_asset_banks

### Fundgw配置
| 名称 | 类型 |
| :--: | :--: |
| 脚本，及配置 |

### FileGW配置  
| 名称 | 配置内容 | 类型 |
| :--: | :--: | :--: |
| 脚本，及配置 |

### bankgateway 配置
| 名称 | 配置内容 | 类型 |
| :--: | :--: | :--: |
| loan_asset_banks | 轻重资产属性 | heavyAssetBanks |

### 特殊配置
数据库
sftp
出口网关
公私钥匙


### HB && BOBANK
1.HB to sftp用户名和密码
2.HB to 公钥public.der

### 出口网关别名
egress_m_wegobank_cn

### fundcoreb proplus
fundcore.mq.bobank = true
fundcore.bobank.instance = bobankfund
caijiajia.db.routing.initKeys = BOBANK
工单号：PZGX-201912000198



fundcorea 
fundcorec
bankgateway