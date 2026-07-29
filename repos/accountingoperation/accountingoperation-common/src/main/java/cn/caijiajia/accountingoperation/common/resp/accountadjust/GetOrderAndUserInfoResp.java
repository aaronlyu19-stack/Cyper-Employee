package cn.caijiajia.accountingoperation.common.resp.accountadjust;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("调账查询订单和用户信息响应参数")
public class GetOrderAndUserInfoResp {
    @ApiModelProperty("订单信息")
    private StagePlanInfoResp stagePlanInfoResp;

    @ApiModelProperty("D+N日内未按约定还款自动调增-相应对象")
    private ExpireDayAutoAdjustResp expireDayAutoAdjustResp;

    @ApiModelProperty("操作人员所属组,customer：客服，collection：催收，other:其他")
    private String operatorGroup;
}
