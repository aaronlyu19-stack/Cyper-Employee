package cn.caijiajia.payment.service.creditcardrepay.bo.input;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 平安壹钱包协议支付签约
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
public class CreditCardPreSignCardInput {

    @NotBlank(message = "uid 不能为空")
    private String uid;
    /**
     * 业务流水号
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;
    /**
     * 银行预留手机
     */
    @NotBlank(message = "mobile 不能为空")
    private String mobile;
    /**
     * 储蓄卡号
     */
    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;
    /**
     * 身份证号
     */
    @NotBlank(message = "idNo 不能为空")
    private String idNo;
    /**
     * 真实姓名
     */
    @NotBlank(message = "userName 不能为空")
    private String userName;

    @NotNull(message = "channel 不能为空")
    private CreditCardPayChannel channel;
}
