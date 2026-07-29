package cn.caijiajia.accountingoperation.common.req.accountadjust;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * date 2019/6/6
 * time 下午4:08
 *
 * @author lilongsheng
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("审核工单请求参数")
public class AccountAdjustReq {
    @ApiModelProperty("任务号")
    private String taskNo;

    @ApiModelProperty("任务ID")
    private String taskId;

    @ApiModelProperty("审核人员")
    private String auditor;

    @ApiModelProperty("踢退原因")
    private String rejectReason;
}
