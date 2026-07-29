package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "交易凭证返回信息")
public class QrCodePwdVoucherResp {

    @ApiModelProperty("交易凭证交验成功-可以继续轮询最终交易结果")
    private Boolean isSuccess;

}
