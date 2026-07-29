package cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019-05-15
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContractVerifyReq {

    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    /**
     * 业务编码
     */
    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    /**
     * uid
     */
    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 业务流水号，必须与签约流水号相同
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 签约卡号
     */
    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    /**
     * 动码
     */
    @NotBlank(message = "vCode 不能为空")
    private String vCode;

    /**
     * 动码token
     */
    @NotBlank(message = "token 不能为空")
    private String token;

    /**
     * 手机号
     */
    @NotBlank(message = "mobile 不能为空")
    private String mobile;
}
