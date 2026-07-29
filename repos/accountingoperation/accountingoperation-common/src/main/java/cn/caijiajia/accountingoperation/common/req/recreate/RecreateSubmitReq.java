package cn.caijiajia.accountingoperation.common.req.recreate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;


@ApiModel("订单重建提交接口")
@Getter
@Setter
public class RecreateSubmitReq {
    @ApiModelProperty("批次号")
    @NotBlank(message = "批次号不能为空！")
    private String batchNo;

    @ApiModelProperty("资产包")
    @NotBlank(message = "请选择资金包！")
    private String assetId;

    @ApiModelProperty("提交备注")
    @NotBlank(message = "请选择新建原因！")
    private String submitComment;

    @ApiModelProperty("订单号")
    @NotNull
    private Set<String> orderNos;

    private String submitBy;
}
