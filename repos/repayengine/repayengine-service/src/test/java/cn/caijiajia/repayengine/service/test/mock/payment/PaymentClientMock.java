package cn.caijiajia.repayengine.service.test.mock.payment;

import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.req.PaymentCipherReq;
import cn.caijiajia.payment.common.resp.AppPayTransResp;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import cn.caijiajia.repayengine.service.impl.repay.function.RepaymentHelper;
import com.google.common.collect.Lists;
import org.mockito.Mockito;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/7/6
 */

public class PaymentClientMock {

    private static final int MAX_AMOUNT = 100000;

    public static void stab(RepaymentHelper repaymentHelper) {
        Mockito.when(repaymentHelper.getSplitAmountV2(Mockito.any(), Mockito.any(), Mockito.anyInt(), Mockito.any())).thenAnswer(mock -> {
            int amount = mock.getArgument(2);
            List<Integer> amountList = Lists.newArrayList();
            while (amount > 0) {
                if (amount - MAX_AMOUNT >= 0) {
                    amountList.add(MAX_AMOUNT);
                } else {
                    amountList.add(amount);
                }
                amount -= MAX_AMOUNT;
            }
            return amountList;
        });
    }

    public static void stab(PaymentFeignClient paymentFeignClient) {
        Mockito.when(paymentFeignClient.userPay(Mockito.any())).thenAnswer(mock -> {
            PaymentCipherReq req = mock.getArgument(0);
            return PaymentResultResp.builder().result(TransResultStatus.UNKNOWN).build();
        });

        Mockito.when(paymentFeignClient.getPaymentResult(Mockito.any())).thenAnswer(mock -> {
            String bizSerial = mock.getArgument(0);
            return PaymentResultResp.builder()
                    .result(TransResultStatus.SUCCESS)
                    .message("payment测试扣款结果描述")
                    .merchSerial("test_merchSerial")
                    .thirdPartySerial("test_thirdPartySerial")
                    .transSerial("test_transSerial")
                    .channels(Lists.newArrayList("testPaymentChannel"))
                    .appPayInfo(AppPayTransResp.builder()
                            .subAppPayChannel("testPayment-subAppPayChannel")
                            .build())
                    .build();
        });
    }
}
