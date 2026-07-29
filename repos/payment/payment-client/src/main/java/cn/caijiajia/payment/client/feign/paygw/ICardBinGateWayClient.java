package cn.caijiajia.payment.client.feign.paygw;

import cn.caijiajia.payment.client.wrapper.paygw.CardBinGateWayReq;
import cn.caijiajia.payment.client.wrapper.paygw.CardBinGateWayResp;

/**
 * 封装 卡bin业务 和 paygw 的交互
 *
 * @date 2021-09-24
 */
public interface ICardBinGateWayClient {

    /**
     * 卡bin查询
     *
     * @param cardBinGateWayReq
     * @return
     */
    CardBinGateWayResp queryCardBin(CardBinGateWayReq cardBinGateWayReq);


}
