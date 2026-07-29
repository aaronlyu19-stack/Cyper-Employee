package cn.caijiajia.accountingoperation.common.req.remittance;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * date 2019/8/21
 * time 下午3:34
 *
 * @author lilongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel("退汇工单相关请求参数")
public class RemittanceWorkOrderReq {
    @ApiModelProperty("任务号")
    private String taskNo;

    @ApiModelProperty("任务ID")
    private String taskId;

    @ApiModelProperty("踢退原因")
    private String rejectReason;
}
