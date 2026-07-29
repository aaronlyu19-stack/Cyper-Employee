package cn.caijiajia.paymentengine.consumer;

import cn.caijiajia.paymentengine.domain.bo.consumer.PayNotifyMessageBo;
import cn.caijiajia.paymentengine.service.card.IBindCardBizFlowService;
import cn.caijiajia.paymentengine.service.pay.IPayService;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/01/20 15:31
 */
public class PaymentEngineConsumerTest {

    @Test
    public void receivePayNotify() {
        PaymentEngineConsumer paymentEngineConsumer = new PaymentEngineConsumer();
        IPayService payService = Mockito.mock(IPayService.class);
        paymentEngineConsumer.setPayService(payService);
        paymentEngineConsumer.receivePayNotify("{\"status\":\"cancel\"}");
        PayNotifyMessageBo payNotifyMessageBo = new PayNotifyMessageBo();
        payNotifyMessageBo.setStatus("cancel");
        paymentEngineConsumer.receivePayNotify(payNotifyMessageBo);
        payNotifyMessageBo.setStatus("NOt");
        paymentEngineConsumer.receivePayNotify(payNotifyMessageBo);
    }

    @Test
    public void receiveBindCardResult() {
        PaymentEngineConsumer paymentEngineConsumer = new PaymentEngineConsumer();
        IBindCardBizFlowService bindCardBizFlowService = Mockito.mock(IBindCardBizFlowService.class);

        paymentEngineConsumer.setBindCardBizFlowService(bindCardBizFlowService);
        paymentEngineConsumer.receiveBindCardResult("{\"status\":\"cancel\"}");
        PayNotifyMessageBo payNotifyMessageBo = new PayNotifyMessageBo();
        payNotifyMessageBo.setStatus("cancel");
        paymentEngineConsumer.receiveBindCardResult(payNotifyMessageBo);
    }

}
