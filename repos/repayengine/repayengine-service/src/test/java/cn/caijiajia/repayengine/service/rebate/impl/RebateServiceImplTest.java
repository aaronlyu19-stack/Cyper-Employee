package cn.caijiajia.repayengine.service.rebate.impl;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.payment.common.resp.MerchPayResultResp;
import cn.caijiajia.repayengine.client.feign.CardClient;
import cn.caijiajia.repayengine.client.feign.PaymentClient;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.rebate.req.MergeRebateBillReq;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * 单测
 *
 * @author: wuqingwu
 * @create: 2024/12/17 14:45
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RebateServiceImplTest {

    @InjectMocks
    private RebateServiceImpl rebateService;
    @Mock
    private PaymentClient paymentClient;
    @Mock
    private CardClient cardClient;

    @Test
    public void repayRebate(){

        Mockito.when(paymentClient.merchPayV2(Mockito.any())).thenReturn(MerchPayResultResp.builder().build());
        Mockito.when(cardClient.getUserRealInfo(Mockito.any())).thenReturn(UserRealInfo.builder().build());
        //触发返现
        rebateService.repayRebate(MergeRebateBillReq.builder().payType(PayType.DEBIT_CARD.name()).build());
    }


}
