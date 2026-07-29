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
public class AllInChinaPayCreditCardRepayBindDebitCardInnerReq extends AllInChinaPayCreditCardRepayBaseInnerReq {

    /**
     * 会员Id
     */
    @NotBlank(message = "memberId 不能为空")
    @JSONField(name = "memberId")
    private String memberId;

    /**
     * 银行卡卡号
     */
    @NotBlank(message = "bankCardNo 不能为空")
    @JSONField(name = "bankCardNo")
    private String debitCardNo;

    /**
     * 用户手机号
     */
    @NotBlank(message = "mobile 不能为空")
    @JSONField(name = "mobile")
    private String mobile;

    /**
     * 返回前端页面路径
     */
    @NotBlank(message = "frontUrl 不能为空")
    @JSONField(name = "frontUrl")
    private String frontUrl;
}
