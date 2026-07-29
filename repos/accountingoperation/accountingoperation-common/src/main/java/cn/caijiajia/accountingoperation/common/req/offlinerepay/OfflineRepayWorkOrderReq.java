package cn.caijiajia.accountingoperation.common.req.offlinerepay;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Date:2019/1/9
 * Time:上午10:15
 *
 * @author:lilongsheng
 */
@ApiModel("查询所有工单请求")
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor

public class OfflineRepayWorkOrderReq {

    @ApiModelProperty("姓名")
    private String name;

    @ApiModelProperty("客户号")
    private String customerNo;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("工单号")
    private String workOrderNo;

    @ApiModelProperty("操作人员")
    private String operator;

    @ApiModelProperty("操作开始日期")
    private Date operateDateStart;

    @ApiModelProperty("操作结束日期")
    private Date operateDateEnd;

    @ApiModelProperty("审计人")
    private String auditor;

    @ApiModelProperty("审计开始时间")
    private Date auditDateStart;

    @ApiModelProperty("审计结束时间")
    private Date auditDateEnd;
}
