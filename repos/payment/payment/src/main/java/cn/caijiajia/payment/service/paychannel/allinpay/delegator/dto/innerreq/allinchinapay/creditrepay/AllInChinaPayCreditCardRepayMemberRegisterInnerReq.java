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
public class AllInChinaPayCreditCardRepayMemberRegisterInnerReq extends AllInChinaPayCreditCardRepayBaseInnerReq {

    /**
     * 用户手机号
     */
    @NotBlank(message = "mobile 不能为空")
    @JSONField(name = "mobile")
    private String mobile;

    /**
     * 姓名
     */
    @NotBlank(message = "custName 不能为空")
    @JSONField(name = "custName")
    private String name;
    /**
     * 身份证号
     */
    @NotBlank(message = "custIdNo 不能为空")
    @JSONField(name = "custIdNo")
    private String idNo;
}
