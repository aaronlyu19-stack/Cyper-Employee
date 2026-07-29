package cn.caijiajia.accountingoperation.common.req;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

@ApiModel("复核挂账数据请求参数")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class ReviewChargeUpDataReq {

    @NotBlank(message = "工单号不能为空！")
    @ApiModelProperty("工单号")
    private String workOrderNo;

    @NotBlank(message = "审批人的批次号不能为空！")
    @ApiModelProperty("审批人的批次号")
    private String bizSerial;

}
