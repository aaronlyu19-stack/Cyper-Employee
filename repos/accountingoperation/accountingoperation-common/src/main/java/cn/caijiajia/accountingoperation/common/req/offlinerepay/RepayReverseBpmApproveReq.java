package cn.caijiajia.accountingoperation.common.req.offlinerepay;


import io.swagger.annotations.ApiModel;
import lombok.*;

import javax.validation.constraints.NotEmpty;

@ApiModel("还款冲销工单走bpm审批入参")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class RepayReverseBpmApproveReq {

    @NotEmpty(message = "工单号不能为空！！")
    private String workOrderNo;
    private String processInstId;
    private String taskInstId;
    private String actionName;
    private String commentMsg;
    private String auditor;
    private Boolean confirmed;
}
