package cn.caijiajia.channelcore.constants.channelfront;

import cn.caijiajia.framework.global.Env;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/4/19 17:36
 */
public class Constants {
    /**
     * 通用业务请求方法
     */
    public static final String BIZ_REQUEST_METHOD = "method";
    /**
     * 通用业务请求网关地址
     */
    public static final String BIZ_REQUEST_GATEWAY = "gateway";

    /**
     * 通用业务请求合作方
     */
    public static final String BIZ_REQUEST_PARTNER = "partner";

    public static final String BIZ_REQUEST_SERVICE_ID = "serviceId";

    public static final String BIZ_REQUEST_INTERFACE_CODE = "interfaceCode";

    /**
     * 环境变量
     */
    public static final String BIZ_REQUEST_PROFILE = "profile";
    /**
     * 环境变量路径
     */
    public static final String BIZ_REQUEST_PROFILE_PATH = "$.profile";

    /**
     * 请求加密类型
     */
    public static final String HTTP_ENCRYPT_TYPE = "httpEncryptType";

    public static final List<Env> ENV_CONSTANTS = Lists.newArrayList(Env.local, Env.dev, Env.sit);

    /**
     * 借款协议场景
     */
    public static final String LOAN_STEP = "LOAN_STEP";
    /**
     * 借款协议场景
     */
    public static final String IS_END = "isEnd";

    /**
     * 斜线
     * 主要用途：拼接常量,多用于文件路径
     */
    public static final String BIAS = "/";

    /**
     * OPPO
     */
    public static final String HB_ROUTENAME = "SHHB";
}
