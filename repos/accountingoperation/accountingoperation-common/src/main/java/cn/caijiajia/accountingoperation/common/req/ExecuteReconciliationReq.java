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
@ApiModel(description = "执行对账请求参数")
public class ExecuteReconciliationReq extends BaseReq {

    @ApiModelProperty(value = "对账编号",required = true)
    @NotBlank(message = "对账编号不能为空")
    private String reconciliationNo;


}
