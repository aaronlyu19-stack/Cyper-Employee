package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.ValidationResultStatus;
import cn.caijiajia.payment.common.resp.ValidationResultResp;
import cn.caijiajia.paymentengine.common.request.NoCodeBindCardReq;
import cn.caijiajia.paymentengine.domain.context.NoCodeBindCardContext;
import cn.caijiajia.paymentengine.feign.impl.PaymentValidationClient;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/08/13 20:28
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class NoCodeBindCardP500010ServiceImplTest {

    @InjectMocks
    private NoCodeBindCardP500010ServiceImpl noCodeBindCardP500010Service;
    @Mock
    private PaymentValidationClient paymentValidationClient;



    @Test
    public void jtest(){
        Mockito.when(paymentValidationClient.cardValidationNotException(Mockito.any())).thenReturn(ValidationResultResp.builder().status(ValidationResultStatus.SUCCESS).build());
        noCodeBindCardP500010Service.process(NoCodeBindCardContext.builder().noCodeBindCardReq(NoCodeBindCardReq.builder().cardType(CardTypeEnum.DEBIT).build()).build());

    }
}
