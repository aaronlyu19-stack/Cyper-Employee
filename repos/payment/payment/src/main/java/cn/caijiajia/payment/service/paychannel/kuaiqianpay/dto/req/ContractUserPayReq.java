package cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2019-05-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractUserPayReq {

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
     * 支付金额
     */
    @NotNull(message = "amount 不能为空")
    private Long amount;

    /**
     * 支付协议号
     * 支付标记，绑卡完成后，快钱会返回改值，商户系统需保存该值，再次消费时与 customerId 作为匹配条件，获取相应卡号进行消费
     */
    @NotBlank(message = "payToken 不能为空")
    private String payToken;

    /**
     * 非足额代扣最小扣款金额
     */
    private Long minAmount;
}
