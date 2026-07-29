package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "查询上传网银记录的校验结果请求参数")
public class OnlineBankStatementQueryReq {

    @ApiModelProperty(value = "对账编号",required = true)
    @NotBlank(message = "对账编号不能为空")
    private String reconciliationNo;

    @ApiModelProperty("是否只查询错误信息 false查全部 true只查询错误的")
    private boolean isOlnyFail=false;

    @ApiModelProperty("每页的数据量")
    private int pageSize = 50;

    @ApiModelProperty("当前页数")
    private int pageNum = 1;


}
