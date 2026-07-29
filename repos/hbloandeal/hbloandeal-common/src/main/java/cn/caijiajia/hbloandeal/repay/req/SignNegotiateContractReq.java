package cn.caijiajia.hbloandeal.repay.req;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 协商还款签署req
 *
 * @author 陈烨婷
 * @date 2023/11/28 3:27 下午
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "协商还款签署req")
public class SignNegotiateContractReq {
    @NotBlank(message = "人脸验证one time password不能为空")
    private String otp;
    @NotBlank(message = "人脸验证业务类型不能为空")
    private String type;
    @NotBlank(message = "展期流水号不能为空")
    private String negotiateNo;
}
