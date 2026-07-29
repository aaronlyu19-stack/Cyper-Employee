package cn.caijiajia.payment.common.constant.inner.error;

import cn.caijiajia.tradecommon.tradebase.inf.IErrorRepCode;

/**
 * @author houjun
 * @date 2018/5/16 19:44
 */
public enum ErrorRspCodeEnum implements IErrorRepCode {
    /**
     * ErrorRspCode
     */
    SERVICE_CONFPLUS_PARAMETER_NOT_ONE_ITEM_ERROR(20000, "confplus保存的配置项不是一个"),
    TRADE_SUBMIT_DUPLICATE(20001, "交易正在处理中，请勿重复提交"),
    INNER_ERROR_FOR_CONFIG(20002, "代码逻辑有误，可能是因为错误的配置，请检查"),
    THIRD_PARTY_CHANNEL_NOT_FOUND(20003, "未找到可用的扣款渠道"),
    ILLEGAL_DUPLICATE_KEY(20004, "主键冲突,%s"),
    ENTERPRISE_NOT_EXIST(20005, "该用户没有p_e(机构)"),
    STATUS_NOT_FOUND(20006, "指定的交易状态未找到"),
    TRANSFORM_STRING_TO_ENUM_ERROR(20007, "字符串未能转化为指定的枚举值"),
    PAY_CHANNEL_BASE_URL_CONFIG_NOT_FOUND(20008, "支付渠道基本URL配置未找到"),
    TRANS_LOG_REAL_CHANNEL_NOT_FOUND(20009, "无法通过 transLog 计算真实扣款渠道"),
    API_OFFLINE(20010, "该接口已下线，如有需要请与资金中台 - 客户中心组联系"),
    PARAMS_NOT_FOUND(20011, "指定的参数不能为空，可能是代码逻辑有误，请检查"),
    ENUM_TYPE_TRANSFORM_FAIL(20012, "枚举类型转换失败，可能是代码逻辑有误，请检查"),
    API_INPUT_PARAMS_NOT_FOUND(20013, "入参有误，请检查须传入的字段是否正确传入"),
    DATABASE_CAS_OPERATE_ERROR(20014, "数据库CAS操作内部错误"),
    ACCOUNT_TYPE_ILLEGAL(20015, "账户类型不支持：%s"),

    DELEGATOR_RESPONSE_EMPTY(30000, "外部接口返回结果为空"),
    REGISTER_INFO_ERROR(30001, "注册信息记录有误"),
    BANK_ABBREVIATION_NOT_FOUND(30002, "当前不支持使用该银行的卡片"),
    CREDIT_CARD_REPAY_CHANNEL_NOT_FOUND(30003, "未找到可用的信用卡还款渠道"),
    CREDIT_CARD_REPAY_TRANS_LOG_UPDATE_FAILURE(30004, "信用卡还款交易记录未更新成功"),
    CREDIT_CARD_REPAY_TRANS_LOG_NOT_FOUND(30005, "信用卡还款交易记录未找到"),
    DATA_TABLE_UPDATED_NOT_AFFECT_LINES(30006, "数据表未更新成功"),
    SIGN_LOG_NOT_FOUND(30007, "未找到签约记录，所以无法校验动码"),
    CHANNEL_CUSTOMER_ID_NOT_FOUND(30008, "支付渠道方用户id未找到，请重新签约"),
    BIZ_SERIAL_NOT_FOUND(30009, "业务流水号「bizSerial」不能为空"),
    TRADE_SUBMIT_REDUNDANT(30010, "交易请求已存在，请勿重复提交"),
    METHOD_INPUT_PARAM_NOT_EMPTY(30011, "方法入参不能为空"),
    CMBC_XML_MARSHAL_ERROR(30013, "银企直联XML序列化失败"),
    CMBC_UNKNOWN_STATUS(30014, "银企直联发现未知的交易状态"),
    SIGN_CONTRACT_ASSIGN_CHANNEL_ERROR(30015, "上游指定的协议验卡渠道无法识别"),
    SIGN_LOG_SUCCESSFUL_NOT_FOUND(30016, "储蓄卡未签约，请重新进行签约"),

    PAF_DELEGATOR_RESPONSE_ERROR(31000, "平安壹钱包会员注册响应错误"),
    PAF_DELEGATOR_BANK_ID_NOT_FOUND(31001, "平安壹钱包未返回绑定的卡ID"),
    PAF_DELEGATOR_SIGN_CARD_APPLY_ERROR(31002, "平安壹钱包快捷支付签约请求异常"),
    PAF_DELEGATOR_SIGN_CARD_COMPLETE(31003, "平安壹钱包快捷支付已完成签约，不要重复提交"),
    PAF_CHANNEL_REPAY_LOG_NOT_FOUND(31006, "未找到平安壹钱包还款记录"),
    PAF_CHANNEL_REPAY_RESULT_NOT_FOUND(31007, "未找到平安壹钱包还款返回结果"),
    PAF_DUPLICATE_KEY_CHANNEL_REGISTER(31008, "请勿重复提交签约请求"),

    ENTITY_NOT_FOUND(4001, "实体%s不存在"),

    YQB_IAPS_HASH_FUNC(50000, "平安壹钱包IAPS散列算法错误"),
    YQB_IAPS_SIGNITURE_VERIFY_ERROR(50001, "平安壹钱包IAPS签名验证失败"),
    YQB_CAPS_HASH_FUNC(50002, "平安壹钱包CAPS散列算法错误"),
    YQB_CAPS_SHA_SIGNITURE_VERIFY_ERROR(50003, "平安壹钱包CAPS签名SHA验证失败"),
    CREDIT_CARD_REPAY_CHANNEL_CONFIG_NOT_FOUND(50004, "信用卡还款基础配置未找到"),
    YQB_CAPS_SIGNITURE_CREATE_ERROR(50005, "平安壹钱包CAPS签名创建失败"),
    YQB_IAPS_REQUEST_OBJECT_ERROR(50006, "平安壹钱包IAPS请求对象错误"),
    YQB_CAPS_RSA_SIGNITURE_VERIFY_ERROR(50007, "平安壹钱包CAPS签名RSA加密验证失败"),
    YQB_CAPS_RSA_SIGNITURE_SIGN_ERROR(50008, "平安壹钱包CAPS签名RSA加签失败"),
    CREDIT_CARD_REPAY_MARKETING_BALANCE_CONFIG_NOT_FOUND(50009, "信用卡还款营销池余额预警配置未找到"),
    CREDIT_CARD_REPAY_BIZ_API_REQUEST_ILLEGAL(50010, "信用卡还款当前业务不支持调用该接口"),
    ALLIN_CHINAPAY_CREDIT_CARD_REPAY_ENCRYPT_ERROR(50011, "通联银联信用卡还款加密组件异常"),
    ALLIN_CHINAPAY_CREDIT_CARD_REPAY_RESPONSE_EXCEPTION(50012, "通联银联信用卡还款响应异常"),
    ALLIN_CHINAPAY_CREDIT_CARD_REPAY_RESPONSE_PARAMS_ERROR(50013, "通联银联信用卡还款响应参数有误"),
    ALLIN_CHINAPAY_MGR_SHARE_MERCHANT_ID_ERROR(50014, "通联分账商户号未正确配置"),
    ALLIN_CHINAPAY_MGR_BIZ_MAPPING_SHARE_MERCHANT_ID_ERROR(50015, "通联分账商户号未正确配置,未找到对应业务类型的分账商户信息"),

    CMBC_PARAMETER_EMPTY(60001, "银企直联入参为空"),
    EVENT_RATE_LIMITER_NO_CONFIG(60002, "限流服务Key未正确配置"),
    GET_WECHAT_PARAM_REQUEST_AMOUNT_ERROR(60003, "微信支付金额异常"),
    INNER_ERROR_WECHAT_REFUND_PIPELINE_PROCESS_NOT_FOUND(60004, "微信退款pipelineProcess找不到"),
    CONFIG_WECHAT_REFUND_OPEN_TIME_ERROR(60005, "微信退款开放时间配置错误"),
    PAY_AMOUNT_ERROR(60006, "输入金额有误"),
    PAY_AMOUNT_NOT_FOUND(60007, "输入金额不能为空"),
    ALLINPAY_DEBIT_CARD_MERCH_PAY_UNSUPPORT(60008, "通联暂不支持储蓄卡代付交易"),
    MERCH_PAY_BIZ_CODE_CONFIG_EMPTY(60009, "该代付交易指定的bizCode未找到基础配置"),
    CORPORATE_MERCH_PAY_PARAMS_NOT_FOUND(60010, "公对公打款交易相关参数未找到"),
    CORPORATE_MERCH_PAY_CONFIG_NOT_FOUND(60011, "公对公打款相关配置未找到"),
    CORPORATE_MERCH_PAY_PROCESSING_ERROR(60012, "公对公打款处理异常"),
    ALLINPAY_QUERY_ACCOUNT_INFO_ERROR(60013, "通联支付查询账户信息异常异常"),
    BIZ_TYPE_INFO_NOT_FOUND(60014, "未正确配置导致指定的支付渠道无法找到"),
    CORPORATE_MERCH_PAY_MANAGE_ADD_EXIST(60015, "不能重复添加相同的业务编码「bizCode」"),
    CORPORATE_MERCH_PAY_MANAGE_ITEM_NOT_EXIST(60016, "待更新的指定记录不存在"),
    CORPORATE_MERCH_PAY_MANAGE_INFO_CONFIG_INFO_NOT_FOUND(60017, "公对公打款基础配置未找到"),
    TRANS_STATUS_NOT_FOUND(60018, "未找到指定的交易状态"),
    RPC_FUND_GW_RESPONSE_ERROR(60019, "报文网关响应异常"),
    RPC_CARD_MOBILE_NOT_FOUND(60020, "银行卡预留手机号未找到"),
    CONTRACT_PAY_MERCHID_ERROR_CODE(60021, "协议支付签约商户号和验卡商户号不一致"),
    CORPORATE_WITHDRAW_AMOUNT_INFO_ERROR(60022, "公对公提现金额为0"),
    API_USER_PAY_REQUEST_MIN_AND_SHARE_AMOUNT(60023, "不得同时进行非足额及分账扣款，请检查"),
    API_USER_PAY_REQUEST_SHARE_BIZ_TYPE_OR_SHARE_AMOUNT_IS_NULL(60024, "多方分账时分账类型 和 分账金额不能为null，请检查"),
    API_USER_PAY_REQUEST_OLD_SHARE_AND_NEW_SHARE_ALL_EXIST(60025, "分账业务不能同时支持老的三方分账 和 四方分账，请检查"),
    API_USER_PAY_REQUEST_SHARE_AMOUNT_COUNT_MORE_REPAY_AMOUNT(60026, "分账总金额大于还款总金额，请检查"),
    API_USER_PAY_REQUEST_SHARE_INFO_DIFF_DB_SHARE_INFO(60027, "请求中分账商户金额信息和bizCode支持的分账商户信息不一致，请检查"),
    API_USER_PAY_REQUEST_SHARE_SELF_AMOUNT_ERROR(60028, "分账信息中应分给数禾的金额错误"),
    API_USER_PAY_REQUEST_SHARE_AMOUNT_SUM_NOT_EQUAL_TOTAL_AMOUNT_ERROR(60029, "分账总金额不等于支付总金额"),

    KUAIQIAN_KEY_STORE_NOT_EXIST(60100, "快钱支付私钥文件不存在或存在异常"),
    KUAIQIAN_KEY_SSL_SOCKER_FACTORY_CREATE_ERROR(60101, "快钱支付 SSL Socket 工厂创建失败"),
    KUAIQIAN_KEY_X509_TRUST_MANAGER(60102, "快钱支付获取 X509 密钥管理器失败"),
    KUAIQIAN_REQUEST_PARAM_UID_ERROR(60103, "快钱支付请求时，入参uid有误"),
    PAY_CHANNEL_BASE_CONFIG_NOT_FOUND(60104, "支付渠道基础配置有缺失"),
    KUAIQIAN_XML_CONVERTER_CREATR_ERROR(60105, "快钱支付XML转换器创建失败"),
    KUAIQIAN_XML_MARSHAL_ERROR(60106, "快钱支付XML序列化失败"),
    XML_RESPONSE_PARSE_ERROR(60107, "XML响应解析失败"),
    KUAIQIAN_RESPONSE_PARAMETER_ERROR(60108, "快钱支付接口响应参数不符合业务约定"),
    KUAIQIAN_RESPONSE_BUSINESS_EXCEPTION(60109, "快钱支付响应业务异常"),
    KUAIQIAN_REQUEST_NON_FULL_PAYOUT_EXCEPTION(60110, "快钱支付非足额代扣入参异常"),
    KUAIQIAN_REQUEST_NON_FULL_PAYOUT_AMOUNT_EXCEPTION(60111, "非足额代扣入参金额有误"),

    LIANLIAN_SIGN_CREATE_FAILED(60200, "连连支付签名创建失败"),
    LIANLIAN_SIGN_VERIFY_ERROR(60201, "连连支付签名验证失败"),
    LIANLIAN_RESULT_STATUS_NOT_IDENTIFY(60202, "连连支付响应状态未能正确识别"),
    LIANLIAN_CONFIG_NOT_FOUND(60203, "连连支付基础配置错误，请检查"),
    LIANLIAN_HTTP_REQUEST_ENCRYPT_FAILED(60204, "连连支付请求加密失败"),
    LIANLIAN_MGR_SHARE_MERCHANT_ID_ERROR(60205, "连连分账商户号未正确配置"),
    LIANLIAN_MGR_BIZ_MAPPING_SHARE_MERCHANT_ID_ERROR(60206, "连连分账商户号未正确配置,未找到对应业务类型的分账商户信息"),

    BIZCODE_MGR_FIELD_TYPE_ACCESS_ERROR(61000, "field类型与预期不符，访问被禁止"),
    BIZCODE_MGR_PAY_CHANNEL_FIELD_PARAM_ABSENT(61001, "PayChannelField中缺少必填字段"),
    BIZCODE_MGR_PAY_FILE_DOWNLOAD_ERROR(61002, "从S3中下载文件异常"),
    BIZCODE_MGR_MERCHANT_ID_NOT_FOUND(61003, "未能查询到可用的MerchantId"),
    BIZCODE_MGR_FILE_DIR_CREATE_EXCEPTION(61004, "「ChannelConfig优化」本地目录创建异常"),
    BIZCODE_MGR_TRANS_LOG_EXTEND_OPTIMIZE_FIELD_NOT_FOUND(61005, "「ChannelConfig优化」无法通过TransLog.extend判断是否执行优化逻辑"),
    BIZCODE_MGR_ENABLED_BIZ_CODE_BASE_CONFIG_NOT_FOUND(61006, "「ChannelConfig优化」指定bizCode基础配置未找到"),
    BIZCODE_MGR_PAY_CHANNEL_PARSE_FAILED(61007, "「ChannelConfig优化」thirdPartyChannel解析失败"),
    BIZCODE_MGR_PAY_BAOFOO_SHARE_DB_NOT_FOUND(61008, "「ChannelConfig优化」宝付根据分账记录未能查询到交易记录"),
    BIZCODE_MGR_PAY_ACCESS_MOCK_BY_DOCKER(61009, "线上运行时错误访问mock方法"),
    BIZCODE_NOT_FUND_DOCKER(61011, "bizcode配置不存在"),
    PAY_CHANNEL_NOT_FOUND(61010, "指定的支付渠道未找到"),

    NOWPAY_MD5_SIGN_ERROR(61100, "现在支付签名失败"),
    NOWPAY_MD5_VERIFY_SIGN_ERROR(61101, "现在支付验签失败"),
    NOWPAY_FORM_DECODE_ERROR(61102, "现在支付报文解析失败"),
    NOWPAY_FORM_ENCODE_ERROR(61103, "现在支付报文编码失败"),
    NOWPAY_GET_RESULT_TRANS_TYPE_ERROR(61104, "现在支付获取交易结果遇到未识别的业务类型"),

    BAOFOOPAY_ENCRYPT_KEY_ERROR(61200, "宝付加密密钥异常"),
    BAOFOOPAY_HTTP_REQUEST_ERROR(61201, "宝付HTTP请求内部异常"),
    BAOFOOPAY_VERIFY_RESPONSE_SIGN_ERROR(61202, "宝付响应报文验证签名异常"),
    BAOFOOPAY_CARD_VERIFY_REQUEST_BUILD_ERROR(61203, "宝付银行卡验卡请求参数组装异常"),
    BAOFOOPAY_SHARE_INFO_NOT_FOUND(61204, "分账信息有缺失，内部故障"),
    BAOFOOPAY_PRIVATE_KEY_ENCRYPTION_ERROR(61205, "宝付请求私钥加密异常"),
    BAOFOOPAY_PUBLIC_KEY_ENCRYPTION_ERROR_MGS(61206, "宝付响应公钥解密异常"),
    BAOFOOPAY_RESPONSE_BUILD_ERROR(61207, "宝付响应报文组装异常"),
    BAOFOOPAY_SHARE_AMOUNT_ERROR(61208, "宝付分账金额有误，分账金额大于总金额"),
    BAOFOOPAY_MGR_SHARE_MERCHANT_ID_ERROR(61209, "宝付分账商户号未正确配置"),
    BAOFOOPAY_CORPORATE_CONFIG_NOT_FOUND(61210, "宝付对公基础配置未找到，请检查"),
    LIANLIANPAY_MGR_SHARE_MERCHANT_ID_ERROR(61211, "连连分账商户号未正确配置"),

    PAY_GW_API_CAST_ERROR(61200, "payGw的API字符串转换为枚举失败"),
    OK_HTTP_REQUEST_ERROR(61201, "OkHttp请求发生异常"),
    HTTP_CLIENT_TEMPLATE_URL_ERROR(61202, "URL格式错误，非egressgateway规定格式"),
    API_QUERY_TRANS_LOG_REQ_SEARCH_CONDITION(61300, "缺少关键查询条件，uid、手机号、业务流水号、商户号必填一项"),
    API_QUERY_TRANS_LOG_REQ_DAY_INTERVAL_TOO_LARGE(61301, "查询日期间隔过大"),
    API_QUERY_TRANS_LOG_REQ_TRANS_TYPE_RESULT(61302, "当仅输入商户号时，交易类型和结果是必填项"),
    API_QUERY_TRANS_LOG_REQ_TRANS_TYPE_USER_PAY(61303, "当仅输入商户号时，交易类型不可选代扣"),
    API_QUERY_TRANS_LOG_REQ_UID_MOBILE_MAPPING_UID_DIFF(61304, "请求中uid和手机号对应uid不同"),
    API_REQ_UID_CARD_ID_MAPPING_UID_DIFF(61305, "请求中uid和卡系统对应uid不同"),
    ERR_CARDBIN_INVALID(8302, "卡系统或银联不支持此银行卡"),

    EVENT_UNIQUE_KEY_MUL_DATA_ERROR(61306, "event联合唯一索引查询错误，存在多条记录"),

    ILLEGAL_VERSION_UPDATE(61307, "实体%s 版本号与预期不符"),

    HANDLE_NOT_EXECUTE_EVENT_ERROR(61308, "当前 handler 无法处理此类型的事件：eventType=[%s]"),

    ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR(61309, "非法参数，缺少关键字段：[%s]"),

    TABLE_RECORD_MULTIPLE_ERROR(61310, "表中记录对应多条"),

    SHARE_MERCHANT_ID_ERROR(61311, "分账商户信息配置错误未正确配置"),

    ALIPAY_SIGN_ERROR(61312, "支付宝签名错误"),

    ALIPAY_SDK_APP_PAY_REQUEST_PARAM_ENCODE_ERROR(61313, "支付宝 SDK app 支付请求参数编码异常"),

    ALIPAY_SDK_MERGE_PAY_REQUEST_PARAM_ENCODE_ERROR(61314, "支付宝 SDK 合并支付请求参数编码异常"),

    ALIPAY_SDK_SIGN_CONTRACT_PRE_APPLY_ERROR(61321, "支付宝 SDK 协议签约请求参数构建异常"),

    API_QUERY_PAYMENT_TRANS_REQ_SEARCH_CONDITION(61306, "缺少关键查询条件，uid、手机号、商户号必填一项"),
    API_QUERY_PAYMENT_TRANS_REQ_TRANS_TYPE_RESULT(61307, "当仅输入商户号时，支付类型和结果是必填项"),
    API_QUERY_PAYMENT_TRANS_REQ_TRANS_TYPE(61308, "支付类型仅支持协议签约,验卡"),
    API_UPDATE_PAY_CHANNEL(61309, "输入的支付渠道编码有重复的"),
    API_DELETE_PAY_CHANNEL(61310, "支付渠道编码(%s)因为有已经配置且可用的商户号(%s)所以不能删除删除该支付渠道"),
    MERCHANTID_SAVE_ERROR(20008, "商户号配置已经存在"),
    MERCHANTID_UPDATE_ERROR(20009, "商户号配置不存在"),
    MERCHANTID_SELECT_ERROR(20010, "商户号配置不存在"),
    BIZCODE_ADD_ERROR(20011, "%s"),
    BIZCODE_UPDATE_ERROR(20014, "%s"),
    PAYCHANNEL_NOT_FUND(20013, "支付渠道%s不存在"),
    MERCHANTID_BPM_PROCESSING(20012, "商户号配置有未完成的审批,不能提交"),
    BIZCODE_BPM_PROCESSING(20012, "支付策略配置有未完成的审批,不能提交"),
    PAY_CHANNEL_ADD_ERROR(20015, "支付渠道(%s)未配置,不允许添加"),
    EVENT_NOT_FOUND_ERROR(61311,"事件不存在，bizSerial:%s"),
    EVENT_DATA_ERROR(61312,"事件数据异常，eventNo:%s"),
    BUILD_FILE_DATA_ERROR(61313,"构建文件数据内容失败"),
    UPDATE_DB_DATA_ERROR(61314,"更新数据库数据失败"),
    UPLOAD_DATA_2_OSS(61315,"上传数据到OSS失败"),
    INVOKE_CHANNEL_ERROR(61316,"调用外部渠道失败"),
    CMBC_PAY_ACCOUNT_NO_NOT_FOUND(61317,"收款账号不存在"),
    DATA_BATCH_UPDATE_ERROR(61318,"数据更新条数不一致"),
    COMMON_BIZFLOW_NOT_FOUND(61319, "没有找到与请求匹配的的业务处理流"),
    BIZ_FLOW_USER_PAY_PARAM_ERROR(61320, "参数构建错误"),
    REDIS_VALUE_ILLEGAL_PARAM_ERROR(61322, "redis value非法"),
    MERCH_PAY_WAY_ENUM_ERROR(61324, "代付方式错误"),
    MERCH_PAY_WAY_ENUM_MERGE_ERROR(61325, "代付合并支付错误"),
    MERCH_PAY_DATA_UPDATE_ERROR(61326, "代付数据更新错误"),
    MERCH_PAY_OPEN_ACCOUNT_FAILED_ERROR(61327, "代付开户失败"),
    RECON_DIFF_REPAIR_HANDLE_PLAN_NOT_FOUND_ERROR(61328, "未找到对应差异处理方案"),

    CONTROLLER_INTERFACE_OFFLINE(7000010, "该接口已下线，如有需要请与资金中台 - 交易流程组联系"),

    WITHDRAW_DATA_UPDATE_ERROR(61329, "提现数据更新错误"),

    CONFIG_ERROR_MERCHANT_LENDER_COLLABORATIVE_MAPPING_CONFIG(61330, "商户号主体和助贷方主体映射关系配置缺失"),

    ARCHIVE_SYSTEM_URL_NOT_CONFIG(61331, "档案系统 url 未配置！请检查配置："),

    /**
     * dp计算相关
     */
    DP_TASK_SUBMIT_FAILED(101003001, "提交样本时间范围查询异常"),
    DP_TEMPORARY_TASK_ERROR(101003002, "调用dp提交临时任务异常"),
    DP_TEMPORARY_TASK_ID_NULL_ERROR(101003003, "dp提交临时任务异常,返回taskId为null"),
    DP_KILL_TASK_ERROR(101003004, "调用dp杀死任务失败,projectId:%s,taskId:%s"),

    ACCOUNT_TRANS_INFO_SYNC_ERROR_PAY_CHANNEL_ERROR(101003005, "调用查询支付渠道异常"),
    ACCOUNT_BALANCE_SYNC_ERROR_PAY_CHANNEL_ERROR(101003006, "调用查询支付渠道异常"),
    ACCOUNT_ELECTRONIC_BILL_SYNC_ERROR_PAY_CHANNEL_ERROR(101003007, "调用查询支付渠道异常"),

    ACCOUNT_TRANS_INFO_REQUIRED_PARAM_IS_NULL_ERROR(101003008, "交易明细文件中必填字段为空"),

    CONTENT_CONTAINS_CHINESE_CHAR_ERROR(101003009, "文本内容不能包含中文字符"),


    /**
     * 苏商账户管理新增
     */
    ACCOUNT_NOT_EXIST_ERROR(101004001, "账户不存在或状态异常"),
    ACCOUNT_EXIST_ERROR(101004002, "该主体已存在,缺少主账户编号"),
    ACCOUNT_OPEN_BPM_ERROR(101004003, "BPM流程提交响应异常"),
    ACCOUNT_FILE_UPLOAD_ERROR(101004004, "文件上传异常异常"),
    ACCOUNT_FILE_UNEXIST_ERROR(101004005, "%s文件不存在"),
    ACCOUNT_OPEN_BF_ERROR(101004006, "开户流程异常:%s"),
    ACCOUNT_AMOUNT_VERIFY_ERROR(101004006, "金额验证异常:%s"),
    ACCOUNT_NAME_EXIST_ERROR(101004007, "账户名称已存在"),
    ACCOUNT_BALANCE_QUERY_ERROR(101004008, "账户余额查询返回异常:%s"),
    ACCOUNT_BALANCE_WITHDRAW_ERROR(101004009, "初始化提现记录异常"),
    ACCOUNT_WITHDRAW_NOT_EXIST_ERROR(101004010, "交易不存在"),
    FILE_UPLOAD_GATEWAY_CONFIG_NOT_EXIST_ERROR(101004011, "文件上传网关配置信息不存在，文件配置key：%s"),
    ACCOUNT_ENABLED_ERROR(101004012, "当前存在流程中的工单:%s,请勿重复发起"),
    ACCOUNT_TRANS_DATE_ERROR(101004013, "时间范围不正确"),
    ACCOUNT_NOT_CHANGE_INFO_ERROR(101004014, "无信息变更"),
    ACCOUNT_CHANGE_INFO_ERROR(101004015, "账户变更信息异常"),


    /**
     * 会员退款新增
     */
    PAYMENT_ORIGIN_TRANS_NOT_SUCCESS(101005001, "原始支付交易非成功态"),
    PAYMENT_REFUND_AMOUNT_EXCEED(101005002, "累积退款金额大于正向交易金额"),
    DUPLICATE_BIZSERIAL_ERROR(101005003, "重复的业务流水号"),
    REFUND_CARD_NO_REQUIRED(101005004, "非免卡渠道退款cardNo不能为空"),
    ;


    private int code;
    private String msg;


    ErrorRspCodeEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMsg() {
        return msg;
    }

    /**
     * 根据code 获取枚举
     *
     * @param code
     * @return
     */
    public static ErrorRspCodeEnum getErrorRspCodeEnumByCode(int code) {
        for (ErrorRspCodeEnum errorRspCodeEnum : ErrorRspCodeEnum.values()) {
            if (errorRspCodeEnum.getCode() == code) {
                return errorRspCodeEnum;
            }
        }
        return null;
    }
}
