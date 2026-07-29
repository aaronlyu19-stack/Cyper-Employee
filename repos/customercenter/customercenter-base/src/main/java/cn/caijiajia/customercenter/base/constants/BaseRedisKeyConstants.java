package cn.caijiajia.customercenter.base.constants;

/**
 * 功能描述：公共服务层redisKey常量
 *
 * @author 刘豪
 * @date 2024/7/4 19:14
 */
public class BaseRedisKeyConstants {

    /**
     * 信息模板redisKey
     * 缓存会在工单变更生效后清除
     */
    public static final String CUSTOMER_TEMPLATE = "CC:OPERATION:CUSTOMER_TEMPLATE";


    /**
     * 省市区行政编码redis key
     */
    public static final String DIVISION_CODE_REDIS_KEY = "CC:DIVISION:";
}
