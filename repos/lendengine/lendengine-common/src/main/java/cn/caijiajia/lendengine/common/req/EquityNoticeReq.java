package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 权益购买通知请求参数
 *
 * @author: 黄昊
 * @date: 2025/6/7 1:59 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EquityNoticeReq {

    @ApiModelProperty(name = "用户id")
    private String uid;

    @ApiModelProperty(name = "借款流水号")
    @NotNull(message = "是否使用权益不能为空")
    private String bizSerial;

    @ApiModelProperty(name = "是否使用权益")
    @NotNull(message = "是否使用权益不能为空")
    private Boolean hasUsedEquity;

    @ApiModelProperty(name = "权益产品code")
    private String equityProductCd;

    @ApiModelProperty(value = "权益token")
    private String equityToken;

    @ApiModelProperty(value = "权益开通场景所在资源位")
    private String sceneType;

}
