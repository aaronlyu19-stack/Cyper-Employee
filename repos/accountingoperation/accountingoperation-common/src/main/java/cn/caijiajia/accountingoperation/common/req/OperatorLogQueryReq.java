package cn.caijiajia.accountingoperation.common.req;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "查询操作日志的请求参数")
public class OperatorLogQueryReq {
    @ApiModelProperty(value = "对账号",required = true)
    @NotBlank(message = "对账号不能为空")
    private String reconciliationNo;
}
