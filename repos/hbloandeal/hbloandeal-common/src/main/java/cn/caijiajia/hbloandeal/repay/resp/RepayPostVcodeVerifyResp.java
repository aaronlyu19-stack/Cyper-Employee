package cn.caijiajia.hbloandeal.repay.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 动码后置验码响应
 *
 * @author huanghao
 * @date 2026/03/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "动码后置验码响应")
public class RepayPostVcodeVerifyResp {

    @ApiModelProperty("状态：SUCCESS/FAIL")
    private String status;

    @ApiModelProperty("描述信息")
    private String describe;

    @ApiModelProperty("错误码")
    private String errorCode;

    @ApiModelProperty("错误信息")
    private String errorMsg;
}
