package cn.caijiajia.hbloandeal.repay.req;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 贷后减免协议签署req
 *
 * @author 陈烨婷
 * @date 2023/01/02 2:01 下午
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "贷后减免协议签署req")
public class SignReductionContractReq {
    @NotBlank(message = "人脸验证one time password不能为空")
    private String otp;
    @NotBlank(message = "人脸验证业务类型不能为空")
    private String type;
    @NotBlank(message = "减免流水号不能为空")
    private String reductionNo;
}
