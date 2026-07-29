package cn.caijiajia.fundcore.bo.workorder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @ClassName RemindReq
 * @Author huangzhida
 * @Date 2025-11-26 10:46
 * @Version 1.0
 **/
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "工单催办请求")
public class UrgeReq {

    @ApiModelProperty(value = "资方")
    private String channel;

    @ApiModelProperty(value = "资方工单号")
    private String channelWorkOrderNo;

}
