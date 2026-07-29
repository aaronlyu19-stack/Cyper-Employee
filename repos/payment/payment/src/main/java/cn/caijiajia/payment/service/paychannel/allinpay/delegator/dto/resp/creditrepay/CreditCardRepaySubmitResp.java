package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay;

import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base.AllInPayWithBizCodeBaseResp;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liMingLiang
 * @date 2019-11-22
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CreditCardRepaySubmitResp extends AllInPayWithBizCodeBaseResp {

    /**
     * 银行流水
     */
    private String voucherNo;
}
