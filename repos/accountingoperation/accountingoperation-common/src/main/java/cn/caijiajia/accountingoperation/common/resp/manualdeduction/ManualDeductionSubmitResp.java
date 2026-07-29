package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @program: accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2021-08-02 11:22
 **/

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@ApiModel(description = "人工扣款提交响应")
public class ManualDeductionSubmitResp {

    @ApiModelProperty("返回码,200-成功")
    private String code;

    @ApiModelProperty("提交成功失败,true/false")
    private Boolean success;

    @ApiModelProperty("错误信息")
    private String msg;

    @ApiModelProperty("业务流水号")
    private String deductNo;
}
