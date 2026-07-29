package cn.caijiajia.accountingoperation.common.req.offlinerepay;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotEmpty;

@ApiModel("线下还款工单走bpm审批入参")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class OfflineBpmWorkOrderApproveReq {
    @NotEmpty(message = "工单号不能为空！！")
    private String workOrderNo;
    private String processInstId;
    private String taskInstId;
    private String actionName;
    private String commentMsg;
    private String auditor;
}
