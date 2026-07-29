package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.innerreq.allinchinapay.creditrepay;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019/12/2
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AllInChinaPayCreditCardRepaySubmitInnerReq extends AllInChinaPayCreditCardRepayBaseInnerReq {

    /**
     * 会员Id
     */
    @NotBlank(message = "merchantId 不能为空")
    @JSONField(name = "memberId")
    private String memberId;

    /**
     * 金额
     */
    @NotBlank(message = "amount 不能为空")
    @JSONField(name = "amount")
    private String amount;

    /**
     * 信用卡卡号
     */
    @NotBlank(message = "creditCardNo 不能为空")
    @JSONField(name = "creditCardNo")
    private String creditCardNo;

    /**
     * 借记卡卡号
     */
    @NotBlank(message = "debitCardNo 不能为空")
    @JSONField(name = "debitCardNo")
    private String debitCardNo;

    /**
     * 外部订单号
     */
    @NotBlank(message = "outOrderNo 不能为空")
    @JSONField(name = "outOrderNo")
    private String outOrderNo;
}
