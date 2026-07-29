package cn.caijiajia.accountingoperation.common.req.tag;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * date 2019/12/17
 * time 上午11:55
 *
 * @author lilongsheng
 */
@ApiModel("打标审核工单入参")
@Data
@NoArgsConstructor
@Getter
@Setter
public class TagWorkOrderApproverReq {
    @ApiModelProperty("任务号")
    private String taskNo;

    @ApiModelProperty("任务ID")
    private String taskId;

    @ApiModelProperty("审核人员")
    private String auditor;

    @ApiModelProperty("踢退原因")
    private String rejectReason;

    @ApiModelProperty("流程实例Id")
    private String processInstId;

    @ApiModelProperty("审核动作")
    private String actionName;

}
