package cn.caijiajia.hbloandeal.repay.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

/**
 * 动码后置验码请求
 *
 * @author huanghao
 * @date 2026/03/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "动码后置验码请求")
public class RepayPostVcodeVerifyReq {

    private String uid;

    @ApiModelProperty("还款流水号")
    @NotBlank(message = "repayToken不能为空")
    private String repayToken;

    @ApiModelProperty("还款申请编号")
    @NotBlank(message = "repayApplyNo不能为空")
    private String repayApplyNo;

    @ApiModelProperty("验证码")
    @NotBlank(message = "vCode不能为空")
    private String vCode;
}
