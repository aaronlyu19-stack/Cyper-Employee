package cn.caijiajia.hbloandeal.common.resp;

import cn.caijiajia.hbloandeal.common.constant.RepaymentResultType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "提交还款结果")
public class RepaySubmitResp {
    //支付结果
    @ApiModelProperty("支付结果")
    private RepaymentResultType status;
    //异常原因
    @ApiModelProperty("异常原因")
    private String message;

    @ApiModelProperty("transSerial")
    private String transSerial;
}
