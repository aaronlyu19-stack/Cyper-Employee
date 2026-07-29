package cn.caijiajia.paymentengine.service.event.impl;

import cn.caijiajia.paymentengine.common.configuration.PaymentengineConfigs;
import cn.caijiajia.paymentengine.common.constant.EventType;
import cn.caijiajia.paymentengine.common.constant.PaymentengineConstant;
import cn.caijiajia.paymentengine.common.enums.ErrorRspCode;
import cn.caijiajia.paymentengine.common.enums.PayResultCode;
import cn.caijiajia.paymentengine.common.enums.PayTradeHandleStatus;
import cn.caijiajia.paymentengine.domain.bo.pay.PayResultBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeBo;
import cn.caijiajia.paymentengine.repository.manager.IPayTradeRepository;
import cn.caijiajia.paymentengine.service.manage.PayResolverFactory;
import cn.caijiajia.paymentengine.service.pay.IPayResolver;
import cn.caijiajia.paymentengine.util.DateUtil;
import cn.caijiajia.tradecommon.tradeevent.bo.event.Event;
import cn.caijiajia.tradecommon.tradeevent.bo.event.HandleResult;
import cn.caijiajia.tradecommon.tradeevent.bo.event.SelectEventParams;
import cn.caijiajia.tradecommon.tradeevent.service.event.IEventHandler;
import cn.caijiajia.tradecommon.tradeevent.service.event.IEventService;
import cn.caijiajia.tradecommon.tradeutil.Args;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @create 2019-02-12 10:06
 */
@Slf4j
@Service
public class QueryHandler implements IEventHandler {

    @Autowired
    private IPayTradeRepository payTradeRepository;

    @Autowired
    private PayResolverFactory payResolverFactory;

    @Autowired
    private PaymentengineConfigs configs;

    @Autowired
    private IEventService eventService;

    private static final String RETRYMSG = "未获取pay结果，稍后重试";

    public static Event buildEvent() {
        return new Event(EventType.EVENTTYPE_PAYTRADE_QUERY, null, null, null, PaymentengineConstant.SYSTEM_NAME);
    }

    @Override
    public HandleResult handle(Event event) {
        Args.notNull(event, "event");
        Args.notNull(event.getBizSerial(), "bizSerial");
        if (!EventType.EVENTTYPE_PAYTRADE_QUERY.equals(event.getEventType())) {
            throw ExceptionUtils.innerError("当前handler无法处理此类型的事件：" + event.getEventType());
        }
        PayTradeBo payTradeBo = payTradeRepository.getByPayTradeNoOrBizSerial(null, event.getBizSerial());
        if (Objects.isNull(payTradeBo)) {
            throw ExceptionUtils.newServerException(ErrorRspCode.ENTITY_NOT_FOUND, "payTradeBo:" + event.getBizSerial());
        }
        if (PayTradeHandleStatus.isFinalStatus(payTradeBo.getHandleStatus())) {
            log.warn("当前payTrade已为最终状态，忽略处理 event:" + JSONObject.toJSONString(event));
            return HandleResult.success();
        }
        IPayResolver resolver = payResolverFactory.getPayResolver(payTradeBo.getPayBizType());
        PayResultBo payResultBo = resolver.getPayResult(payTradeBo);
        if (PayResultCode.isNotFound(payResultBo.getPayResultCode())) {
            PaymentengineConfigs.PayTradeTimeoutLimit payTradeTimeoutLimit = configs.getPayTradeTimeoutLimit();
            long payTradeHandleTimeLimit = payTradeTimeoutLimit.getPayTradeTimeoutLimit(payTradeBo.getPayBizType());
            long minutes = DateUtil.differMinutes(payTradeBo.getHandleTime(), new Date());
            if (minutes > payTradeHandleTimeLimit) {
                List<Event> list = eventService.selectByParams(SelectEventParams.builder().relationBizNo(payTradeBo.getPayTradeNo()).eventType(EventType.EVENTTYPE_PAYTRADE_COMPENSATE).build());
                if (CollectionUtils.isEmpty(list)) {
                    payResultBo.setPayResultCode(PayResultCode.FAILURE);
                    payResultBo.setMessage("未获取结果，且无补偿event，失败");
                    resolver.dealPayResult(payResultBo);
                    return HandleResult.success("未获取结果，且无补偿event，失败");
                }
            }
            return HandleResult.retry(RETRYMSG, null);
        } else {
            if (PayResultCode.isProcessing(payResultBo.getPayResultCode())) {
                return HandleResult.retry(RETRYMSG, null);
            } else {
                resolver.dealPayResult(payResultBo);
                return HandleResult.success();
            }
        }
    }

    @Override
    public String getEventType() {
        return EventType.EVENTTYPE_PAYTRADE_QUERY;
    }
}
