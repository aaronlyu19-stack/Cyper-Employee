package cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto;

import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class HttpFuseConfig {

    /**
     * 超时熔断开关
     */
    private Boolean fuseEnabled;

    /**
     * 单位：毫秒
     */
    private Integer readTimeout;

    /**
     * 单位：毫秒
     */
    private Integer connectTimeout;

    /**
     * 单位：毫秒
     */
    public static HttpFuseConfig of(Integer timeout, Boolean fuseEnabled) {
        HttpFuseConfig httpFuseConfig = new HttpFuseConfig();
        httpFuseConfig.setReadTimeout(timeout);
        httpFuseConfig.setConnectTimeout(timeout);
        httpFuseConfig.setFuseEnabled(fuseEnabled);
        return httpFuseConfig;
    }
}
