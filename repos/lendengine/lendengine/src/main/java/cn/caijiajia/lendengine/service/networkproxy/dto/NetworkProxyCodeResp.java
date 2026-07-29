package cn.caijiajia.lendengine.service.networkproxy.dto;

import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class NetworkProxyCodeResp {

    /**
     * 是否需要网络代理
     */
    private Boolean enabled;

    /**
     * 网络代理编码
     */
    private String proxyCode;

    /**
     * 编码描述信息
     */
    private String codeDesc;
}

