package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "获取二维码")
public class QrCodeInfoResp {

    @ApiModelProperty("c2b码")
    private String qrNo;

    @ApiModelProperty("有效时间，单位：秒")
    private Integer qrValidTime;

    @ApiModelProperty("获取状态")
    private boolean status;

    @ApiModelProperty("文本信息")
    private String retMsg;

    @ApiModelProperty("交易流水")
    private String tradeSeqNo;

    @ApiModelProperty("是否免密")
    private Boolean needPassword;

}
