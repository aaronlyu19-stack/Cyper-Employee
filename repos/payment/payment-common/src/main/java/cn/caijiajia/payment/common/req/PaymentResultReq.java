package cn.caijiajia.payment.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author LiLinZhi
 * @date 2018-11-11 下午6:11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResultReq {
    /**
     * 一般只需要传该字段即可
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;
    private String bizCode;
    private String transSerial;
}
