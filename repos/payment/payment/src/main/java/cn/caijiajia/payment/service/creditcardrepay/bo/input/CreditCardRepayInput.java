package cn.caijiajia.payment.service.creditcardrepay.bo.input;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author chencheng
 * @date 2017/10/20
 */
@JsonAutoDetect
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CreditCardRepayInput {

    /**
     * 业务流水号
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * uid
     */
    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 信用卡号
     */
    @NotBlank(message = "creditCardNo 不能为空")
    private String creditCardNo;

    /**
     * 储蓄卡号
     */
    @NotBlank(message = "debitCardNo 不能为空")
    private String debitCardNo;

    /**
     * 用户信用卡实际还款金额「单位分」
     */
    @NotNull(message = "repayAmount 不能为空")
    private Integer repayAmount;

    /**
     * 用户储蓄卡实际扣款金额「单位分」
     */
    private Integer deductAmount;

    /**
     * 营销补贴金额，包括优惠券金额等「单位分」
     */
    private Integer discountAmount;

    /**
     * 向用户收取的手续费金额「单位分」
     */
    private Integer feeAmount;

    /**
     * 信用卡还款渠道
     */
    @NotNull(message = "channel 不能为空")
    private CreditCardPayChannel channel;
}
