package cn.caijiajia.paymentengine.service.resolver;

import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeBo;
import cn.caijiajia.paymentengine.repository.manager.IPayTradeRepository;
import cn.caijiajia.tradecommon.tradeevent.bo.event.Event;
import cn.caijiajia.tradecommon.tradeevent.service.event.IEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author wuxiaoxing
 * @create 2019-02-12 15:41
 */
@Service
@Transactional(rollbackFor = Exception.class, transactionManager = "paymentengineTransactionManager")
public class PayTradeProxy {

    @Autowired
    private IEventService eventService;

    @Autowired
    private IPayTradeRepository payTradeRepository;

    public String savePayTradeAndEvent(PayTradeBo payTradeBo, Event event) {
        String payTradeNo = payTradeRepository.insert(payTradeBo);
        event.setBizSerial(payTradeNo);
        event.setRelationBizNo(payTradeNo);
        eventService.saveEvent(event);
        return payTradeNo;
    }
}
