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
public class CreditCardRepayResultResp extends AllInPayWithBizCodeBaseResp {

    /**
     * 银行流水
     */
    private String voucherNo;

    /**
     * 还款通查询接口返回状态
     */
    private String orderStatus;

    /**
     * 还款通查询接口返回状态-描述
     */
    private String orderStatusDesc;
}
