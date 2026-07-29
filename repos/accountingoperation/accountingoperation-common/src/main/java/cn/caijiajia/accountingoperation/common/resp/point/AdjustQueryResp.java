package cn.caijiajia.accountingoperation.common.resp.point;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-10-12 11:19 上午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdjustQueryResp {

    @ApiModelProperty("积分调整工单号")
    private String workOrderNo;

    @ApiModelProperty("任务编号")
    private String taskNo;

    @ApiModelProperty("活动编号")
    private String activityCode;

    @ApiModelProperty("活动名称")
    private String activityName;

    @ApiModelProperty("调整总笔数")
    private Integer adjustNum;

    @ApiModelProperty("调整总额")
    private Integer adjustPoint;

    @ApiModelProperty("调整方向")
    private String adjustDirection;

    @ApiModelProperty("经办日期")
    private Date operatorDate;

    @ApiModelProperty("经办人")
    private String operatorName;

    @ApiModelProperty("审核日期")
    private Date auditorDate;

    @ApiModelProperty("审核人")
    private String auditorName;

    @ApiModelProperty("任务状态")
    private String status;

}
