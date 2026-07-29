package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardApplyBo;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardConfirmBo;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardResult;
import cn.caijiajia.paymentengine.domain.bo.card.TryBindCardParams;
import cn.caijiajia.paymentengine.service.performer.impl.PaymentBindCardPerformerImpl;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/02/21 15:35
 */
public class CommonChannelBindCardServiceImplTest {

    private CommonChannelBindCardServiceImpl commonChannelBindCardServiceImpl = new CommonChannelBindCardServiceImpl();


//    @Test
    public void test(){
        PaymentBindCardPerformerImpl paymentBindCardPerformer = Mockito.mock(PaymentBindCardPerformerImpl.class);
        Mockito.when(paymentBindCardPerformer.tryBindCard(Mockito.any(TryBindCardParams.class))).thenReturn(BindCardResult.builder().build());
        Mockito.when(paymentBindCardPerformer.confirmBindCard(Mockito.any(TryBindCardParams.class))).thenReturn(BindCardResult.builder().build());
//        commonChannelBindCardServiceImpl.setPaymentBindCardPerformer(paymentBindCardPerformer);

        commonChannelBindCardServiceImpl.tryBindCard(BindCardApplyBo.builder().transChannel(TransChannelEnum.PAYMENT).build());
        commonChannelBindCardServiceImpl.confirmBindCard(BindCardConfirmBo.builder().transChannel(TransChannelEnum.PAYMENT).build());
    }
}
