package cn.caijiajia.repayengine.service.impl.event.handler;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.event.EventType;
import cn.caijiajia.repayengine.service.event.handler.HandleResult;
import cn.caijiajia.repayengine.service.event.handler.IEventHandler;
import cn.caijiajia.repayengine.service.impl.event.compensate.CompensateHandlerEnum;
import cn.caijiajia.repayengine.service.impl.event.compensate.CompensateHandlerStrategy;
import cn.caijiajia.repayengine.util.Args;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Enums;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 公共异步补偿
 *
 * @author liMingLiang
 * @date 2020/11/30
 */
@Slf4j
@Service
public class CommonCompensateHandler implements IEventHandler {

    private static final RELog RE_LOG = RELog.of(log);
    private static final String HANDLER_TYPE = "handlerType";
    private static final String KEY_INPUT = "input";

    @Autowired
    private CompensateHandlerStrategy handlerStrategy;

    public static Event buildEvent(CompensateHandlerEnum compensateHandlerEnum, Object obj, String bizSerial) {
        Args.notNull(bizSerial, "bizSerial");
        return new Event(EventType.EVENTTYPE_COMMON_COMPENSATE, buildEventData(compensateHandlerEnum, obj), bizSerial, bizSerial);
    }

    private static Map<String, String> buildEventData(CompensateHandlerEnum compensateHandlerEnum, Object obj) {
        Map<String, String> map = Maps.newHashMap();
        map.put(KEY_INPUT, JSON.toJSONString(obj));
        map.put(HANDLER_TYPE, compensateHandlerEnum.name());
        return map;
    }

    @Override
    public HandleResult handle(Event event) {
        Args.notNull(event, "event");
        if (!EventType.EVENTTYPE_COMMON_COMPENSATE.equals(event.getEventType())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR, "当前handler无法处理此类型的事件：" + event.getEventType());
        }
        CompensateHandlerEnum handlerEnum = Enums.getIfPresent(CompensateHandlerEnum.class, event.getEventData().get(HANDLER_TYPE)).orNull();
        Object obj = JSON.parseObject(event.getEventData().get(KEY_INPUT), handlerEnum.getClz());
        try {
            handlerStrategy.handle(handlerEnum, obj);
            return HandleResult.success();
        } catch (Exception e) {
            RE_LOG.warn(e, "CommonCompensateHandler处理发生异常 : " + handlerEnum.getCaption());
            return HandleResult.fail(e.getMessage());
        }
    }
}
