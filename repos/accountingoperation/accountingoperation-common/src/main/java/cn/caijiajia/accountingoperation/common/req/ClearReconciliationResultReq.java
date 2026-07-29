package cn.caijiajia.accountingoperation.common.req;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(description = "清批重跑请求参数")
public class ClearReconciliationResultReq extends BaseReq {

    @ApiModelProperty(value = "对账记录序列号",required = true)
    @NotBlank(message = "对账记录序列号不能为空")
    private String reconciliationNo;
    @ApiModelProperty(value = "转账日期",required = true)
    @NotBlank(message = "转账日期不能为空 格式yyyyMMdd")
    private String transferDate;

}
