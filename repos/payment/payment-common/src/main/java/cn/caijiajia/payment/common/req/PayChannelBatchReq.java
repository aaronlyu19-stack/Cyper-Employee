package cn.caijiajia.payment.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
@ApiModel(value = "支付渠道更新入参结构体")
public class PayChannelBatchReq {

    @ApiModelProperty(value = "支付渠道列表")
    private List<PayChannelReq> payChannelReqs;
    /**
     * 更新者
     */
    @NotBlank(message = "updatedBy不能为空")
    @ApiModelProperty("修改人")
    private String updatedBy;
}
