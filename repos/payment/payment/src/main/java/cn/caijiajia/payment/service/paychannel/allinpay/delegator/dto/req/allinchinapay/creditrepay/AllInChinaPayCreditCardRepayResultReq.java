package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.allinchinapay.creditrepay;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/12/2
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AllInChinaPayCreditCardRepayResultReq extends AllInChinaPayCreditCardRepayBaseReq {

    /**
     * 交易号
     */
    @NotBlank(message = "srcTradeNo 不能为空")
    private String srcTradeNo;

    /**
     * 会员Id
     */
    @NotBlank(message = "memberId 不能为空")
    private String memberId;

    @NotNull(message = "launchTime 不能为空")
    private Date launchTime;
}
