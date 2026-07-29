package cn.caijiajia.lendengine.service.impl.event.handler;

import cn.caijiajia.lendengine.service.event.handler.IEventHandler;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author bitkylin
 */
@Component
public class EventHandlerFactory {

    private static final Map<String, IEventHandler> HANDLER_MAP = Maps.newConcurrentMap();

    /**
     * @param baseEventHandlers
     */
    public EventHandlerFactory(List<BaseEventHandler> baseEventHandlers) {
        baseEventHandlers.stream().forEach(match -> HANDLER_MAP.put(match.getEventType(), match));
    }

    public IEventHandler getEventHandler(String eventType) {
        Args.notNull(eventType, "eventType");
        IEventHandler handler = HANDLER_MAP.get(eventType);
        if (handler == null) {
            throw ExceptionUtils.innerError("没有找到事件类型为" + eventType + "的处理类。");
        }
        return handler;
    }
}
