package cn.caijiajia.payment.service.common.event;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.bo.common.event.EventHandleResult;

import java.util.Map;

/**
 * even事件
 *
 * @date 2021-09-15 18:09
 */
public interface IEventHandler {

    Event buildEvent(Map<String,String> eventData,String eventNo, String bizSerial, Integer nextHandleTime);

    EventHandleResult handle(Event event) throws CjjServerException;

}
