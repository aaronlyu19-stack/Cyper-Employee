package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.innerreq.allinchinapay.creditrepay;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/12/2
 */
@Data
public class AllInChinaPayCreditCardRepayBaseInnerReq {

    /**
     * 交易号
     */
    @NotBlank(message = "tradeNo 不能为空")
    @JSONField(name = "tradeNo")
    private String tradeNo;

    /**
     * 交易时间
     */
    @NotNull(message = "tradeTime 不能为空")
    @JSONField(name = "tradeTime", format = "yyyy-MM-dd HH:mm:ss")
    private Date tradeTime;

    /**
     * 商户号
     */
    @NotBlank(message = "merchantId 不能为空")
    @JSONField(name = "merchantId")
    private String merchantId;
}
