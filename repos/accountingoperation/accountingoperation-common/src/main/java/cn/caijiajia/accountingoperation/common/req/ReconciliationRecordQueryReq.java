package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotBlank;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "对账查询请求参数")
public class ReconciliationRecordQueryReq {

    @ApiModelProperty(required = true,value = "对账类型,对公对账：CORPORATE_RECONCILIATION 对非公对账：PRIVATE_RECONCILIATION 销帐对账：CHARGE_OFF_RECONCILIATION")
    @NotBlank(message = "对账类型不能为空")
    private String reconciliationType;

    @ApiModelProperty("转账起始日期 格式为：yyyyMMdd")
    private String transferStartDate;
    @ApiModelProperty("转账结束日期 格式为：yyyyMMdd")
    private String transferEndDate;
    @ApiModelProperty("对账记录的状态 0未对账 1对账中 2未对账")
    private Integer reconciliationStatus;
    @ApiModelProperty("对账的结果 0是一致 1是不一致")
    private Integer reconciliationResult;
    @ApiModelProperty("每页的数据量")
    private int pageSize = 50;
    @ApiModelProperty("当前页数")
    private int pageNum = 1;
}
