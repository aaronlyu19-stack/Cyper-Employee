package cn.caijiajia.payment.service.common.factory;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.service.SupportEventHandler;
import cn.caijiajia.payment.service.common.event.IEventHandler;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 根据 eventType 映射对应的 event handler
 *
 * @date 2021-09-15 15:04
 */
@Service
public class EventHandlerFactory {

    @Autowired
    private List<IEventHandler> eventHandlerList;

    public IEventHandler getEventHandler(EventHandlerTypeEnum eventHandlerTypeEnum) {
        Args.notNull(eventHandlerTypeEnum, "eventHandlerTypeEnum");

        List<IEventHandler> eventHandlerList = this.eventHandlerList.stream()
                .filter(eventHandler -> {
                    Class<? extends IEventHandler> aClass = eventHandler.getClass();

                    return aClass.isAnnotationPresent(SupportEventHandler.class)
                            && aClass.getAnnotation(SupportEventHandler.class).value().equals(eventHandlerTypeEnum);
                })
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(eventHandlerList)) {
            throw new CjjServerException(ErrorResponseConstants.SYSTEM_ERROR_SERVICE_NOT_IMPL_CODE, ErrorResponseConstants.SYSTEM_ERROR_SERVICE_NOT_IMPL_MSG);
        } else if (eventHandlerList.size() > 1) {
            throw new CjjServerException(ErrorResponseConstants.SYSTEM_ERROR_MUL_SERVICE_IMPL_CODE, ErrorResponseConstants.SYSTEM_ERROR_MUL_SERVICE_IMPL_MSG);
        } else {
            return eventHandlerList.get(0);
        }
    }
}
