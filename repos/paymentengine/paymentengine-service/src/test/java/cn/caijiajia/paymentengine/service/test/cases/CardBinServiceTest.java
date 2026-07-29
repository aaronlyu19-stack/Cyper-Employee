package cn.caijiajia.paymentengine.service.test.cases;

import cn.caijiajia.paymentengine.feign.ICardClient;
import cn.caijiajia.paymentengine.feign.IPaymentClient;
import cn.caijiajia.paymentengine.service.cardbin.impl.CardBinServiceImpl;
import cn.caijiajia.paymentengine.wrapper.card.CardBinWrapper;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/01/13 17:48
 */
public class CardBinServiceTest {
    private CardBinServiceImpl cardBinService = new CardBinServiceImpl();


    @Test
    public void getCardBin() {
        CardBinWrapper cardBinWrapper = new CardBinWrapper();
        cardBinWrapper.setCardBin("cardBin");
        ICardClient cardClient = Mockito.mock(ICardClient.class);
        Mockito.when(cardClient.getCardBin(Mockito.anyString(),Mockito.anyString(),Mockito.anyBoolean())).thenReturn(cardBinWrapper);
        IPaymentClient paymentClient = Mockito.mock(IPaymentClient.class);
        Mockito.when(paymentClient.getCardBin(Mockito.anyString())).thenReturn(null);
        cardBinService.setCardClient(cardClient);
        cardBinService.setPaymentClient(paymentClient);
        cardBinService.getCardBin("cardNo");
        cardBinService.getCardBin("cardNo","cardType",false);
    }

}
