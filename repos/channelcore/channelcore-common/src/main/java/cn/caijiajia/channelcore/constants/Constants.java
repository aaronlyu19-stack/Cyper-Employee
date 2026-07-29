package cn.caijiajia.channelcore.constants;

/**
 * <strong>通用常量</strong>
 *
 * @author wangtaotao
 */
public final class Constants {

    /**
     * 默认/首次绑卡资方
     */
    public static final String BIND_CARD_DEFAULT_BANK = "PAYMENT";
    /**
     * 预绑卡场景卡号前缀
     */
    public static final String PRE_BIND_CARD_ID_PREFIX = "PRE";
    /**
     * 绑卡接口实现类
     * 通过spring容器getBean方式获取实现类时，需要实现类名称
     */
    public static final String BIND_CARD_SERVICE_IMPL = "bindCardServiceImpl";

    /**
     * 常量空串
     */
    public static final String BLANK = "";


    /**
     * 放款失败原因-退汇
     */
    public static final String FAIL_MSG_REMITTANCE = "人工发起退汇";
    /**
     * 参数校验失败原因-联系人手机号不能一致
     */
    public static final String PARAM_ERROR_MSG_CONTACT_MOBILE_REPEAT = "联系人手机号不能一致，请重新填写";
    /**
     * 参数校验失败原因-联系人手机号不能与注册手机号一致
     */
    public static final String PARAM_ERROR_MSG_CONTACT_MOBILE_EQUAL_TO_REGISTER = "联系人手机号不能与注册手机号一致";
    /**
     * 参数校验失败原因-联系人手机号不符合规则
     */
    public static final String PARAM_ERROR_MSG_CONTACT_MOBILE_INVALID = "联系人手机号输入有误，请重新填写";
    /**
     * 参数校验失败原因-联系人姓名敏感词校验失败
     */
    public static final String PARAM_ERROR_MSG_CONTACT_NAME_INVALID = "联系人姓名校验有误，请重新填写";
    /**
     * 参数校验失败原因-联系人姓名长度过长
     */
    public static final String PARAM_ERROR_MSG_CONTACT_NAME_TOO_LONG = "联系人姓名长度过长，请重新填写";

    /**
     * 常量DEFAULT
     */
    public static final String DEFAULT = "DEFAULT";
    /**
     * 常量SUPPORT
     */
    public static final String SUPPORT = "SUPPORT";
    /**
     * 调额方向-调增
     */
    public static final String QUOTA_CHANGE_TYPE_UP = "UP";
    /**
     * 调额方向-调增_调整原因
     */
    public static final String QUOTA_ADJUST_REASON = "limit_adj";
    /**
     * 息费调整方向-调减
     */
    public static final String PRICE_CHANGE_TYPE_DOWN = "DOWN";
    /**
     * 调整原因-调额
     */
    public static final String ADJUST_REASON_LIMIT_UP = "exp_adj";
    /**
     * 账户状态-正常
     */
    public static final String ACCOUNT_STATUS_ACTIVE = "ACTIVE";
    /**
     * 字符串常量-0
     */
    public static final String ZERO = "0";
    /**
     * 字符串常量逗号
     */
    public static final String COMMA = ",";
    /**
     * 进件流水号
     */
    public static final String LAW_ID = "law_id";
    /**
     * 默认权益订单期数
     */
    public static final Integer DEFAULT_EQUITY_ORDER_STAGE = 1;
}
