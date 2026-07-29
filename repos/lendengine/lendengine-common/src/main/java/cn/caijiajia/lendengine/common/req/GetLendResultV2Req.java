package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("借款申请结果查询请求")
public class GetLendResultV2Req {

    @NotBlank(message = "submitBizSerial 不能为空")
    @ApiModelProperty(value = "借款提交流水号")
    private String submitBizSerial;

}
