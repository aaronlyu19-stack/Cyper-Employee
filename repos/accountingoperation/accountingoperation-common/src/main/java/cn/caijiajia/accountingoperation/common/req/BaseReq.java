package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BaseReq {

    @ApiModelProperty("操作人")
    private String operator;
    @ApiModelProperty("部门")
    private String department;

}
