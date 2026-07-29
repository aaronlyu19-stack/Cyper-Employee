package cn.caijiajia.accountingoperation.common.req.offlinerepay;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2019/1/9
 * Time:上午10:33
 *
 * @author:lilongsheng
 */
@ApiModel("工单操作请求参数")
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor

public class WorkOrderReq {

    @ApiModelProperty("工单号/任务号")
    private String workOrderNo;

    @ApiModelProperty("工单任务ID")
    private String taskId;

    @ApiModelProperty("审核人员")
    private String auditor;

    @ApiModelProperty("踢退原因")
    private String rejectReason;

}
