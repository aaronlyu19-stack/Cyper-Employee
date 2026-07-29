package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author limingliang
 */
@Data
@ApiModel(value = "网络代理路由请求")
public class NetworkProxyRouteReq {

    @NotBlank(message = "bizSerial「业务流水号」不能为空")
    @ApiModelProperty(value = "业务流水号，与业务关联")
    private String bizSerial;

    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty(value = "用户 uid")
    private String uid;
//
//    private String bank;
//
//    private String assetId;

    @NotBlank(message = "lendType「借款类型」不能为空")
    @ApiModelProperty(value = "借款类型，支持传入：LOAN、PRELOAN")
    private String lendType;

}
