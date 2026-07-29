package cn.caijiajia.payment.service.repository.creditcardrepaytranslog.bo;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019-01-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardRepayTransLogInfo {

    private Long id;

    @NotBlank(message = "uid 不能为空")
    private String uid;

    @NotBlank(message = "creditCardNo 不能为空")
    private String creditCardNo;

    @NotBlank(message = "creditCardBankName 不能为空")
    private String creditCardBankName;

    @NotBlank(message = "debitCardNo 不能为空")
    private String debitCardNo;

    @NotBlank(message = "debitCardBankName 不能为空")
    private String debitCardBankName;

    @NotNull(message = "amount 不能为空")
    private Integer amount;

    private Integer deductAmount;

    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    @NotNull(message = "thirdPartyChannel 不能为空")
    private CreditCardPayChannel thirdPartyChannel;

    private CreditCardPayChannel realChannel;

    @NotNull(message = "status 不能为空")
    private TransResultStatus status;

    private String merchantId;

    private ExtInfo extInfo;

    private String merchSerial;

    /**
     * 第三方返回状态码
     */
    private String transCode;

    /**
     * 第三方返回信息
     */
    private String transMessage;

    /**
     * json格式，至少需要包含CreditCardBaseResp对象的各字段
     */
    private String thirdPartyResult;

    private Date createdAt;

    public ExtInfo fetchExtInfo() {
        if (extInfo == null) {
            extInfo = new ExtInfo();
        }
        return extInfo;
    }

    @Data
    public static class ExtInfo {

        /**
         * 营销补贴金额，包括优惠券金额等「单位分」
         */
        private Integer discountAmount;

        /**
         * 向用户收取的手续费金额「单位分」
         */
        private Integer feeAmount;
    }
}
