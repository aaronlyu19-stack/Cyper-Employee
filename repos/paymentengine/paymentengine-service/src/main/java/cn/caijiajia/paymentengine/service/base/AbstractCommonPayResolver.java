package cn.caijiajia.paymentengine.service.base;

import cn.caijiajia.paymentengine.common.enums.PayResultCode;
import cn.caijiajia.paymentengine.common.enums.PayTradeHandleStatus;
import cn.caijiajia.paymentengine.domain.bo.pay.*;
import cn.caijiajia.paymentengine.service.common.PCFunctions;
import cn.caijiajia.paymentengine.service.event.impl.CompensateHandler;
import cn.caijiajia.paymentengine.service.event.impl.QueryHandler;
import cn.caijiajia.paymentengine.service.pay.IPayResolver;
import cn.caijiajia.paymentengine.service.resolver.PayTradeProxy;
import cn.caijiajia.tradecommon.tradeevent.bo.event.Event;
import cn.caijiajia.tradecommon.tradeevent.service.event.IEventService;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.SocketTimeoutException;

/**
 * @author wuxiaoxing
 * @create 2019-02-12 19:21
 */
@Service
@Slf4j
public abstract class AbstractCommonPayResolver implements IPayResolver {

    @Autowired
    private PayTradeProxy payTradeProxy;

    @Autowired
    private IEventService eventService;

    @Autowired
    protected PCFunctions pcFunctions;

    @Override
    public PayTradeOutput submit(PayInput payInput) {
        String payTradeNo = saveNewPayTradeAndEvent(payInput);
        PayResultBo payResultBo;
        try {
            payResultBo = this.pay(PayParams.builder().amount(payInput.getAmount()).payInfo(payInput.getPayInfo()).payTradeNo(payTradeNo).build());
        } catch (Exception e) {
            if (e.getCause() instanceof SocketTimeoutException) {
                log.warn("请求超时，event重试补偿，payTradeNo ：" + payTradeNo);
                Event event = CompensateHandler.buildEvent(payTradeNo);
                eventService.saveEvent(event);
            } else {
                log.error("pay submit 异常 payTradeNo：" + payTradeNo, e);
            }
            payResultBo = PayResultBo.builder().payResultCode(PayResultCode.PROCESSING).payTradeNo(payTradeNo).message(e.getMessage()).build();
        }
        return this.dealPayResult(payResultBo);
    }

    @Override
    public String genPayTradeNo(PayInput payInput) {
        return IDUtils.genUUID();
    }

    private String saveNewPayTradeAndEvent(PayInput payInput) {
        PayTradeBo payTradeBo = new PayTradeBo();
        BeanUtils.copyProperties(payInput, payTradeBo);
        payTradeBo.setPayBizType(payInput.getPayBizType().name());
        payTradeBo.setHandleStatus(PayTradeHandleStatus.INIT);
        payTradeBo.setExtField(payInput.getExtend());
        payTradeBo.setPayTradeNo(this.genPayTradeNo(payInput));
        Event event = QueryHandler.buildEvent();
        return payTradeProxy.savePayTradeAndEvent(payTradeBo, event);
    }

    @Override
    public PayTradeOutput dealPayResult(PayResultBo payResultBo) {
        if (PayResultCode.isNotFound(payResultBo.getPayResultCode())) {
            payResultBo.setPayResultCode(PayResultCode.PROCESSING);
        }
        return pcFunctions.updateStatusAndReturnOutput(payResultBo);
    }
}
