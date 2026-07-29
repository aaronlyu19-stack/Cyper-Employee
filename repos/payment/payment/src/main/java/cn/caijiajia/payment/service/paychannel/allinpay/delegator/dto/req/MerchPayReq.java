package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * @author liMingLiang
 * @date 2019-03-25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MerchPayReq {

    /**
     * 商户号
     */
    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 交易执行时刻
     */
    @NotNull(message = "submitTime 不能为空")
    private LocalDateTime submitTime;

    /**
     * 银行卡或存折上的所有人姓名
     */
    @NotBlank(message = "userName 不能为空")
    private String userName;

    /**
     * 银行卡或存折号码
     */
    @NotBlank(message = "accountNo 不能为空")
    private String accountNo;

    /**
     * 卡类型
     */
    @NotNull(message = "cardType 不能为空")
    private CardTypeEnum cardType;

    /**
     * 开户行名称
     */
    @NotBlank(message = "bankName 不能为空")
    private String bankName;

    /**
     * 身份证号
     */
    private String idNo;

    /**
     * 金额，单位分
     */
    @NotNull(message = "amount 不能为空")
    private Long amount;
}
