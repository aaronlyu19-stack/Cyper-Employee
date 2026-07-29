package cn.caijiajia.accountingoperation.common.req.remittance;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * date 2019/8/26
 * time 下午7:09
 *
 * @author lilongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel("退汇工单详情请求参数")
public class QueryWorkOrderReq {
    @ApiModelProperty("任务编号")
    private String taskNo;

    @ApiModelProperty("放款机构")
    private String bank;

    @ApiModelProperty("合同编号")
    private String contractNo;

    @ApiModelProperty("核心订单号")
    private String stageOrderNo;

    @ApiModelProperty("资方订单号")
    private String dockingOrderNo;

    @ApiModelProperty("任务状态")
    private String taskStatus;

    @ApiModelProperty("经办日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date operatorDate;

    @ApiModelProperty("经办人")
    private String operator;

    @ApiModelProperty("审核日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date auditorDate;

    @ApiModelProperty("审核人")
    private String approver;

    @ApiModelProperty("资方订单状态")
    private String dockingOrderStatus;

    @ApiModelProperty("接口来自发单查看")
    private Boolean flag;

    @ApiModelProperty("页码，默认1")
    private Integer currentPage = 1;

    @ApiModelProperty("每页展示数量，默认10")
    private Integer pageSize = 10;

    /**
     * 无条件查询
     * @return
     */
    public Boolean hasConditionQuery(){
        return ObjectUtils.anyNotNull(auditorDate,bank,taskNo,contractNo,dockingOrderNo,stageOrderNo,taskStatus,operatorDate);
    }
}
