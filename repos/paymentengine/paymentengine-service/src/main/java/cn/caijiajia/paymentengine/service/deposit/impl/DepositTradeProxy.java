package cn.caijiajia.paymentengine.service.deposit.impl;

import cn.caijiajia.paymentengine.common.enums.DepositHandleStatusEnum;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositTradeBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeBo;
import cn.caijiajia.paymentengine.repository.manager.IDepositTradeRepository;
import cn.caijiajia.paymentengine.repository.manager.IPayTradeRepository;
import cn.caijiajia.paymentengine.service.common.PCFunctions;
import cn.caijiajia.tradecommon.tradeevent.bo.event.Event;
import cn.caijiajia.tradecommon.tradeevent.service.event.IEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/15 15:02
 */
@Service
public class DepositTradeProxy {

    @Autowired
    private IDepositTradeRepository depositTradeRepository;

    @Autowired
    private IEventService eventService;

    @Autowired
    private PCFunctions pcFunctions;

    @Autowired
    private IPayTradeRepository payTradeRepository;

    public String saveDepositInfoAndEvent(DepositTradeBo depositTradeBo, Event event) {
        String applyNo = depositTradeRepository.insert(depositTradeBo);
        event.setBizSerial(applyNo);
        event.setRelationBizNo(applyNo);
        eventService.saveEvent(event);
        return applyNo;
    }

    public void dealDepositResult(DepositTradeBo depositTradeBo) {
        PayTradeBo payTradeBo = payTradeRepository.getByPayTradeNoOrBizSerial(depositTradeBo.getApplyNo(), "");
        DepositHandleStatusEnum depositHandleStatusEnum = pcFunctions.convertDepositHandleStatus(payTradeBo.getHandleStatus());
        depositTradeRepository.updateHandleStatus(depositTradeBo.getApplyNo(), depositHandleStatusEnum.name(),
                payTradeBo.getHandleDesc(), payTradeBo.getHandleTime(), null);
    }
}
