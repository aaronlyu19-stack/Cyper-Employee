package cn.caijiajia.accountingoperation.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReconciliationRecord {
    @ApiModelProperty("主键id")
    private String id;
    @ApiModelProperty("对账编号")
    private String reconciliationNo;
    @ApiModelProperty("业务日期，格式：yyyyMMdd ,对公对账是转账日期，非公对账是挂帐日期，销帐的是日期")
    private String businessDate;
    @ApiModelProperty("对账日期 格式：yyyyMMdd")
    private String reconciliationDate;
    @ApiModelProperty("文件上传的状态 0未上传  1上传中 2已上传")
    private Integer uploadFileStatus;
    @ApiModelProperty("对账状态 0未对账 1对账中 2已对账")
    private Integer reconciliationStatus;
    @ApiModelProperty("对账结果 0一致 1不一致")
    private Integer reconciliationResult;
    @ApiModelProperty("对账数据的总条数 对公是网银笔数 非公是还款冲销笔数 销帐是工单笔数")
    private Integer reconciliationPartyNumber;
    @ApiModelProperty("对账数据的总金额 对公是网银金额 非公是还款冲销金额 销帐是工单金额")
    private Long reconciliationPartyTotalAmount;
    @ApiModelProperty("被对账的总条数 对公是挂帐笔数 非公是挂帐笔数 销帐是销帐笔数")
    private Integer reconciledPartyNumber;
    @ApiModelProperty("被对账的总金额 对公是挂帐金额 非公是挂帐金额 销帐是销帐金额")
    private Long  reconciledPartyTotalAmount;
    @ApiModelProperty("差异笔数")
    private Integer differentNumber;
    @ApiModelProperty("差异金额")
    private Long differentAmount;
}
