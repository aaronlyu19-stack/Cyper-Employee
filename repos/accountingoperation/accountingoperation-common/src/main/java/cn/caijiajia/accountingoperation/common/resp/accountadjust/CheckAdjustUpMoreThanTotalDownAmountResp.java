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
@ApiModel("审批时校验调整金额是不是大于工单累计调减返回值")
public class CheckAdjustUpMoreThanTotalDownAmountResp {

    @ApiModelProperty(value = "是否显示提示框 true显示 false不显示")
    private boolean flag;

}
