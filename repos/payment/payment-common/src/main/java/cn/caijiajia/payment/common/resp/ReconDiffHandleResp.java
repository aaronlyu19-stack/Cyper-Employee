package cn.caijiajia.payment.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "对账差异处理响应")
public class ReconDiffHandleResp {

    @ApiModelProperty(value = "处理结果", example = "SUCCESS, FAILED, UNKNOWN, NOT_FOUND")
    private String result;

    @ApiModelProperty(value = "响应code码")
    private String code;

    @ApiModelProperty(value = "响应信息")
    private String message;

}
