package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

@ApiModel("挂帐工单走bpm审批入参")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class ChargeUpBpmWorkOrderApproveReq {
    @NotBlank(message = "工单号不能为空！！")
    @ApiModelProperty("processInstId")
    private String workOrderNo;
    @NotBlank(message = "processInstId不能为空！！")
    @ApiModelProperty("processInstId")
    private String processInstId;
    @NotBlank(message = "taskInstId不能为空！！")
    @ApiModelProperty("taskInstId")
    private String taskInstId;
    @NotBlank(message = "actionName不能为空！！")
    @ApiModelProperty("同意、不同意")
    private String actionName;
    @ApiModelProperty("意见")
    private String commentMsg;
    @ApiModelProperty("审核人")
    private String auditor;
    @NotBlank(message = "审批人上传挂账批次号不能为空！！")
    @ApiModelProperty("审批人上传挂账批次号")
    private String bizSerial;
    @ApiModelProperty("复核结果 一致、不一致")
    private String reviewResult;
    @ApiModelProperty("复核不同的数量")
    private Integer differentCount;
    @ApiModelProperty("复核相同的数量")
    private Integer sameCount;
}