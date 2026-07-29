package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "展示交易密码信息")
public class QrCodePwdInfoResp {

    @ApiModelProperty("是否需要展示交易密码")
    private Boolean needPwdDisPlay;

    @ApiModelProperty("交易流水")
    private String tradeSeqNo;

    @ApiModelProperty("二维码")
    private String qrNo;

}
