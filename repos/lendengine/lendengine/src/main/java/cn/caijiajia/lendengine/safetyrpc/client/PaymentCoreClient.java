package cn.caijiajia.lendengine.safetyrpc.client;

import cn.caijiajia.paymentcore.common.req.DepositReq;
import cn.caijiajia.paymentcore.common.resp.DepositResp;
import cn.caijiajia.paymentcore.feignclient.DepositTradeFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author limingliang
 */
@Component
public class PaymentCoreClient {

    @Autowired
    private DepositTradeFeignClient depositTradeRpc;

    public DepositResp submitDeposit(DepositReq depositReq) {
        return depositTradeRpc.submitDeposit(depositReq);
    }
}
