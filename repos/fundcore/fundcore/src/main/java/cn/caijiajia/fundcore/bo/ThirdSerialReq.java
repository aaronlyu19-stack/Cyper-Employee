package cn.caijiajia.fundcore.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ApiModel(value = "三方支付流水号查询条件")
public class ThirdSerialReq {

    @ApiModelProperty(value = "订单号")
    private String stageOrderNo;

    @ApiModelProperty(value = "期次")
    private Integer stageNo;

    @ApiModelProperty(value = "资方名称")
    private String bank;
}
