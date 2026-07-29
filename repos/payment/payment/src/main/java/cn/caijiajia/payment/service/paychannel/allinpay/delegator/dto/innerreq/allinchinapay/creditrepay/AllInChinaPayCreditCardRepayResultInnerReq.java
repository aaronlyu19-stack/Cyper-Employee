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
public class AllInChinaPayCreditCardRepayResultInnerReq extends AllInChinaPayCreditCardRepayBaseInnerReq {

    /**
     * 会员Id
     */
    @NotBlank(message = "merchantId 不能为空")
    @JSONField(name = "memberId")
    private String memberId;

    /**
     * 外部订单号
     */
    @NotBlank(message = "outOrderNo 不能为空")
    @JSONField(name = "outOrderNo")
    private String outOrderNo;
}
