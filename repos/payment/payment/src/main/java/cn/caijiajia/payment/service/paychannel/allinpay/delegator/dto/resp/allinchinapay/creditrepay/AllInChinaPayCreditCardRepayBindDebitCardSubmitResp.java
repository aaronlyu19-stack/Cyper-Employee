package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay;

import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base.AllInPayBaseResp;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liMingLiang
 * @date 2019/12/2
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AllInChinaPayCreditCardRepayBindDebitCardSubmitResp extends AllInPayBaseResp {

    /**
     * 页面
     */
    private String data;
}
