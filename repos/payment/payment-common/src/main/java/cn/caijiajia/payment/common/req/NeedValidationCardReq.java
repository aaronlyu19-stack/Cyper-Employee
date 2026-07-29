package cn.caijiajia.payment.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author LiLinZhi
 * @date 2017-11-22 下午7:53
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class NeedValidationCardReq {

    private String name;

    private String mobile;

    @NotBlank(message = "bankName 不能为空")
    private String bankName;

    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    @NotBlank(message = "cardType 不能为空")
    private String cardType;

    /**
     * 指定验卡渠道
     * <p>
     * BAOFOOCONTRACTPAY,
     * ALLINCONTRACTPAY,
     * LIANLIANPAYCONTRACTPAY
     * <p>
     * cn.caijiajia.payment.global.ValidationChannel
     */
    private String validationChannel;

}
