package cn.caijiajia.payment.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author LiLinZhi
 * @date 2018-11-11 下午5:38
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class PaymentCipherReq {

    @NotBlank(message = "context不能为空")
    private String context;

    @NotBlank(message = "version不能为空")
    private String version;

    @NotBlank(message = "bizCode不能为空")
    private String bizCode;

    private String bank;
}
