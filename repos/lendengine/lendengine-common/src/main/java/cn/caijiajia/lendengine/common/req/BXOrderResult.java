package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "百信结果回调请求")
public class BXOrderResult {

    @ApiModelProperty(value = "用户 uid")
    private String uid;

    @ApiModelProperty(value = "借款订单号")
    private String orderNo;

    @ApiModelProperty(value = "闪付交易结果状态")
    private String orderStatus;

    @ApiModelProperty(value = "业务流水号")
    private String bizSerial;

}
