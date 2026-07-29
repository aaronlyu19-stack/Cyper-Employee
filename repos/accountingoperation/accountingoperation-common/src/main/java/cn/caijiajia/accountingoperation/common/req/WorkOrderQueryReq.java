package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 查询工单请求
 *
 * @author: wuqingwu
 * @create: 2025/09/02 17:23
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "查询工单请求参数")
public class WorkOrderQueryReq {

    @ApiModelProperty(value = "用户标识",required = true)
    @NotBlank(message = "用户标识不能为空")
    private String uid;
}
