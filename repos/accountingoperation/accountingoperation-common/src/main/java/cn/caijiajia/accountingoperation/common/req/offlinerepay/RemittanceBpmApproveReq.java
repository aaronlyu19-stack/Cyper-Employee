package cn.caijiajia.accountingoperation.common.req.offlinerepay;

import io.swagger.annotations.ApiModel;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@ApiModel("退回工单走bpm审批入参")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class RemittanceBpmApproveReq {
    @NotEmpty(message = "任务号不能为空！！")
    private String taskNo;
    private String processInstId;
    private String taskInstId;
    private String actionName;
    private String commentMsg;
    private String auditor;
    private List<String> stageOrderNoList;
}
