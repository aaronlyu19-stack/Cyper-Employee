package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.allinchinapay.creditrepay;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019/12/2
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AllInChinaPayCreditCardRepayMemberRegisterReq extends AllInChinaPayCreditCardRepayBaseReq {

    @NotBlank(message = "mobile 不能为空")
    private String mobile;

    @NotBlank(message = "name 不能为空")
    private String name;

    @NotBlank(message = "idNo 不能为空")
    private String idNo;
}
