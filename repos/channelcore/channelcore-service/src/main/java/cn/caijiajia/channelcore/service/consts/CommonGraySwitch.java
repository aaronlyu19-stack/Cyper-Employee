package cn.caijiajia.channelcore.service.consts;

/**
 * <pre>
 * 通用灰度配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/30
 */
public enum CommonGraySwitch {

    /**
     * 设置默认卡迁移paymentengine
     */
    BIND_DEFAULT_CARD_GRAY,
    /**
     * API渠道进件接口传输IP字段输入项
     */
    CREDIT_IP_CHANNEL_PARAM_MARK,

    /**
     * 影像件服务灰度配置
     */
    IMG_DATA,

    /**
     * APi资产车间-撞库配置灰度
     */
    ACCESS_CONFIG,
    
    /**
     * 撞库记录实时推送事件灰度（按渠道+md5前缀）
     */
    ACCESS_RECORD_SYNC_EVENT,

    /**
     * APi资产车间-授信配置灰度
     */
    CREDIT_CONFIG,

    /**
     * APi资产车间-绑卡配置灰度
     */
    BINDING_CARD_CONFIG,

    /**
     * APi资产车间-协议配置灰度
     */
    CONTRACT_CONFIG,

    /**
     * APi资产车间-借款配置灰度
     */
    LEND_CONFIG,

    /**
     * APi资产车间-还款配置灰度
     */
    REPAY_CONFIG,

    /**
     * APi资产车间-基础配置灰度
     */
    BASE_CONFIG,

    /**
     * 切换biz_flow1.5
     */
    BIZ_FLOW_V5,

    /**
     * 还款repayfront校验
     */
    REPAY_FRONT_CHECK,

    /**
     * 撞库结果缓存
     */
    ACCESS_RESULT_CACHE,
    /**
     * 撞库并发控制
     */
    ACCESS_CONCURRENCY,
    /**
     * 借款二次绑卡流水号改为uuid
     * lend_bind_card_serial_guid
     */
    LEND_BIND_CARD_SERIAL_GUID,
    /**
     * 借款并发控制
     * lend_submit_concurrency
     */
    LEND_SUBMIT_CONCURRENCY,
    /**
     * 撞库仅重资产
     * access_heavy_only
     */
    ACCESS_HEAVY_ONLY,
    /**
     * 绑卡发短信切换到paymentengine后跳过预绑卡场景
     * skip_pre_bind_card
     */
    SKIP_PRE_BIND_CARD,

    /**
     * 授信信息后置到借款提交
     */
    BRYC_CREDIT_INFO_TO_LEND_SUBMIT,
    /**
     * 协议改造v2
     */
    CONTRACT_REFORM_V2,

    /**
     * 协议改造v3
     */
    CONTRACT_REFORM_V3,
    
    /**
     * 协议改造v4
     */
    CONTRACT_REFORM_V4,

    /**
     * 签章协议v2
     */
    CONTRACT_SIGN_V2,

    /**
     * 推送撞库手机号v2
     */
    CONTACT_SAVE_BATCH_V2,

    /**
     * 授信结果消息切换
     */
    CREDIT_APPLY_RESULT_SWITCH,


    /**
     * 同步卡和协议号
     */
    IDEMP_COMPEL_BIND_CARD_V2,

    /**
     * 保存用户信息v2
     */
    SAVE_USER_APPLY_INFO_V2,

    /**
     * 去除卡校验
     */
    REMOVE_VERIFY_CARD,

    /**
     * 验签获取协议
     * auth_fetch_sign
     */
    AUTH_FETCH_SIGN,

    /**
     * 二次绑卡简易模式
     * second_bind_card_simple
     */
    SECOND_BIND_CARD_SIMPLE,

    /**
     * 注销账户处理
     */
    CLOSE_ACCOUNT_DEAL,

    /**
     * 账户过期不通知
     */
    ACCOUNT_EXPIRE_NOT_NOTIFY,

    /**
     * 资信调用返回异常忽略
     */
    DATA_COLLECT_ERROR_IGNORE,


    /**
     * 查询特征平台
     */
    FETCH_FEATURE_SWITCH,
    /**
     * 身份证号,联系人等额外校验
     * credit_extra_validate
     */
    CREDIT_EXTRA_VALIDATE,
    /**
     * 返现通知
     */
    REBACK_NOTICE_MSG,
    /**
     *民族字段校验
     */
    NATION_CHECK,
    /**
     * 下线输入项
     */
    OFFLINE_INPUT,
    /**
     * 调用客户中心接口灰度开关
     */
    CUSTOMERCENTER_INTERFACE_SWITCH,
    /**
     * 按渠道流水查询授信
     */
    CREDIT_QUERY_BY_SERIAL,
    /**
     * 无效设备信息不上送
     */
    FILTER_INVALID_DEVICEINFO,
    /**
     * 用户被管制检查
     */
    USER_BLOCK_CHECK,
    /**
     * 借款试算返回居住地开关
     */
    LEND_TRIAL_SET_DEFAULT_AREA,
    /**
     * 绑卡短信验证重输入
     */
    SIGN_CARD_SMS,
    /**
     * 查询支持的银行卡v2
     */
    QUERY_BANK_V2,
    /**
     * 是否校验还款金额
     */
    REPAY_SUBMIT_CHECK_AMOUNT,

    /**
     * 通过变迁判断是否提前结清
     * settle_advance_by_label
     */
    SETTLE_ADVANCE_BY_LABEL,
    
    /**
     * 已实名用户变更手机号处理
     */
    ALREADY_REAL_NAME_MODIFY_MOBILE,

    /**
     * 是否支持预借款模式
     * support_pre_lend_model
     */
    SUPPORT_PRE_LEND_MODEL,

    /**
     * 借款路由耗时较高,部分渠道对响应时间敏感,不再调用资方路由,最大借款期数取渠道配置
     * max_loan_periods_skip_lend_route
     */
    MAX_LOAN_PERIODS_SKIP_LEND_ROUTE,

    /**
     * 额度账户查询还会再查一次loan防腐层,部分渠道对响应时间敏感,不再调用
     * query_risk_account_skip_loan
     */
    QUERY_RISK_ACCOUNT_SKIP_LOAN,

    /**
     * 撞库结果透传给进件提交
     * access_out_to_apply_submit
     */
    ACCESS_OUT_TO_APPLY_SUBMIT,

    /**
     * 随机生成借款业务流水号,不再根据redis生成
     * random_refresh_Lend_Biz_Serial
     */
    RANDOM_REFRESH_LEND_BIZ_SERIAL,

    /**
     * 校验支持的银行卡
     */
    VERIFY_SUPPORT_CARD_INFO,

    /**
     * 额度查询切换到V2版本
     * credit_limit_query_switch_v2
     */
    CREDIT_LIMIT_QUERY_SWITCH_V2,
    /**
     * 用户中心用户状态优化，channelcore启用适配
     */
    USER_STATUS_ADAPTED,
    ;
}
