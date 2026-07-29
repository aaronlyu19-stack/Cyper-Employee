package cn.caijiajia.repayengine.service.test.mock.paymentcore;

import cn.caijiajia.paymentcore.common.constant.PayTradeHandleStatus;
import cn.caijiajia.paymentcore.common.req.PayReq;
import cn.caijiajia.paymentcore.common.req.PayResultReq;
import cn.caijiajia.paymentcore.common.resp.PayTradeResp;
import cn.caijiajia.paymentcore.feignclient.PayFeignClient;
import com.alibaba.fastjson.JSONObject;
import org.mockito.Mockito;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/26 16:08
 **/
public class PaymentCoreClientMock {

    public static void stab(PayFeignClient payFeignClient) {
        Mockito.when(payFeignClient.submit(Mockito.any())).thenAnswer(mock -> {
            PayReq payReq = mock.getArgument(0);
            return PayTradeResp.builder().handleStatus(PayTradeHandleStatus.PROCESSING).submitTradeNo(payReq.getBizSerial()).payDigest(new JSONObject()).build();
        });
        Mockito.when(payFeignClient.payResult(Mockito.any())).thenAnswer(mock -> {
            PayResultReq payResultReq = mock.getArgument(0);
            return PayTradeResp.builder().handleStatus(PayTradeHandleStatus.SUCCESS).submitTradeNo(payResultReq.getBizSerial()).payDigest(new JSONObject()).build();
        });
    }
}
