package cn.caijiajia.channelcore.service.consts;

/**
 * 通用常量
 *
 * @author wangtaotao
 */
public interface CommonConsts {

    /**
     * 重资产撞库结果  1：准入、0:不准入
     */
    String IF_ENT_FLG = "if_ent_flg";

    /**
     * 轻资产撞库结果  1：准入、0:不准入
     */
    String IF_LGT_ENT_FLG = "if_lgt_ent_flg";

    /**
     * 撞库结果通过
     */
    String ACCESS_ACCEPTED = "1";
    /**
     * 撞库结果拒绝
     */
    String ACCESS_DENIED = "0";
    /**
     * 撞库结果轻资产资方列表
     */
    String ACCESS_LIGHT_LIST = "lightList";
    /**
     * 撞库结果
     */
    String ACCESS_OUTPUT_DATA = "accessOutPutData";
    /**
     * 仅支持单个接口时的gateway
     */
    String ROUTEKEY_GATEWAY = "gateway";
    /**
     * 仅支持单个接口时指定方法的key
     */
    String ROUTEKEY_API = "api";
    /**
     * 请求源
     */
    String REQUEST_SOURCE = "channelcore";
    /**
     * PAYMENT绑卡
     */
    String PAYMENT_BIND_CARD = "PAYMENT";
    /**
     * 业务流处理类后缀
     */
    String BIZ_FLOW_HANDLER = "_biz_flow";
    /**
     * openId参数
     */
    String OPEN_ID_PARAM = "openId";
    /**
     * 撞库失败原因
     */
    String ACCESS_REFUSED_MSG = "refusedMsg";
    /**
     * 撞库轻重标识
     */
    String ACCESS_DIVERSION_FLAG = "diversionFlag";
    /**
     * md5
     */
    String MD5 = "md5";
    /**
     * uid
     */
    String UID = "uid";
    /**
     * 业务流bizSerial
     */
    String BIZ_SERIAL = "bizSerial";
    /**
     * 撞库类型
     */
    String ACCESS_TYPE_LIST = "accessTypeList";
    /**
     * 贷后签章场景码
     */
    String SCENE_CODES = "sceneCodes";
    /**
     * 贷后签章展示场景码
     */
    String SCENE_VIEW_CODES = "sceneViewCodes";
    /**
     * 协议强制弹窗配置
     */
    String FORCE_POPUP_CONTRACT_LIST = "forcePopupContractList";
    /**
     * 还呗APP是否展示资产渠道订单
     */
    String APP_ORDER_INFO_SHOW = "appOrderInfoShow";
    /**
     * 还呗APP是否展示资产渠道协议
     */
    String APP_CONTRACT_SHOW = "appContractShow";
    /**
     * 还呗APP是否展示资产渠道卡信息
     */
    String APP_BIND_CARD_SHOW = "appBindCardShow";
    /**
     * 渠道是否需要校验撞库失败记录
     */
    String CHECK_ACCESS_REJECT = "checkAccessReject";
    /**
     * 渠道校验撞库多少天内失败记录
     */
    String CHECK_ACCESS_REJECT_DAYS = "checkAccessRejectDays";
    /**
     * 撞库时效
     */
    String ACCESS_TIME_OUT = "accessTimeOut";
    /**
     * 协议contract系统依赖此配置（默认 true）
     */
    String IS_NEW_CONTRACT = "isNewContract";
    /**
     * 借款是否立即绑卡
     */
    String LEND_BIND_CARD_IMMEDIATELY = "lendBindCardImmediately";
    /**
     * 还款是否立即绑卡
     */
    String REPAY_BIND_CARD_IMMEDIATELY = "repayBindCardImmediately";
    /**
     * 绑卡签约并重新提交借款
     */
    String SIGN_AND_LEND_SUBMIT = "signAndLendSubmit";
    /**
     * 绑卡签约并重新提交还款
     */
    String SIGN_AND_REPAY_SUBMIT = "signAndRepaySubmit";
    /**
     * 华通银行
     */
    String HTBANK = "HTBANK";
    /**
     * 已绑卡支持重新发验证码
     */
    String SIGNED_AND_SEND_CODE = "signedAndSendCode";
    /**
     * 查询协议-借款key
     */
    String LEND = "LEND";
    /**
     * 查询协议-绑卡key
     */
    String BIND_CARD = "BIND_CARD";
    /**
     * 查询协议-授信key
     */
    String CREDIT_APPLY = "CREDIT_APPLY";
    /**
     * 对客协议-授信key
     */
    String FILTER_CREDIT_APPLY_CODE = "FILTER_CREDIT_APPLY_CODE";
    /**
     * 对客协议-借款key
     */
    String FILTER_LEND_CODE = "FILTER_LEND_CODE";
    /**
     * 对客协议-绑卡key
     */
    String FILTER_BIND_CARD_CODE = "FILTER_BIND_CARD_CODE";

    /**
     * API渠道用券约定业务类型
     */
    String API_COUPON_FRONT_BIZ_TYPE = "API_PAY";
    /**
     * channelcore应用异常话术，字典统一配置code（一级code）
     */
    String CHANNELCORE_API_ERROR_MSG = "CHANNELCORE_API_ERROR_MSG";

    /**
     * API出让订单还款提示-数据字典（二级code）
     */
    String API_ORDER_SOLD_REPAY_CODE = "API_ORDER_SOLD_REPAY_MSG";

    /**
     * API授信结果查询-数据字典（二级code）
     */
    String API_CREDIT_QUERY_CODE = "API_CREDIT_QUERY_CODE";

    /**
     * 字典默认兜底话术-（三级code）, 用于拼接
     */
    String API_DICT_DEFAULT_CODE = "_DEFAULT";

    /**
     * 空字符串
     */
    String EMPTY = "";

    /**
     * 开关值：open-开启，close-关闭
     */
    String OPEN = "open";

    /**
     * 借款来源
     */
    String API_LEND_PURPOSE = "API_LEND_PURPOSE";

    /**
     * 0点～6点累计撞库总量-redisKey
     */
    String ASSESS_ZERO_FUSE_TOTAL_KEY = "CHANNELCORE:ASSESS_ZERO_FUSE_TOTAL:%s_%s_%s";

    /**
     * 6～23:59:59累计撞库总量-redisKey
     */
    String ASSESS_SIX_FUSE_TOTAL_KEY = "CHANNELCORE:ASSESS_SIX_FUSE_TOTAL:%s_%s_%s";

    /**
     * 撞库策略失效时间
     */
    Long ASSESS_STRATEGY_KEY_TTL = 24L;

    /**
     * 渠道进件接口传输IP字段输入项
     */
    String API_APPEN_AUDIT_APPLY_IP_INFO_MARK = "api_appen_audit_apply_ip_info_mark";

    /**
     * 还款批扣类型
     */
    String REPAY_BATCH_FLAG = "batchFlag";

    /**
     * 还款常规批扣类型
     */
    String REPAY_BATCH_NORMAL = "normalBatch";

    /**
     * 还款逾期批扣类型
     */
    String REPAY_BATCH_ADD = "addBatch";

    /**
     * 还款银行卡扣款类型
     */
    String REPAY_BATCH_PAY_TYPE_CARD = "DEBIT_CARD";

    /**
     * 渠道进件额度过期重复进件输入项
     */
    String API_APPEN_AUDIT_APPLY_IS_REPEAT_RISK_MARK = "api_appen_audit_apply_is_repeat_risk_mark";

    /**
     * API回调可忽略的异常
     */
    String API_NOTIFY_IGNORE_ERROR = "API_NOTIFY_IGNORE_ERROR";

    /**
     * 放款资方默认名称
     */
    String ASSET_BANK_DEFAULT_NAME = "还呗合作持牌机构";
    String REPAY_PERIOD_ALL = "all";

    /**
     * 风险输出是否swap_in客群
     */
    String RISK_IF_SWAP_IN = "if_swap_in";

    /**
     * 风险输出结果
     */
    String RISK_ACCESS_OUTS = "api_append_access_outs";

    /**
     * 快手用户等级
     */
    String KS_ZK_USER_LEVEL = "ks_zk_user_level";

    /**
     * 是否支持简易实名（二要素授信）
     */
    String KS_TWO_FACTOR_CREDIT_TAG = "ks_two_factor_credit_tag";
}
