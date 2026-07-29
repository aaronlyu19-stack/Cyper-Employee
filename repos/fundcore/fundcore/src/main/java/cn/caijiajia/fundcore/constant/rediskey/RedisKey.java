package cn.caijiajia.fundcore.constant.rediskey;

/**
 * 缓存key配置
 *
 * @author 黄士民
 * @date 2024/10/11 19:43
 */
public class RedisKey {

    /**
     * 小贷多主体，贷中FBP订单缓存key
     */
    public static final String FBP_ORDER_NO_REDIS_KEY = "fundcore:fbp:%s";

    /**
     * 小贷多主体，贷中LE审核结果key
     */
    public static final String LE_LOAN_AUDIT_RESULT_REDIS_KEY = "fundcore:loan:audit:%s";

    /**
     * 小贷多主体，贷前风控审核结果key
     */
    public static final String FOCUS_LOAN_XD_CREDIT_REDIS_KEY = "fundcore:credit:%s:%s:%s";

    /**
     * 权益信息id： fundcore:benefitId:bank:uid:bizSerial
     */
    public static final String BENEFIT_ID = "fundcore:benefitId:%s:%s:%s";

    /**
     * 省份城市列表： fundcore:province:{省份}:cities
     * 示例：fundcore:province:辽宁省:cities
     */
    public static final String PROVINCE_CITIES = "fundcore:province:%s:cities";

    /**
     * 城市GPS信息： fundcore:province:{省份}:{城市名}:gps
     * 示例：fundcore:province:辽宁省:沈阳市:gps
     */
    public static final String PROVINCE_CITY_GPS = "fundcore:province:%s:%s:gps";

    /**
     * 城市IP列表： fundcore:province:{省份}:{城市名}:ip
     * 示例：fundcore:province:辽宁省:沈阳市:ip
     */
    public static final String PROVINCE_CITY_IP = "fundcore:province:%s:%s:ip";

    /**
     * 确认页申请流水号缓存：applyNo:{assetBank}{loanLifeToken}
     * 确认页获取时生成applyNo并缓存，放款申请时优先从缓存获取复用，使用后删除
     */
    public static final String CONFIRM_PAGE_APPLY_NO = "applyNo:%s%s";
}
