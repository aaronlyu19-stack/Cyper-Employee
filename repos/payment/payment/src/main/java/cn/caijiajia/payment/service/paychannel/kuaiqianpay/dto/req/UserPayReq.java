package cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2019-05-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPayReq {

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
     * 业务流水号
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 卡号
     */
    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    /**
     * 持卡人姓名
     */
    @NotBlank(message = "userName 不能为空")
    private String userName;

    /**
     * 身份证号码
     */
    @NotBlank(message = "idNo 不能为空")
    private String idNo;

    /**
     * 支付金额
     */
    @NotNull(message = "amount 不能为空")
    private Long amount;

    /**
     * 手机号码
     */
    @NotBlank(message = "mobile 不能为空")
    private String mobile;

    /**
     * 非足额代扣最小扣款金额
     */
    private Long minAmount;
}
