package cn.caijiajia.paymentengine.feign;

import cn.caijiajia.paymentengine.wrapper.payment.CardBinWrapper;
import cn.caijiajia.paymentengine.wrapper.payment.CloseTradeRequestWrapper;
import cn.caijiajia.paymentengine.wrapper.payment.CloseTradeResponseWrapper;

/**
 * @version 1.0.0
 * @date 2021/10/12
 */
public interface IPaymentClient {
    CardBinWrapper getCardBin(String cardNo);

    /**
     * 关单接口
     *
     * @param closeTradeRequestWrapper
     * @return
     */
    CloseTradeResponseWrapper closeTrade(CloseTradeRequestWrapper closeTradeRequestWrapper);

}
