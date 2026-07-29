package cn.caijiajia.channelcoreapi.constants;

/**
 * 通用灰度配置枚举
 *
 * @author liuchenglong
 * @date 2025-08-13 10:14
 */
public enum CommonGraySwitch {
    /**
     * 已实名用户变更手机号处理
     */
    ALREADY_REAL_NAME_MODIFY_MOBILE,
    /**
     * 额度查询跳过风控期数校验
     */
    CREDIT_LIMIT_SKIP_RISK_AVAILABLE_PERIOD,
    /**
     * 实时上报撞库记录
     */
    ACCESS_RECORD_SYNC_EVENT,
    /**
     * 中禾信支持一证多号
     */
    ZHX_ONE_ID_MULTI_MOBILE,
    /**
     * 用户中心用户状态优化，channelcore启用适配
     */
    USER_STATUS_ADAPTED,
    ;
}
