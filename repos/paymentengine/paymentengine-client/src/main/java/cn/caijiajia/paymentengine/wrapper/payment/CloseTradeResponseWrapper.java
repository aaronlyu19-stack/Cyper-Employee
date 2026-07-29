package cn.caijiajia.paymentengine.wrapper.payment;

import cn.caijiajia.payment.common.resp.CloseTradeResponse;
import cn.caijiajia.paymentengine.wrapper.base.TradeResultBaseWrapper;
import lombok.Getter;
import lombok.Setter;

/**
 * @description 关单响应
 *
 * @date 2021-10-22
 */
@Setter
@Getter
public class CloseTradeResponseWrapper extends TradeResultBaseWrapper {

    public static CloseTradeResponseWrapper closeTradeResponse2Wrapper(CloseTradeResponse closeTradeResponse) {
        CloseTradeResponseWrapper closeTradeResponseWrapper = new CloseTradeResponseWrapper();

        closeTradeResponseWrapper.setCode(closeTradeResponse.getCode());
        closeTradeResponseWrapper.setMessage(closeTradeResponse.getMessage());

        return closeTradeResponseWrapper;
    }

}
