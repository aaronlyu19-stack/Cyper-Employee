package cn.caijiajia.hbloandeal.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;

/**
 * @author shehong
 * @date 2019/3/14
 */

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "验证动码请求参数")
public class VerifyVcodeReq {

    @NotNull(message = "seqNo 不能为空")
    @ApiModelProperty("seqNo")
    private String seqNo;

    @NotNull(message = "vcode 不能为空")
    @ApiModelProperty("vcode码")
    private String vcode;
}
