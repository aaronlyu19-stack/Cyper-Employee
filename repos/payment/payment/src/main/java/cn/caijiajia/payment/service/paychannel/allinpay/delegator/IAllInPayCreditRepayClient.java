package cn.caijiajia.payment.service.paychannel.allinpay.delegator;

import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.CreditCardRepayResultReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.CreditCardRepaySubmitReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay.CreditCardRepayResultResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay.CreditCardRepaySubmitResp;

/**
 * @author liMingLiang
 * @date 2019-11-22
 */
public interface IAllInPayCreditRepayClient {

    /**
     * 信用卡交易提交
     */
    CreditCardRepaySubmitResp creditCardRepaySubmit(CreditCardRepaySubmitReq req);

    /**
     * 信用卡交易结果查询
     */
    CreditCardRepayResultResp creditCardRepayResult(CreditCardRepayResultReq req);
}
