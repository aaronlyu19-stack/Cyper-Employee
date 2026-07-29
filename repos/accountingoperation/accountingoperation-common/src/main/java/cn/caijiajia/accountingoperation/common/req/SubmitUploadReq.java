package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "确认上传请求参数")
public class SubmitUploadReq extends BaseReq{
    @ApiModelProperty(value = "转账日期",required = true)
    @NotBlank(message = "转账日期不能为空 格式yyyyMMdd")
    private String transferDate;
    @ApiModelProperty(value = "对账序列号",required = true)
    @NotBlank(message = "对账序列号不能为空")
    private String reconciliationNo;
}
