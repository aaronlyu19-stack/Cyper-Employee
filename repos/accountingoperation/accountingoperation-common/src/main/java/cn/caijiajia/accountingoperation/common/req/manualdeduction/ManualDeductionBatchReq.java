package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @program: accountingoperation-parent
 * @description: 人工扣款批量扣款请求接口报文
 * @author: moruihai
 * @create: 2021-08-13 09:49
 **/

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel(description = "人工扣款批量扣款请求")
public class ManualDeductionBatchReq {

    @NotBlank
    @ApiModelProperty("扣款流水号")
    private String bizSerial;

    @NotEmpty
    @ApiModelProperty("订单列表")
    private List<String> orderNoList;

    @NotBlank
    @ApiModelProperty("经办ID")
    private String operatorId;

    @ApiModelProperty("实际操作人")
    private String extraOperator;
}
