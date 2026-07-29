package cn.caijiajia.lendengine.service.event;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.constant.HandleStatus;

import java.util.Date;
import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/6/5 10:04
 * @Description:
 */
public interface IEventService {

    String saveEvent(Event event, String operator) throws CjjServerException;

    void handledEvent(String eventNo, HandleStatus handleStatus, String handleMsg, String operator) throws CjjServerException;

    List<Event> queryNeedHandleEvents(Date deadlineHandleDate, Long lastEventId, int count);

    List<Event> queryNeedHandleEvents(QueryEventParams queryEventParams);

    Event queryEventByPrimaryKey(Long id);

    List<Event> queryEventsByEventIds(List<Long> eventIds);

    Event queryEventByBizSerial(String bizSerial, String suffix);


}
