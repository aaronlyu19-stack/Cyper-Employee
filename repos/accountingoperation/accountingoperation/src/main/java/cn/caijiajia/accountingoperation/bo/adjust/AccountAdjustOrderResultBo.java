package cn.caijiajia.accountingoperation.bo.adjust;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ApiModel("工单调整返回")
public class AccountAdjustOrderResultBo {

    @ApiModelProperty("操作结果")
    private String result;

    @ApiModelProperty("调账流水号")
    private String adjustSerial;

    @ApiModelProperty("操作结果描述")
    private String message;

}
