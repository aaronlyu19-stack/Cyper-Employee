package cn.caijiajia.accountingoperation.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(description = "查询上传网银记录的校验结果返回参数")
public class OnlineBankingRecordDto {

    @ApiModelProperty("序号")
    private Long id;
    @ApiModelProperty("转账日期 格式为：yyyyMMdd")
    private String transferDate;
    @ApiModelProperty("转账时间 格式为：HHmmss")
    private String transferTime;
    @ApiModelProperty("转账金额")
    private Integer transferAmount;
    @ApiModelProperty("流水号")
    private String serialNumber;
    @ApiModelProperty("报错原因")
    private String errorMsg;

}
