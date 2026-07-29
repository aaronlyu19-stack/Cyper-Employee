package cn.caijiajia.lendengine.common.constant;


import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.tradecommon.tradebase.inf.IErrorRepCode;

/**
 * @Auther: houjun
 * @Date: 2018/5/16 19:44
 * @Description:
 */
public enum ErrorRspCode implements IErrorRepCode {

    /**
     * ErrorRspCode
     */
    COMMON_ERROR_CODE(1001, "公共错误未识别异常原因"),
    COMMON_ERROR_CODE_WITHOUT_DESC(1002, "无异常描述"),
    PARAM_ERROR(1003, "参数异常"),

    INNER_ERROR(2001, "内部错误"),
    REQUEST_ERROR(GlobalErrorResponseConstants.REQUEST_ERROR_CODE,
            GlobalErrorResponseConstants.REQUEST_ERROR_MESSAGE + ":%s"),
    UN_SUPPORT(2002, "不支持的功能或方法"),
    RPC_CALL_ERROR(2003, "RPC调用失败"),
    UN_SUPPORT_BIZ_TYPE(2004, "不支持的的业务类型：%s"),

    COMMON_ERROR(2005, "当前情况不可用，请您稍后再试。"),
    SEQUENCE_ERROR(2006, "获取序列号服务异常"),
    SEQUENCE_ORDER_ERROR(2007, "创建orderNo序列号异常"),
    SEQUENCE_CUS_ORDER_NO_ERROR(2008, "创建cusOrderNo序列号异常"),

    ENTITY_NOT_FOUND(4001, "指定的数据库实体不存在, 参数：%s"),

    JOB_INTERRUPTED(4002, "线程中断"),

    ILLEGAL_STATUS_UPDATE(4003, "实体%s 状态变更错误,原状态:%s 目标状态:%s"),

    ORDER_LOSE_EFFICACY(4004, "数据表订单信息变更失效, 参数：%s"),

    ORDER_CAN_NOT_UPDATE(4004, "数据表订单信息无法变更"),

    APPLY_ENTITY_NOT_FOUND(4005, "LendApply实体不存在,uid:%s,source:%s,lendType:s%,bizType:%s"),

    ILLEGAL_VERSION_UPDATE(4006, "实体%s 版本号与预期不符"),

    INSURE_MANDATORY_SELECTED(9003, "请先选择您需要购买的保险"),

    ID_UN_VALID(5001, "身份信息已失效"),
    USER_BLOCKED(5002, "综合评分不足，无法借款"),

    USER_CARD_NOT_EQUALS(5003, "卡号与用户不匹配,cardId:%s , uid:%s"),

    STATUS_NOT_SUPPORT_OPERATE(5004, "实体：%s当前状态:%s不允许此操作：%s"),
    LEND_CARD_NOT_BOUND(5005, "%s没有绑定借款卡"),
    CORPORATE_CARD_NOT_BOUND(5005, "%s没有绑定对公借款卡"),
    ERROR_TT_NO_CREDIT(5006, "非常抱歉，由于资金方限制，您当前暂不能进行借款"),
    PRODUCT_ID_MISS(5007, "%s没有配置productId,请核实"),
    FEE_RATE_MISS(5008, "%s没有配置feeRate,请核实"),
    CARD_NOT_EXISTS(5009, "%s对应的卡不存在,请核实"),
    VERIFY_VCODE_FAIL(9010,"动码验证失败"),
    USER_NOT_FOUND(5011, "用户%s不存在"),
    ORDER_NOT_FOUND(5012, "订单%s不存在"),
    COUPON_NOT_FOUND(5013, "指定的优惠券%s不存在"),
    CARD_TYPE_NOT_SUPPORT(5014, "%s当前业务不支持此类型"),
    COUPON_CAN_NOT_USED(5015, "此优惠券处于非可用状态"),

    REPEAT_LEND_CONFIRM(11101, "您的借款已提交,请勿重复发起"),
    MIN_LEND_AMOUNT_ERROR(11102, "借款金额不能低于最小借款金额"),
    /***********************************/
    OVER_SINGLE_LOAN_LIMIT(8427, "借款金额超出范围，请联系客服"),
    OVER_SINGLE_LOAN_CASH_LIMIT(8436, ""),
    LEND_AMOUNT_NOT_FOLLOW_RUlE(9030, "借款金额不满足合作方要求"),
    AUDIT_CANT_LEND(8403, "您未通过审核，无法借钱"),
    ACCOUNT_NOT_EXISTS(8428, "帐户不存在(%s)"),
    EXCEED_LIMIT(8429, "额度不足，借款失败"),
    DEBIT_CARD_NOT_BOUND(8430, "%s没有绑定借记卡(还款卡)"),

    RESERVED_PHONE_EMPTY_ERROR(8431, "银行卡预留手机号不存在"),
    VERIFY_SIGN_ERR(8417, "验证签名错误"),
    ACCOUNT_MISS(8402, "客户账户不存在"),
    CUSTOMER_MISS(8404, "客户不存在"),
    LEND_AUDITING_ERROR(8438, "已有借款申请正在处理中，暂时不能借款。"),
    LEND_NO_CHANNEL_ERROR(9051,"您的综合评分不足，暂时无法借款"),
    LEND_LARGE_LOAN_ERROR(9052,"大额额度正在逐步开放中，敬请期待～"),
    ACCOUNT_CONFUSION_ERROR(9053, "您的账户存在异常，暂时无法借款。请联系在线客服处理。"),
    STAGE_AND_LIMIT_INVALID_FOR_COUPON_ERROR(9054, "您的借款金额或分期期数不满足优惠券的使用条件，请重新提交借款申请。"),
    HUGE_LOAN_UNSUPPORTED(9055, "当前情况不可用，请您稍后再试。"),
    POLL_ASSET_BANK_ERROR(9056, "路由资方有误"),
    POLL_ASSET_BANK_ERROR_V2(9056, "借款提交时资方不存在，且无法路由出资方"),
    REROUTE_ASSET_BANK_ERROR(9057, "二次路由失败"),
    LEND_CARD_BIND_ERROR(9060, "借款卡还未完成实名或未查询到借款卡%s"),
    ROUTER_RESULT_ERROR(9061, "路由结果错误"),
    TRY_PARENT_ORDER_ERROR(9062, "锁父订单额度失败"),
    TRY_PARENT_ORDER_TIME_OUT_ERROR(9063, "锁父订单超时异常"),
    ROUTER_RESULT_NULL_ERROR(9064, "当前无可用资方"),
    LIMIT_ROLL_BACK_ERROR(9065, "额度释放失败"),
    BANK_EXIST(9066, "该资方已存在"),

    PARAMS_LACK(9067, "参数缺失"),


    LEND_ROUTE_ERROR(20000, "路由资方异常%s"),
    BANK_SORT_NOT_EXISTS(20001, "资方排序列表空"),
    BANK_ASSET_LIMIT(20002, "资方额度信息为空"),


    BANK_SORT_BIZ_STAGE_NOT_EXISTS(20005, "没有找到%s业务类型与s%期的排序"),
    BANK_LIMIT_NOT_EXITS(20007, "资方额度信息返回为空"),


    REPAY_TYPE_NOT_EXITS(20008, "未找到客群策略支持的还款方式"),
    BIZ_STAGE_NOT_EXITS(20009,"未找到当前还款方式%s与期数%s的资方排序列表"),
    BIZ_STAGE_AMOUNT_NOT_EXITS(20010, "未找到当前业务类型%s与期数%s与金额%s的资方排序列表"),
    LEND_RULE_BANK_NOT_EXITS(20012, "lendRule配置未找到该资方 %s"),


    GET_BU_STRATEGY_KEY_NOT_EXISTS(20016, "用户bu策略key为空！"),
    GET_BU_MAGIC_ERROR(20017, "调用魔方获取bu用户策略key失败！"),
    GET_FUND_STRATEGY(20018, "资方策略注入为空！"),
    GET_FUND_FUSE_ERROR(20019, "熔断资方输入项获取异常"),
    GET_FUND_FUSE_EMPTY_ERROR(20020, "熔断资方输入项为空！"),
    GET_FUND_FUSE_ASSET_NOT_EXISTS(20021, "未找到此资方的熔断配置"),


    V3_AFTER_AD_LEFT_1_ASSET_ID(20022,"准入后仅剩余一家资方"),
    V3_AFTER_AD_LEFT_1_ASSET_ID_PLL(20022,"(轮询)准入后仅剩余一家资方"),
    V3_AFTER_TC_LEFT_1_ASSET_ID(20023,"头寸后仅剩余一家资方"),
    V3_AFTER_MD_ERROR_ASSET_ID(20023,"模型返回资方异常"),
    ASSET_SPARKING_FUND_SCORE_LEFT1(20023, "模型资方后列表仅剩余一家"),


    //匹配失败（营销方案或者资方列表），【首页弹窗】文字内容：抱歉，今日放款额度已用完，请明天再试
    NO_RETAIN_STAGE_ERROR(21000, "无可用期数匹配"),
    NO_RETAIN_REPAY_ERROR(21000, "无可用还款方式匹配"),
    NO_RETAIN_REPAY_ALL_ERROR(21000, "客群资金都无还款方式匹配"),
    NO_RETAIN_REPAY_FUND_ERROR(21000, "资金都无还款方式匹配"),
    CUSTOMER_STRATEGY_NOT_EXITS(21000, "客群配置策略为空"),
    PRE_ADMISSION_EMPTY(21000, "资方准入策略输入为空"),
    ADMISSION_RESULT_EMPTY(21000, "资方准入过滤结果为空"),
    BEFORE_ADMISSION_ERROR(21000, "资方准入前置过滤异常"),
    ADMISSION_RESULT_EMPTY_POLL(21000, "(轮询)资方准入过滤结果为空"),
    STRATEGY_RESULT_EMPTY(21000, "资方策略结果为空"),
    STRATEGY_RESULT_ERROR(21000, "资方策略结果非资方"),
    ASSET_FILTER_LIMIT(21000, "资方头寸实时额度信息为空"),
    ASSET_FILTER_LIMIT_OUT(21000, "资方头寸全部达到限额"),
    NO_ADMISSION_BANK_EXITS(21000, "当前用户可用资方列表准入结果为空！"),
    LIGHT_FUND_LIST_EMPTY(21000, "轻资产资金方为空！"),
    CUSTOMER_CONFIG_FAILURE(21000, "营销客群策略调用失败%s"),
    FUNDS_CONFIG_INFO(21000, "资金配置信息为空"),
    LIGHT_FUND_BIZTYPE_NOT_SUPPORT(21000,"轻资产业务类型%s资金配置不支持！"),
    LIGHT_FUND_ASSEMBLY_FUND_LIST_EMPTY(21000,"轻资产营销方案和资金撮合为空！"),
    POST_FINAL_SORT_LIST_EMPTY_FIRST_IN(21000,"最终排序后置过滤后为空(无参)！"),
    ASSET_SPARKING_FUND_WEIGHT_EMPTY(21000, "sparking资方权重为空"),
    ASSET_SPARKING_FUND_SCORE_EMPTY(21000, "sparking资方模型分为空"),
    STRATEGY_RESULT_DEFAULT_ASSET(21000, "策略结果异常,获取兜底资方"),
    // 重资产路由错误：start with 102021
    LIGHT_OUT_ROUTE_EMPTY(102021601, "轻资产兜底路由结果为空"),

    ASSET_BIZ_TYPE_FILTER_LIMIT(21000, "产品%s头寸实时额度信息为空"),
    //已经匹配，未路由出资方：抱歉，未能成功匹配到合适的借款产品。建议您更改借款金额、还款方式或期数，提高匹配借款产品成功率。
    NO_HIT_SORT_LIST(22000,"无击中列表,不可借款！"),
    NO_HIT_SORT_PRE_LEND_LIST(22000,"(预借款)无击中列表,不可借款！"),
    NO_HIT_SORT_POLL_LIST(22000,"(轮询)无击中列表,不可借款！"),
    POST_FINAL_SORT_LIST_EMPTY(22000,"最终排序后置过滤后为空(无参)！"),
    //用户可用额度低，【首页弹窗】文字内容：本次最低借款 Z最小值，您的可用额度不足，请还款后重试
    USER_AMOUNT_UNDER_LIMIT(23000,"可用额度不足，请还款后重试"),
    //您的账户存在异常，暂时无法借款。请联系在线客服处理
    CUSTOMER_USER_NO_CONFIG(24000,"您的账户存在异常，暂时无法借款。请联系在线客服处理"),

    LEND_CARD_ID_NULL(25000,"lendCardId 不可为空"),
    REBUILD_ORDER_NOT_EXITS(26000, "未发现原始订单"),
    UID_NOT_EQUAL(27000, "根据手机号查uid与所输入uid不一致"),
    UID_NOT_FOUND(27001, "未能找到对应uid"),
    REQ_NOT_NULL(27002, "请求参数不能为空"),
    LIGHT_ASSET_VALID_REQ_ERROR(28000, "uid，orderNo，bizSerial, cusOrderNos有一个不能为空"),
    ACCOUNT_TYPE_ERROR(28001, "传入accountType有误，请核查"),
    ENJOY_PAY_ACCOUNT_CLOSED_ERROR(29001, "该账户已被关闭，无法交易"),

    PRODUCT_GROUP_NOT_EXIST(28002, "productId不能为空"),
    BILL_INFO_NOT_EXIST(28003, "订单信息不存在"),
    PRODUCT_NOT_EXIST(28004, "product不能为空"),
    NO_MATCH_FEE_RATE(28005, "无对应费率"),

    LEND_WITHDRAW__ERROR(30001, "借款贷款提用异常"),
    LEND_SETUP_WITHDRAW_ERROR(30002, "借款调开户提款异常"),
    TNQ_Bill_Day_ERROR(30003, "账单日查询异常"),
    ERR_CALL_LEND_TRIAL(30004, "调试算接口异常"),
    TFBPP_SYN_ERROR(30005,"支付回调接口异常"),
    PRODUCT_FACTORY_CONFIG_ERROR(30006,"产品工厂配置为空"),
    LEND_AMOUNT_NOT_MATCH_STAGE_LIMIT(30007,"交易金额不符合分期上下限"),


    WE_NA_ASSET_ID_NOT_EXISTS(30009, "在途输入项资方assetId缺失"),
    WE_NA_METRIC_RESP_NOT_EXISTS(30010, "维纳计划在途输入项指标无任何返回"),
    WE_NA_METRIC_MAP_NOT_EXISTS(30011, "维纳计划conflus配置为空！"),
    METRIC_MAP_NOT_EXISTS(30012, "指标配置为空触发兜底默认，请立即检查配置"),

    LOAN_TRIAL_ERROR(30020, "重资产不能与轻资产一起试算"),
    LIGHT_FUND_TC_EMPTY(30021, "轻资产头寸为空！"),
    LIGHT_FUND_TC_NOT_ENOUGH(30021, "轻资产头寸不足！"),
    ASSET_BANK_ID_NOT_MATCH(30022, "assetBank与assetId不匹配"),
    ASSET_BANK_EMPTY(30023, "assetBank与assetId不能为空"),

    /**
     * 以下错误码块所列出的错误码，必须均可使用该正则表达式匹配：
     * {@code 1020\d4\d{3}}
     */
    FETCH_ACCOUNT_TYPE_ERROR(102014000, "无法获取到正确的accountType，请检查业务是否异常, 查询条件: %s"),
    DATABASE_PERSISTENCE_ERROR(102014001, "数据库持久化发生异常，请稍后重试"),
    LEND_BIZ_INFO_CAN_NOT_FETCH(102014002, "未能获取到指定的业务数据，请确认查询条件是否正确 「%s」, 查询条件: %s"),
    LEND_BIZ_INFO_FETCH_BLOCKED(102014003, "不支持获取指定的业务数据，请确认查询条件是否正确 「%s」, 查询条件: %s"),
    STAGE_ORDER_TRY_ERROR(102014004, "借款订单创建操作发生异常: %s"),
    LEND_RESOURCE_TRY_ERROR(102014005, "借款资源预留操作发生异常: %s"),
    LOAN_AUDIT_RESULT_ERROR(102014006, "风控审核结果存在异常，请确认业务逻辑是否正确: %s"),
    LEND_APPLY_COMMON_PRE_CREATE_ORDER_ERROR(102014007, "借款申请参数校验出现异常，请检查参数是否正确: %s"),
    STAGE_ORDER_CANCEL_ERROR(102014008, "借款订单取消操作发生异常: %s"),
    FUND_CONFIG_ASSET_BANK_AND_ID_NOT_MATCH(102024009, "资金配置中心配置有误，未能够匹配指定的资方和资产包: %s"),
    LEND_STATUS_ERROR(102014010, "借款状态有误，在此业务流程中不允许借款状态为: %s，此流程状态应为: %s"),
    LEND_APPLY_NOT_FOUND(102014011, "指定的交易记录未找到「LEND_APPLY」，查询参数: %s"),
    LEND_RECORD_NOT_FOUND(102014012, "指定的交易记录未找到「LEND_RECORD」，查询参数: %s"),
    LEND_PARAM_NOT_MATCH(102014013, "业务流程中指定的业务参数不匹配，期待参数: %s , 实际参数: %s"),
    BIZ_FLOW_EXECUTE_EXCEPTION(102014014, "业务流执行出现异常，实际参数: %s"),
    BIZ_FLOW_CALL_BACK_EXCEPTION(102014014, "业务流重新拉起异常"),
    LEND_TYPE_FLOW_NOT_SUPPORT(102014015, "指定业务流程当前不支持，无法处理: %s"),
    PRODUCT_CONFIG_NOT_FOUND(102014016, "指定的产品配置信息未能获取到: %s"),
    VALUE_EXTEND_INITIALISATION_ERROR(102014017, "ValueExtend初始化发生异常，请确认逻辑是否正确"),
    ASSET_TYPE_PARSE_ERROR(102014018, "资方的资产类型未能够成功解析 : %s"),
    PARAM_FORMAT_ERROR(102014019, "业务流程中指定的业务参数 「%s」 格式有误，请确认逻辑是否正确"),
    AVAILABLE_LIMIT_FETCH_ERROR(102024020, "用户可用额度获取失败，请确认逻辑是否正确"),
    TARGET_RESOLVER_NOT_FOUND(102014021, "无法根据指定条件找到相应服务，请确认逻辑是否正确: %s"),
    FLASH_PAY_REQUEST_SOURCE_NOT_SUPPORT(102024022, "指定的闪付交易来源当前暂不支持，无法处理: %s"),
    BIZ_TYPE_CALC_ERROR(102014023, "bizType计算出现异常，请确认逻辑是否正确"),
    BIZ_FLOW_MODULE_INIT_ERROR(102014024, "bizFlow节点初始化出现异常"),
    LIMIT_ACCOUNT_TRY_EXCEPTION(102024025, "由于额度账户存在异常导致额度冻结失败"),
    TARGET_FEE_RATE_NOT_FOUND(102024025, "根据指定条件获取费率失败"),
    OPEN_ACCOUNT_ERROR(102024026, "客户账户开户失败"),
    FLASH_PAY_BX_CALLBACK_RESOLVED_FAILED(102014027, "闪付交易回调结果处理失败，待重试"),
    CONVERT_TO_PRODUCT_CD_ERROR(102014028, "根据指定参数无法转换到productCd"),
    LIGHT_ASSET_BANK_ABANDON(102024029, "禁止使用轻资产资方完成放款流程"),
    ROUTE_BANK_CHECK_EXCEPTION(102024030, "路由资方校验异常 : %s"),
    ROUTE_BANK_REPEAT_FAILED_BANK(102024031, "路由到已失败的重复资方"),
    LEND_ENTRANCE_PARAM_NOT_SUPPORT(102014032, "接口入参中指定参数当前暂不支持，请确认逻辑是否正确, 参数: %s"),
    DCP_CMBC_MERCH_PAY_BANK_NOT_SUPPORT(102024033, "银企直连打款资方不支持"),
    STAGE_PLAN_CAN_NOT_FETCH(102014034, "无法根据指定条件找到匹配的分期"),
    LOAN_TRIAL_EXCEPTION(102024035, "进行试算时发生异常"),

    FEE_DIFF_TRIAL_EXCEPTION(102034036, "息差试算时发生异常"),

    FEE_DIFF_TRIAL_TIMEOUT_EXCEPTION(102034037, "息差试算超时"),

    FEE_DIFF_ASSEM_EXCEPTION(102034038, "息差结果组装发生异常"),
    ENUM_CONVERT_EXCEPTION(102014036, "指定的枚举值 「%s」 转换发生异常, 参数: %s"),
    TARGET_BEAN_LOAD_ERROR(102014037, "指定的bean 「%s」 未能完成加载"),
    COUPON_CAN_NOT_USE_WITH_REASON(102024038, "当前优惠券无法使用: %s"),
    PARAM_RESOLVER_DEFINITION_DUPLICATE(102014039, "重复定义指定参数处理器"),
    LIMIT_ACCOUNT_NOT_FOUND(102024040, "指定的用户额度账户未找到"),
    DATABASE_DML_NO_EFFECT(102014041, "数据库DML操作失败，无影响的行: %s"),
    DATABASE_WHERE_NOT_FOUND(102014042, "数据库SQL执行时，无有效的筛选条件: %s"),
    DATABASE_ILLEGAL_OPERATION(102014043, "数据库非法操作，请检查代码逻辑: %s"),
    CREDIT_AGREEMENT_AUDIT_RESPONSE_EXCEPTION(102024044, "征信协议决策执行响应异常"),
    CREDIT_AGREEMENT_CREATE_RESPONSE_EXCEPTION(102024045, "协议创建请求响应异常"),
    LEND_TIME_OVER_TIME(102024046, "借款发起时间超时"),
    BLOCK_CODE_BLOCKED(102024047, "管制码导致的拦截"),
    STAGE_ORDER_STATUS_ERROR(102024048, "借款订单状态有误"),
    EXTEND_CANNOT_POLLING(102024049, "扩展字段指定订单忽略轮询"),
    DATABASE_DUPLICATE_KEY_EXCEPTION(102014050, "插入指定数据表「%s」时发生重复key异常"),
    CARD_NOT_FOUND(102014051, "业务流程中必须存在指定的卡信息「%s」"),
    FETCH_TEMPLATE_CODE_LIST_EXCEPTION(102014052, "获取协议生成模板发生异常"),
    TRADE_FULL_MINUS_COUPON_TRIAL_ERROR(102024053, "交易满减券场景下，不可同时使用券和券后金额试算"),
    ROUTE_BANK_RESULT_EMPTY(102024054, "资方路由结果为空，未路由到资方"),
    LEND_APPLY_CONFIRMED_PARAM_ERROR(102024055, "接口lendApplyConfirmed入参有误，缺少必传字段: %s"),
    FLASH_PAY_BX_CALLBACK_REQ_ERROR(102014056, "闪付交易回调入参有误，请确认业务是否正确"),
    QUERY_RECORD_COUNT_TOO_MUCH(102014057, "单次检索出的数据条数过多，请注意性能问题"),
    QUERY_RECORD_COUNT_NOT_MATCH(102014058, "计算出的数据条数与业务不匹配，逻辑存在问题 , %s"),
    LEND_CARD_ID_WITH_PRE(102014059, "借款卡未实名，请确认 , %s"),
    REPAY_CARD_ID_WITH_PRE(102014060, "还款卡未实名，请确认 , %s"),
    VERIFY_VCODE_NOT_SUPPORTED(102014061, "当前业务流程不支持验证动码，请切换流程"),
    DOCKING_LEND_FAILURE_NOT_SUPPORTED(102014062, "当前业务流程不支持放款失败"),
    QUERY_PRICING_RESULT_ISNULL(102014063, "查询用户定价列表为空(%s)"),
    LEND_ROUTE_ENTRANCE_ARRANGE_BUG(102014064, "丘比特路由入口处参数处理逻辑缺陷，请尽快修复"),
    ENTRY_DEPRECATED(102014065, "进入已废弃的业务流程「 %s 」"),
    NETWORK_PROXY_CODE_EXCEPTION(102014067, "网络代理编码获取业务流程代码有误"),
    GENERAL_STRATEGY_SP_KEY_NOT_FOUND(102014068, "通用业务决策规则key未能找到"),
    REPAY_TYPE_NOT_SUPPORT(102014069, "指定资方不支持提交的还款方式"),
    LOAN_AUDIT_SUBMIT_EXCEPTION(102014070, "贷中风控审核提交异常，正在重试中"),
    NOTIFY_DOCKING_ORDER_INFO_EXCEPTION(102014071, "订单信息通知docking接口调用出现异常"),
    PARSE_ORDER_INFO_EXCEPTION(102014072, "从loancore查询的订单信息解析时异常"),
    PROPERTY_VALIDATE_BLOCK(102014073, "通用字段校验结果未通过"),
    RPC_COMMON_EXCEPTION(102014074, "接口调用发生异常"),
    CUSTOMER_STARTEGY_PARSE_ERROR(102014075, "借款营销方案结果解析发生异常"),
    DEFAULT_USER_PLAN_BULID_ERROR(102014076, "默认借款方案异步执行丘比特路由，默认借款方案构建失败"),
    LEND_SUBMIT_CHECK_BY_PRODUCT_ERROR(102014077, "lendSubmit根据产品工厂校验未通过"),
    RISK_BIZ_BLOCK_ASYNC_RESULT_EMPTY(102014078, "风险阻断异步接口「lendSubmit」响应结果为空，已处理为默认值"),
    BANK_BIZ_BLOCK_ASYNC_RESULT_EMPTY(102014079, "资方阻断异步接口「lendSubmit」响应结果为空，已处理为默认值"),
    USER_UNREAL_NAME_ERROR(102016079,"卡片未实名"),

    LEND_LIMIT_TRANSFINITE(102044080, "用户在借额度超限"),
    PRICING_TRANSFINITE_PRODUCT_FEE_LIMIT(102044081, "利率异常-超过产品限制"),
    FUND_STAGE_FEE_LIMIT(102044081, "决策-资方分期利率校验失败"),
    FUND_FEE_LIMIT(102044081, "决策-资方挡板利率校验失败"),
    FUND_CONFIG_NOT_SUPPORT(102044082, "决策-资方资金配置不支持产品或渠道"),

    GENERATE_ORDER_NO_ERROR(102044083, "订单号生成失败"),
    WHITE_LIST_BLOCKED(102044084,"交易白名单拦截"),
    FUND_CONFIG_NOT_SUPPORT_EQUITY(102044085, "决策-资方资金配置不支持权益放款"),
    FUND_CONFIG_CUSTOMER_RATE_CAP_EMPTY(102044088, "决策-资方资金配置对客利率缺失"),
    FUND_CONFIG_CUSTOMER_RATE_CAP_ERROR(102044089, "决策-资方资金配置对客利率小于券后利率"),

    LEND_SUBMIT_CREDIT_ERROR(102044086,"借款提交增信异常"),

    FUND_BASIC_CONFIG_ERROR(102044087,"资金基础信息配置获取异常"),

    // 断直连相关错误码
    CREDIT_SPARKLING_RESULT_QUERY_ERROR(102014084, "资信策略结果查询错误"),

    //start:102015
    LIMIT_ACCOUNT_FROZEN(102015000, "额度账户已冻结"),
    LIMIT_RATER_CREATE_ERROR(102015001, "创建限流序列号失败"),
    EXISTS_OTHER_PRECESSING_ORDER_ERROR(102015002, "您的借款正在处理中，请勿重复提交"),
    CREDIT_AUDIT_RESULT_ERROR(102015003, "授信结果存在异常，请确认业务逻辑是否正确: %s"),
    GET_TC_VALUE_ERROR(102015004, "内部头寸输入项获取异常"),



    LIGHT_SPARKLING_STRATEGY_EMPTY(50000, "轻资产策略为空"),
    LIGHT_LEND_ROUTE_FUND_EMPTY(50001, "轻资产路由返回资方信息为空"),
    LIGHT_LEND_ROUTE_NOT_ALLOW_LEND(50002, "轻资产路由返回不可借款"),

    LIGHT_ROUTE_BASE_FUND_EMPTY(102046001, "轻资产基础资金池为空"),
    LIGHT_ROUTE_AD_ADMISSION_RESULT_EMPTY(102046002, "轻资产路由准入策略结果为空"),
    LIGHT_ROUTE_ASSET_CREDIT_FEATURE_RESULT_EMPTY(102047001, "轻资产路由资方授信特征为空"),
    LIGHT_ROUTE_PRE_LOAN_AD_ADMISSION_RESULT_EMPTY(102046002, "轻资产路由预借款准入策略结果为空"),
    LIGHT_ROUTE_SORT_ADMISSION_RESULT_EMPTY(102046003, "轻资产路由排序策略结果为空"),
    USER_AVAILABLE_LESS_THAN_MIN_LOAN_AMOUNT(900005, "用户可用额度小于最小借款额且有非API_ASSET再借订单"),
    USER_AVAILABLE_LESS_MIN_AMOUNT_NO_LENDING_ORDERS(900006, "用户可用额度小于最小借款额"),
    LEND_AMOUNT_GREATER_THAN_USER_AVAILABLE_LESS_MIN_CUSTOMER(102014087, "借款金额大于可用额度小于等于对客额度"),
    EQUITY_HOLD_HAVE_ERROR(102014088, "已有权益hold订单"),

    // 权益通知接口异常 102054d{3}
    EQUITY_NOTICE_ERROR(102054001, "权益通知异常"),
    ENE_HAS_USED_EQUITY_ERROR(102054002, "已使用权益，不可取消"),
    ENE_LEND_ORDER_CONFIRMED_ERROR(102054003, "订单已提交，无法再使用权益"),
    ENE_PARAM_ERROR(102054004, "权益参数异常"),
    EQUITY_HOLD_DECISION_RESULT_ERROR(102054005, "权益hold策略结果异常"),

    // 权益相关错误码 102064d{3}
    EQUITY_CREATE_ERROR(102064001, "权益生成失败"),

    ILLEGAL_CONFIG_ERROR(4008, "配置参数%s 为空"),
    LEND_AMOUNT_OUT_OF_RANGE_ERROR(900009, "借款金额超出路由撮合范围"),
    LEND_SUBMIT_AMOUNT_OUT_OF_RANGE_ERROR(900010, "额度不足，提交借款失败，当前额度:%s"),

    LEND_RE_SELECT_BANK_OVER_COUNT(900011, "资方重路由次数超出上限"),


    PRE_LOAN_ORDER_NO_EMPTY(9005, "未查询到预借款信息"),
    PRE_LOAN_DENIED_ERROR(9563, "预借款审核被拒，放款流程终止"),
    PRE_LOAN_NOT_ACCEPTED_ERROR(9564, "预借款审核未通过，放款流程终止"),
    PRE_LOAN_SYSTEM_ERROR(9565, "预借款系统异常，放款流程终止"),
    PRE_LOAN_CARD_UNBIND_ERROR(9566, "预借款放款流程卡已经解绑，放款流程终止"),
    PRE_LOAN_CARD_EXPIRE_EXTEND_CACHE_ERROR(9567, "预借款审核时效过长，超出缓存时间"),
    PRE_LOAN_AUDIT_EXPIRE_JOB_PARAM_ERROR(9568, "参数错误，请修改参数后重试"),
    PRE_LOAN_CARD_UNREAL_NAME_ERROR(9523,"卡片未实名"),
    VARIABLE_INTEREST_RATE_WITH_NULL(9569,"当前浮动利率为空")

    ;


    private final int code;
    private final String msg;

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMsg() {
        return msg;
    }

    ErrorRspCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
