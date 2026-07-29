package cn.caijiajia.paymentengine.service.event.impl;

import cn.caijiajia.paymentengine.common.constant.EventType;
import cn.caijiajia.paymentengine.common.constant.PaymentengineConstant;
import cn.caijiajia.paymentengine.common.enums.ErrorRspCode;
import cn.caijiajia.paymentengine.common.enums.PayResultCode;
import cn.caijiajia.paymentengine.common.enums.PayTradeHandleStatus;
import cn.caijiajia.paymentengine.domain.bo.pay.PayParams;
import cn.caijiajia.paymentengine.domain.bo.pay.PayResultBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeBo;
import cn.caijiajia.paymentengine.repository.manager.IPayTradeRepository;
import cn.caijiajia.paymentengine.service.manage.PayResolverFactory;
import cn.caijiajia.paymentengine.service.pay.IPayResolver;
import cn.caijiajia.tradecommon.tradeevent.bo.event.Event;
import cn.caijiajia.tradecommon.tradeevent.bo.event.HandleResult;
import cn.caijiajia.tradecommon.tradeevent.service.event.IEventHandler;
import cn.caijiajia.tradecommon.tradeutil.Args;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.SocketTimeoutException;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @create 2019-02-12 16:12
 */
@Service
@Slf4j
public class CompensateHandler implements IEventHandler {

    @Autowired
    private IPayTradeRepository payTradeRepository;

    @Autowired
    private PayResolverFactory payResolverFactory;

    public static Event buildEvent(String payTradeNo) {
        return new Event(EventType.EVENTTYPE_PAYTRADE_COMPENSATE, null, IDUtils.genUUID(), payTradeNo, PaymentengineConstant.SYSTEM_NAME);
    }

    @Override
    public HandleResult handle(Event event) {
        Args.notNull(event, "event");
        Args.notNull(event.getBizSerial(), "bizSerial");
        if (!EventType.EVENTTYPE_PAYTRADE_COMPENSATE.equals(event.getEventType())) {
            throw ExceptionUtils.innerError("当前handler无法处理此类型的事件：" + event.getEventType());
        }
        PayTradeBo payTradeBo = payTradeRepository.getByPayTradeNoOrBizSerial(null, event.getRelationBizNo());
        if (Objects.isNull(payTradeBo)) {
            throw ExceptionUtils.newServerException(ErrorRspCode.ENTITY_NOT_FOUND, "payTradeBo:" + event.getBizSerial());
        }
        if (PayTradeHandleStatus.isFinalStatus(payTradeBo.getHandleStatus())) {
            log.warn("当前已为最终状态，忽略处理 event:" + JSONObject.toJSONString(event));
            return HandleResult.success();
        }
        IPayResolver resolver = payResolverFactory.getPayResolver(payTradeBo.getPayBizType());
        PayResultBo payResultBo = resolver.getPayResult(payTradeBo);
        if (PayResultCode.isNotFound(payResultBo.getPayResultCode())) {
            try {
                resolver.pay(PayParams.builder().payInfo(payTradeBo.getPayInfo()).payTradeNo(payTradeBo.getPayTradeNo()).build());
            } catch (Exception e) {
                if (e.getCause() instanceof SocketTimeoutException) {
                    return HandleResult.retry("请求超时，下次重试", null);
                } else {
                    log.error("event pay异常eventNo:" + event.getEventNo() + ";mesg:" + e.getMessage());
                }
            }
        }
        return HandleResult.success();
    }

    @Override
    public String getEventType() {
        return EventType.EVENTTYPE_PAYTRADE_COMPENSATE;
    }
}
