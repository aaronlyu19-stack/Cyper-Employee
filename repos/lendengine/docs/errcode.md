# 错误码文档

## 概述

本文档记录 LendEngine 借款引擎所有的错误码及其说明。错误码定义在 `ErrorRspCode` 枚举类中。

## 错误码分类

### 1. 通用错误 (1xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 1001 | 公共错误未识别异常原因 | COMMON_ERROR_CODE |
| 1002 | 无异常描述 | COMMON_ERROR_CODE_WITHOUT_DESC |
| 1003 | 参数异常 | PARAM_ERROR |

### 2. 内部错误 (2xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 2001 | 内部错误 | INNER_ERROR |
| 2002 | 不支持的功能或方法 | UN_SUPPORT |
| 2003 | RPC调用失败 | RPC_CALL_ERROR |
| 2004 | 不支持的的业务类型：%s | UN_SUPPORT_BIZ_TYPE |
| 2005 | 当前情况不可用，请您稍后再试。 | COMMON_ERROR |
| 2006 | 获取序列号服务异常 | SEQUENCE_ERROR |
| 2007 | 创建orderNo序列号异常 | SEQUENCE_ORDER_ERROR |
| 2008 | 创建cusOrderNo序列号异常 | SEQUENCE_CUS_ORDER_NO_ERROR |

### 3. 数据库实体错误 (4xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 4001 | 指定的数据库实体不存在, 参数：%s | ENTITY_NOT_FOUND |
| 4002 | 线程中断 | JOB_INTERRUPTED |
| 4003 | 实体%s 状态变更错误,原状态:%s 目标状态:%s | ILLEGAL_STATUS_UPDATE |
| 4004 | 数据表订单信息变更失效, 参数：%s | ORDER_LOSE_EFFICACY |
| 4004 | 数据表订单信息无法变更 | ORDER_CAN_NOT_UPDATE |
| 4005 | LendApply实体不存在,uid:%s,source:%s,lendType:s%,bizType:%s | APPLY_ENTITY_NOT_FOUND |
| 4006 | 实体%s 版本号与预期不符 | ILLEGAL_VERSION_UPDATE |
| 4008 | 配置参数%s 为空 | ILLEGAL_CONFIG_ERROR |

### 4. 用户相关错误 (5xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 5001 | 身份信息已失效 | ID_UN_VALID |
| 5002 | 综合评分不足，无法借款 | USER_BLOCKED |
| 5003 | 卡号与用户不匹配,cardId:%s , uid:%s | USER_CARD_NOT_EQUALS |
| 5004 | 实体：%s当前状态:%s不允许此操作：%s | STATUS_NOT_SUPPORT_OPERATE |
| 5005 | %s没有绑定借款卡 | LEND_CARD_NOT_BOUND |
| 5005 | %s没有绑定对公借款卡 | CORPORATE_CARD_NOT_BOUND |
| 5006 | 非常抱歉，由于资金方限制，您当前暂不能进行借款 | ERROR_TT_NO_CREDIT |
| 5007 | %s没有配置productId,请核实 | PRODUCT_ID_MISS |
| 5008 | %s没有配置feeRate,请核实 | FEE_RATE_MISS |
| 5009 | %s对应的卡不存在,请核实 | CARD_NOT_EXISTS |
| 5011 | 用户%s不存在 | USER_NOT_FOUND |
| 5012 | 订单%s不存在 | ORDER_NOT_FOUND |
| 5013 | 指定的优惠券%s不存在 | COUPON_NOT_FOUND |
| 5014 | %s当前业务不支持此类型 | CARD_TYPE_NOT_SUPPORT |
| 5015 | 此优惠券处于非可用状态 | COUPON_CAN_NOT_USED |

### 5. 借款业务错误 (8xxx, 9xxx, 11xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 8402 | 客户账户不存在 | ACCOUNT_MISS |
| 8403 | 您未通过审核，无法借钱 | AUDIT_CANT_LEND |
| 8404 | 客户不存在 | CUSTOMER_MISS |
| 8417 | 验证签名错误 | VERIFY_SIGN_ERR |
| 8427 | 借款金额超出范围，请联系客服 | OVER_SINGLE_LOAN_LIMIT |
| 8428 | 帐户不存在(%s) | ACCOUNT_NOT_EXISTS |
| 8429 | 额度不足，借款失败 | EXCEED_LIMIT |
| 8430 | %s没有绑定借记卡(还款卡) | DEBIT_CARD_NOT_BOUND |
| 8431 | 银行卡预留手机号不存在 | RESERVED_PHONE_EMPTY_ERROR |
| 8436 | (空) | OVER_SINGLE_LOAN_CASH_LIMIT |
| 8438 | 已有借款申请正在处理中，暂时不能借款。 | LEND_AUDITING_ERROR |
| 9003 | 请先选择您需要购买的保险 | INSURE_MANDATORY_SELECTED |
| 9010 | 动码验证失败 | VERIFY_VCODE_FAIL |
| 9030 | 借款金额不满足合作方要求 | LEND_AMOUNT_NOT_FOLLOW_RUlE |
| 9051 | 您的综合评分不足，暂时无法借款 | LEND_NO_CHANNEL_ERROR |
| 9052 | 大额额度正在逐步开放中，敬请期待～ | LEND_LARGE_LOAN_ERROR |
| 9053 | 您的账户存在异常，暂时无法借款。请联系在线客服处理。 | ACCOUNT_CONFUSION_ERROR |
| 9054 | 您的借款金额或分期期数不满足优惠券的使用条件，请重新提交借款申请。 | STAGE_AND_LIMIT_INVALID_FOR_COUPON_ERROR |
| 9055 | 当前情况不可用，请您稍后再试。 | HUGE_LOAN_UNSUPPORTED |
| 9056 | 路由资方有误 | POLL_ASSET_BANK_ERROR |
| 9056 | 借款提交时资方不存在，且无法路由出资方 | POLL_ASSET_BANK_ERROR_V2 |
| 9057 | 二次路由失败 | REROUTE_ASSET_BANK_ERROR |
| 9060 | 借款卡还未完成实名或未查询到借款卡%s | LEND_CARD_BIND_ERROR |
| 9061 | 路由结果错误 | ROUTER_RESULT_ERROR |
| 9062 | 锁父订单额度失败 | TRY_PARENT_ORDER_ERROR |
| 9063 | 锁父订单超时异常 | TRY_PARENT_ORDER_TIME_OUT_ERROR |
| 9064 | 当前无可用资方 | ROUTER_RESULT_NULL_ERROR |
| 9065 | 额度释放失败 | LIMIT_ROLL_BACK_ERROR |
| 9066 | 该资方已存在 | BANK_EXIST |
| 11101 | 您的借款已提交,请勿重复发起 | REPEAT_LEND_CONFIRM |
| 11102 | 借款金额不能低于最小借款金额 | MIN_LEND_AMOUNT_ERROR |

### 6. 路由相关错误 (20xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 20000 | 路由资方异常%s | LEND_ROUTE_ERROR |
| 20001 | 资方排序列表空 | BANK_SORT_NOT_EXISTS |
| 20002 | 资方额度信息为空 | BANK_ASSET_LIMIT |
| 20005 | 没有找到%s业务类型与s%期的排序 | BANK_SORT_BIZ_STAGE_NOT_EXISTS |
| 20007 | 资方额度信息返回为空 | BANK_LIMIT_NOT_EXITS |
| 20008 | 未找到客群策略支持的还款方式 | REPAY_TYPE_NOT_EXITS |
| 20009 | 未找到当前还款方式%s与期数%s的资方排序列表 | BIZ_STAGE_NOT_EXITS |
| 20010 | 未找到当前业务类型%s与期数%s与金额%s的资方排序列表 | BIZ_STAGE_AMOUNT_NOT_EXITS |
| 20012 | lendRule配置未找到该资方 %s | LEND_RULE_BANK_NOT_EXITS |
| 20016 | 用户bu策略key为空！ | GET_BU_STRATEGY_KEY_NOT_EXISTS |
| 20017 | 调用魔方获取bu用户策略key失败！ | GET_BU_MAGIC_ERROR |
| 20018 | 资方策略注入为空！ | GET_FUND_STRATEGY |
| 20019 | 熔断资方输入项获取异常 | GET_FUND_FUSE_ERROR |
| 20020 | 熔断资方输入项为空！ | GET_FUND_FUSE_EMPTY_ERROR |
| 20021 | 未找到此资方的熔断配置 | GET_FUND_FUSE_ASSET_NOT_EXISTS |
| 20022 | 准入后仅剩余一家资方 | V3_AFTER_AD_LEFT_1_ASSET_ID |
| 20022 | (轮询)准入后仅剩余一家资方 | V3_AFTER_AD_LEFT_1_ASSET_ID_PLL |
| 20023 | 头寸后仅剩余一家资方 | V3_AFTER_TC_LEFT_1_ASSET_ID |
| 20023 | 模型返回资方异常 | V3_AFTER_MD_ERROR_ASSET_ID |
| 20023 | 模型资方后列表仅剩余一家 | ASSET_SPARKING_FUND_SCORE_LEFT1 |

### 7. 匹配失败错误 (21xxx)

**说明**: 匹配失败（营销方案或者资方列表），首页弹窗文字内容：抱歉，今日放款额度已用完，请明天再试

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 21000 | 无可用期数匹配 | NO_RETAIN_STAGE_ERROR |
| 21000 | 无可用还款方式匹配 | NO_RETAIN_REPAY_ERROR |
| 21000 | 客群资金都无还款方式匹配 | NO_RETAIN_REPAY_ALL_ERROR |
| 21000 | 资金都无还款方式匹配 | NO_RETAIN_REPAY_FUND_ERROR |
| 21000 | 客群配置策略为空 | CUSTOMER_STRATEGY_NOT_EXITS |
| 21000 | 资方准入策略输入为空 | PRE_ADMISSION_EMPTY |
| 21000 | 资方准入过滤结果为空 | ADMISSION_RESULT_EMPTY |
| 21000 | 资方准入前置过滤异常 | BEFORE_ADMISSION_ERROR |
| 21000 | (轮询)资方准入过滤结果为空 | ADMISSION_RESULT_EMPTY_POLL |
| 21000 | 资方策略结果为空 | STRATEGY_RESULT_EMPTY |
| 21000 | 资方策略结果非资方 | STRATEGY_RESULT_ERROR |
| 21000 | 资方头寸实时额度信息为空 | ASSET_FILTER_LIMIT |
| 21000 | 资方头寸全部达到限额 | ASSET_FILTER_LIMIT_OUT |
| 21000 | 当前用户可用资方列表准入结果为空！ | NO_ADMISSION_BANK_EXITS |
| 21000 | 轻资产资金方为空！ | LIGHT_FUND_LIST_EMPTY |
| 21000 | 营销客群策略调用失败%s | CUSTOMER_CONFIG_FAILURE |
| 21000 | 资金配置信息为空 | FUNDS_CONFIG_INFO |
| 21000 | 轻资产业务类型%s资金配置不支持！ | LIGHT_FUND_BIZTYPE_NOT_SUPPORT |
| 21000 | 轻资产营销方案和资金撮合为空！ | LIGHT_FUND_ASSEMBLY_FUND_LIST_EMPTY |
| 21000 | 最终排序后置过滤后为空(无参)！ | POST_FINAL_SORT_LIST_EMPTY_FIRST_IN |
| 21000 | sparking资方权重为空 | ASSET_SPARKING_FUND_WEIGHT_EMPTY |
| 21000 | sparking资方模型分为空 | ASSET_SPARKING_FUND_SCORE_EMPTY |
| 21000 | 策略结果异常,获取兜底资方 | STRATEGY_RESULT_DEFAULT_ASSET |
| 21000 | 产品%s头寸实时额度信息为空 | ASSET_BIZ_TYPE_FILTER_LIMIT |

### 8. 未匹配到资方错误 (22xxx)

**说明**: 已经匹配，未路由出资方：抱歉，未能成功匹配到合适的借款产品。建议您更改借款金额、还款方式或期数，提高匹配借款产品成功率。

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 22000 | 无击中列表,不可借款！ | NO_HIT_SORT_LIST |
| 22000 | (预借款)无击中列表,不可借款！ | NO_HIT_SORT_PRE_LEND_LIST |
| 22000 | (轮询)无击中列表,不可借款！ | NO_HIT_SORT_POLL_LIST |
| 22000 | 最终排序后置过滤后为空(无参)！ | POST_FINAL_SORT_LIST_EMPTY |

### 9. 额度不足错误 (23xxx)

**说明**: 用户可用额度低，首页弹窗文字内容：本次最低借款 Z最小值，您的可用额度不足，请还款后重试

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 23000 | 可用额度不足，请还款后重试 | USER_AMOUNT_UNDER_LIMIT |

### 10. 账户异常错误 (24xxx)

**说明**: 您的账户存在异常，暂时无法借款。请联系在线客服处理

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 24000 | 您的账户存在异常，暂时无法借款。请联系在线客服处理 | CUSTOMER_USER_NO_CONFIG |

### 11. 业务参数错误 (25xxx - 29xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 25000 | lendCardId 不可为空 | LEND_CARD_ID_NULL |
| 26000 | 未发现原始订单 | REBUILD_ORDER_NOT_EXITS |
| 27000 | 根据手机号查uid与所输入uid不一致 | UID_NOT_EQUAL |
| 27001 | 未能找到对应uid | UID_NOT_FOUND |
| 27002 | 请求参数不能为空 | REQ_NOT_NULL |
| 28000 | uid，orderNo，bizSerial, cusOrderNos有一个不能为空 | LIGHT_ASSET_VALID_REQ_ERROR |
| 28001 | 传入accountType有误，请核查 | ACCOUNT_TYPE_ERROR |
| 28002 | productId不能为空 | PRODUCT_GROUP_NOT_EXIST |
| 28003 | 订单信息不存在 | BILL_INFO_NOT_EXIST |
| 28004 | product不能为空 | PRODUCT_NOT_EXIST |
| 28005 | 无对应费率 | NO_MATCH_FEE_RATE |
| 29001 | 该账户已被关闭，无法交易 | ENJOY_PAY_ACCOUNT_CLOSED_ERROR |

### 12. 业务流程错误 (30xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 30001 | 借款贷款提用异常 | LEND_WITHDRAW__ERROR |
| 30002 | 借款调开户提款异常 | LEND_SETUP_WITHDRAW_ERROR |
| 30003 | 账单日查询异常 | TNQ_Bill_Day_ERROR |
| 30004 | 调试算接口异常 | ERR_CALL_LEND_TRIAL |
| 30005 | 支付回调接口异常 | TFBPP_SYN_ERROR |
| 30006 | 产品工厂配置为空 | PRODUCT_FACTORY_CONFIG_ERROR |
| 30007 | 交易金额不符合分期上下限 | LEND_AMOUNT_NOT_MATCH_STAGE_LIMIT |
| 30009 | 在途输入项资方assetId缺失 | WE_NA_ASSET_ID_NOT_EXISTS |
| 30010 | 维纳计划在途输入项指标无任何返回 | WE_NA_METRIC_RESP_NOT_EXISTS |
| 30011 | 维纳计划conflus配置为空！ | WE_NA_METRIC_MAP_NOT_EXISTS |
| 30012 | 指标配置为空触发兜底默认，请立即检查配置 | METRIC_MAP_NOT_EXISTS |
| 30020 | 重资产不能与轻资产一起试算 | LOAN_TRIAL_ERROR |
| 30021 | 轻资产头寸为空！ | LIGHT_FUND_TC_EMPTY |
| 30021 | 轻资产头寸不足！ | LIGHT_FUND_TC_NOT_ENOUGH |
| 30022 | assetBank与assetId不匹配 | ASSET_BANK_ID_NOT_MATCH |
| 30023 | assetBank与assetId不能为空 | ASSET_BANK_EMPTY |

### 13. 系统级错误 (102014xxx - 102024xxx)

**说明**: 这些错误码遵循正则表达式 `1020\d4\d{3}`

#### 13.1 基础业务错误 (102014xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 102014000 | 无法获取到正确的accountType，请检查业务是否异常, 查询条件: %s | FETCH_ACCOUNT_TYPE_ERROR |
| 102014001 | 数据库持久化发生异常，请稍后重试 | DATABASE_PERSISTENCE_ERROR |
| 102014002 | 未能获取到指定的业务数据，请确认查询条件是否正确 「%s」, 查询条件: %s | LEND_BIZ_INFO_CAN_NOT_FETCH |
| 102014003 | 不支持获取指定的业务数据，请确认查询条件是否正确 「%s」, 查询条件: %s | LEND_BIZ_INFO_FETCH_BLOCKED |
| 102014004 | 借款订单创建操作发生异常: %s | STAGE_ORDER_TRY_ERROR |
| 102014005 | 借款资源预留操作发生异常: %s | LEND_RESOURCE_TRY_ERROR |
| 102014006 | 风控审核结果存在异常，请确认业务逻辑是否正确: %s | LOAN_AUDIT_RESULT_ERROR |
| 102014007 | 借款申请参数校验出现异常，请检查参数是否正确: %s | LEND_APPLY_COMMON_PRE_CREATE_ORDER_ERROR |
| 102014008 | 借款订单取消操作发生异常: %s | STAGE_ORDER_CANCEL_ERROR |
| 102014010 | 借款状态有误，在此业务流程中不允许借款状态为: %s，此流程状态应为: %s | LEND_STATUS_ERROR |
| 102014011 | 指定的交易记录未找到「LEND_APPLY」，查询参数: %s | LEND_APPLY_NOT_FOUND |
| 102014012 | 指定的交易记录未找到「LEND_RECORD」，查询参数: %s | LEND_RECORD_NOT_FOUND |
| 102014013 | 业务流程中指定的业务参数不匹配，期待参数: %s , 实际参数: %s | LEND_PARAM_NOT_MATCH |
| 102014014 | 业务流执行出现异常，实际参数: %s | BIZ_FLOW_EXECUTE_EXCEPTION |
| 102014015 | 指定业务流程当前不支持，无法处理: %s | LEND_TYPE_FLOW_NOT_SUPPORT |
| 102014016 | 指定的产品配置信息未能获取到: %s | PRODUCT_CONFIG_NOT_FOUND |
| 102014017 | ValueExtend初始化发生异常，请确认逻辑是否正确 | VALUE_EXTEND_INITIALISATION_ERROR |
| 102014018 | 资方的资产类型未能够成功解析 : %s | ASSET_TYPE_PARSE_ERROR |
| 102014019 | 业务流程中指定的业务参数 「%s」 格式有误，请确认逻辑是否正确 | PARAM_FORMAT_ERROR |
| 102014021 | 无法根据指定条件找到相应服务，请确认逻辑是否正确: %s | TARGET_RESOLVER_NOT_FOUND |
| 102014023 | bizType计算出现异常，请确认逻辑是否正确 | BIZ_TYPE_CALC_ERROR |
| 102014024 | bizFlow节点初始化出现异常 | BIZ_FLOW_MODULE_INIT_ERROR |

#### 13.2 RPC调用错误 (102024xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 102024009 | 资金配置中心配置有误，未能够匹配指定的资方和资产包: %s | FUND_CONFIG_ASSET_BANK_AND_ID_NOT_MATCH |
| 102024020 | 用户可用额度获取失败，请确认逻辑是否正确 | AVAILABLE_LIMIT_FETCH_ERROR |
| 102024022 | 指定的闪付交易来源当前暂不支持，无法处理: %s | FLASH_PAY_REQUEST_SOURCE_NOT_SUPPORT |
| 102024025 | 由于额度账户存在异常导致额度冻结失败 | LIMIT_ACCOUNT_TRY_EXCEPTION |
| 102024025 | 根据指定条件获取费率失败 | TARGET_FEE_RATE_NOT_FOUND |
| 102024026 | 客户账户开户失败 | OPEN_ACCOUNT_ERROR |
| 102024029 | 禁止使用轻资产资方完成放款流程 | LIGHT_ASSET_BANK_ABANDON |
| 102024030 | 路由资方校验异常 : %s | ROUTE_BANK_CHECK_EXCEPTION |
| 102024031 | 路由到已失败的重复资方 | ROUTE_BANK_REPEAT_FAILED_BANK |
| 102024033 | 银企直连打款资方不支持 | DCP_CMBC_MERCH_PAY_BANK_NOT_SUPPORT |
| 102024035 | 进行试算时发生异常 | LOAN_TRIAL_EXCEPTION |
| 102024038 | 当前优惠券无法使用: %s | COUPON_CAN_NOT_USE_WITH_REASON |
| 102024040 | 指定的用户额度账户未找到 | LIMIT_ACCOUNT_NOT_FOUND |
| 102024044 | 征信协议决策执行响应异常 | CREDIT_AGREEMENT_AUDIT_RESPONSE_EXCEPTION |
| 102024045 | 协议创建请求响应异常 | CREDIT_AGREEMENT_CREATE_RESPONSE_EXCEPTION |
| 102024046 | 借款发起时间超时 | LEND_TIME_OVER_TIME |
| 102024047 | 管制码导致的拦截 | BLOCK_CODE_BLOCKED |
| 102024048 | 借款订单状态有误 | STAGE_ORDER_STATUS_ERROR |
| 102024049 | 扩展字段指定订单忽略轮询 | EXTEND_CANNOT_POLLING |
| 102024053 | 交易满减券场景下，不可同时使用券和券后金额试算 | TRADE_FULL_MINUS_COUPON_TRIAL_ERROR |
| 102024054 | 资方路由结果为空，未路由到资方 | ROUTE_BANK_RESULT_EMPTY |
| 102024055 | 接口lendApplyConfirmed入参有误，缺少必传字段: %s | LEND_APPLY_CONFIRMED_PARAM_ERROR |

#### 13.3 息差试算错误 (102034xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 102034036 | 息差试算时发生异常 | FEE_DIFF_TRIAL_EXCEPTION |
| 102034037 | 息差试算超时 | FEE_DIFF_TRIAL_TIMEOUT_EXCEPTION |
| 102034038 | 息差结果组装发生异常 | FEE_DIFF_ASSEM_EXCEPTION |

#### 13.4 轻资产路由错误 (102046xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 102046001 | 轻资产基础资金池为空 | LIGHT_ROUTE_BASE_FUND_EMPTY |
| 102046002 | 轻资产路由准入策略结果为空 | LIGHT_ROUTE_AD_ADMISSION_RESULT_EMPTY |
| 102046002 | 轻资产路由预借款准入策略结果为空 | LIGHT_ROUTE_PRE_LOAN_AD_ADMISSION_RESULT_EMPTY |
| 102046003 | 轻资产路由排序策略结果为空 | LIGHT_ROUTE_SORT_ADMISSION_RESULT_EMPTY |
| 102021601 | 轻资产兜底路由结果为空 | LIGHT_OUT_ROUTE_EMPTY |

#### 13.5 决策相关错误 (102044xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 102044080 | 用户在借额度超限 | LEND_LIMIT_TRANSFINITE |
| 102044081 | 利率异常-超过产品限制 | PRICING_TRANSFINITE_PRODUCT_FEE_LIMIT |
| 102044081 | 决策-资方分期利率校验失败 | FUND_STAGE_FEE_LIMIT |
| 102044081 | 决策-资方挡板利率校验失败 | FUND_FEE_LIMIT |
| 102044082 | 决策-资方资金配置不支持产品或渠道 | FUND_CONFIG_NOT_SUPPORT |
| 102044083 | 订单号生成失败 | GENERATE_ORDER_NO_ERROR |
| 102044084 | 交易白名单拦截 | WHITE_LIST_BLOCKED |
| 102044085 | 决策-资方资金配置不支持权益放款 | FUND_CONFIG_NOT_SUPPORT_EQUITY |
| 102044086 | 借款提交增信异常 | LEND_SUBMIT_CREDIT_ERROR |
| 102044087 | 资金基础信息配置获取异常 | FUND_BASIC_CONFIG_ERROR |

#### 13.6 权益相关错误 (102054xxx, 102064xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 102054001 | 权益通知异常 | EQUITY_NOTICE_ERROR |
| 102054002 | 已使用权益，不可取消 | ENE_HAS_USED_EQUITY_ERROR |
| 102054003 | 订单已提交，无法再使用权益 | ENE_LEND_ORDER_CONFIRMED_ERROR |
| 102054004 | 权益参数异常 | ENE_PARAM_ERROR |
| 102054005 | 权益hold策略结果异常 | EQUITY_HOLD_DECISION_RESULT_ERROR |
| 102064001 | 权益生成失败 | EQUITY_CREATE_ERROR |

#### 13.7 限流错误 (102015xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 102015000 | 额度账户已冻结 | LIMIT_ACCOUNT_FROZEN |
| 102015001 | 创建限流序列号失败 | LIMIT_RATER_CREATE_ERROR |
| 102015002 | 您的借款正在处理中，请勿重复提交 | EXISTS_OTHER_PRECESSING_ORDER_ERROR |
| 102015003 | 授信结果存在异常，请确认业务逻辑是否正确: %s | CREDIT_AUDIT_RESULT_ERROR |
| 102015004 | 内部头寸输入项获取异常 | GET_TC_VALUE_ERROR |

#### 13.8 断直连相关错误

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 102014084 | 资信策略结果查询错误 | CREDIT_SPARKLING_RESULT_QUERY_ERROR |

### 14. 轻资产相关错误 (50xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 50000 | 轻资产策略为空 | LIGHT_SPARKLING_STRATEGY_EMPTY |
| 50001 | 轻资产路由返回资方信息为空 | LIGHT_LEND_ROUTE_FUND_EMPTY |
| 50002 | 轻资产路由返回不可借款 | LIGHT_LEND_ROUTE_NOT_ALLOW_LEND |

### 15. 额度相关错误 (900xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 900005 | 用户可用额度小于最小借款额且有非API_ASSET再借订单 | USER_AVAILABLE_LESS_THAN_MIN_LOAN_AMOUNT |
| 900006 | 用户可用额度小于最小借款额 | USER_AVAILABLE_LESS_MIN_AMOUNT_NO_LENDING_ORDERS |
| 900009 | 借款金额超出路由撮合范围 | LEND_AMOUNT_OUT_OF_RANGE_ERROR |
| 900010 | 额度不足，提交借款失败，当前额度:%s | LEND_SUBMIT_AMOUNT_OUT_OF_RANGE_ERROR |
| 900011 | 资方重路由次数超出上限 | LEND_RE_SELECT_BANK_OVER_COUNT |
| 102014087 | 借款金额大于可用额度小于等于对客额度 | LEND_AMOUNT_GREATER_THAN_USER_AVAILABLE_LESS_MIN_CUSTOMER |
| 102014088 | 已有权益hold订单 | EQUITY_HOLD_HAVE_ERROR |

### 16. 预借款相关错误 (9xxx)

| 错误码 | 错误信息 | 说明 |
|-------|---------|------|
| 9005 | 未查询到预借款信息 | PRE_LOAN_ORDER_NO_EMPTY |
| 9523 | 卡片未实名 | PRE_LOAN_CARD_UNREAL_NAME_ERROR |
| 9563 | 预借款审核被拒，放款流程终止 | PRE_LOAN_DENIED_ERROR |
| 9564 | 预借款审核未通过，放款流程终止 | PRE_LOAN_NOT_ACCEPTED_ERROR |
| 9565 | 预借款系统异常，放款流程终止 | PRE_LOAN_SYSTEM_ERROR |
| 9566 | 预借款放款流程卡已经解绑，放款流程终止 | PRE_LOAN_CARD_UNBIND_ERROR |
| 9567 | 预借款审核时效过长，超出缓存时间 | PRE_LOAN_CARD_EXPIRE_EXTEND_CACHE_ERROR |
| 9568 | 参数错误，请修改参数后重试 | PRE_LOAN_AUDIT_EXPIRE_JOB_PARAM_ERROR |
| 9569 | 当前浮动利率为空 | VARIABLE_INTEREST_RATE_WITH_NULL |
| 102016079 | 卡片未实名 | USER_UNREAL_NAME_ERROR |

## 错误码使用说明

### 1. 错误码格式

错误码实现了 `IErrorRepCode` 接口,包含:
- `code`: 错误码(整型)
- `msg`: 错误信息(字符串,可包含占位符)

### 2. 错误信息格式化

部分错误信息支持占位符 `%s`,使用时需要通过 `String.format()` 进行格式化:

```java
throw new CjjClientException(ErrorRspCode.USER_NOT_FOUND, userId);
// 实际错误信息: "用户12345不存在"
```

### 3. 特殊错误码分组

- **102014xxx**: 基础业务异常,必须匹配正则 `1020\d4\d{3}`
- **21000**: 匹配失败相关的多种情况共用同一错误码
- **22000**: 未路由到资方的多种情况共用同一错误码

### 4. 错误处理建议

1. **用户友好提示**: 对于面向用户的错误,使用清晰易懂的中文提示
2. **开发调试信息**: 对于系统内部错误,包含详细的参数和上下文信息
3. **错误码分类**: 通过错误码范围快速定位问题类型
4. **日志记录**: 关键错误应配合日志记录,便于问题追踪

### 5. 弃用标记

部分错误码可能已弃用但保留兼容性,使用时需注意版本说明。
