package cn.caijiajia.channelcoreapi.constants.access;

/**
 * <pre>
 * 撞库方式
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/2
 */
public enum AccessType {

    /**
     * 轻重同时撞库
     */
    AUDIT_CORE,
    /**
     * 重资产撞库
     */
    HEAVY_ACCESS,
    /**
     * 轻资产撞库
     */
    LIGHT_ACCESS

}
