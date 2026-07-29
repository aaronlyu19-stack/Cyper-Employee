package cn.caijiajia.accountingoperation.common.req.offlinerepay;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

@ApiModel("账务调整工单走bpm审批入参")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class AccountAdjustBpmApproveReq {
    @NotBlank(message = "任务号不能为空！！")
    @ApiModelProperty(value = "任务实例ID",required = true)
    private String taskNo;
    @NotBlank(message = "任务实例ID不能为空！！")
    @ApiModelProperty(value = "任务实例ID",required = true)
    private String processInstId;
    @NotBlank(message = "任务ID不能为空！！")
    @ApiModelProperty(value = "任务ID",required = true)
    private String taskInstId;
    @NotBlank(message = "actionName不能为空！！")
    @ApiModelProperty(value = "同意，不同意",required = true)
    private String actionName;
    @ApiModelProperty("审批意见")
    private String commentMsg;
}
