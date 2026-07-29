package cn.caijiajia.lendengine.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limingliang
 */
@Data
@ApiModel(value = "网络代理路由响应")
public class NetworkProxyRouteResp {

    @ApiModelProperty(value = "是否需要网络代理")
    private Boolean enabled;

    @ApiModelProperty(value = "网络代理编码")
    private String proxyCode;

    @ApiModelProperty(value = "编码描述信息")
    private String codeDesc;
}

