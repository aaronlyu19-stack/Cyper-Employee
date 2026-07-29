package cn.caijiajia.accountingoperation.common.resp.offlinerepay;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Date 2019/3/19
 * @Time 上午11:26
 * @Author LiLongsheng
 */
@ApiModel("工单入账日志响应参数")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EnterAmountLogResp {
    @ApiModelProperty("工单号")
    private String workOrderNo;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("发单时间")
    private String startWorkOrderDate;

    @ApiModelProperty("入账时间")
    private String enterAmountTime;

    @ApiModelProperty("入账金额")
    private Integer enterAmount;

    @ApiModelProperty("发单人员")
    private String startWorkOrderId;

    @ApiModelProperty("部门信息")
    private String deptInfo;

    @ApiModelProperty("备注")
    private String remark;
}
