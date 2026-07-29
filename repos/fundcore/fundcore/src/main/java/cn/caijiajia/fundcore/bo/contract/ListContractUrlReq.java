package cn.caijiajia.fundcore.bo.contract;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("合同参数查询请求报文")
public class ListContractUrlReq{

    @ApiModelProperty("资方名称")
    private String bankEnum;
    @ApiModelProperty("合同类型")
    private String contractType;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("订单号")
    private String orderNo;
    @ApiModelProperty("借款期次")
    private Integer stage;
    @ApiModelProperty("借款金额")
    private Integer amount;
    @ApiModelProperty("对客折后利率")
    private String discountRate;
    @ApiModelProperty("借款流程token")
    private String lendToken;

}
