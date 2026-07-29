package cn.caijiajia.repayengine.service.event;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.enums.HandleStatus;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author houjun
 * @date 2018/6/5 10:04
 */
public interface IEventService {

    String saveEvent(Event event, String operator) throws CjjServerException;

    int saveEvent(Event event) throws CjjServerException;

    void handledEvent(String eventNo, HandleStatus handleStatus, String handleMsg, String operator) throws CjjServerException;

    List<Event> queryNeedHandleEvents(Integer shardingTotal,Integer shardingItem, Date deadlineHandleDate, Long lastEventId, int count);

    void updateEventData(String eventNo, Map<String, String> eventData, String operator);

    int updateEventData(String eventNo, String eventType, Map<String, String> eventData, String operator);

    void handledEventFailureManual(String eventNo) throws CjjServerException;

    /**
     * 此方法专用于D+1日捞取数据场景，非通用实现
     */
    List<Event> queryNeedHandleEvents(Integer shardingTotal, Integer shardingItem, LocalDateTime deadlineHandleDate, Long lastEventId, int count,
                                      int maxEventHandleTimesOnFailed, List handleStatus, List eventTypes);
    /**
     * 此方法为通用实现
     */
    List<Event> queryNeedHandleEventsV2(Integer shardingTotal, Integer shardingItem, LocalDateTime deadlineHandleDate, Long lastEventId, int count,
                                        int maxEventHandleTimesOnFailed, List handleStatus, List eventTypes);

    Event getEventByEventNo(String eventNo);

    List<Event> queryEventsWithJoinRepayApply(Integer shardingTotal, Integer shardingItem, Date deadlineHandleDate,
                                              Long lastEventId, int maxEventHandleTimesOnFailed, int count,
                                              String repayType, String repayWay, List<String> eventTypes,
                                              List<String> handleStatus);
    List<Event> selectByUniqueKey1(String eventNo,String eventType);

    List<Event> selectByUniqueKey2(String bizSerial,String eventType);

    /**
     * 根据业务关联号查某种eventType对应的记录(created_at desc)
     *
     * @param relationBizNo
     * @param eventType
     * @return
     */
    List<Event> getEventByRelationBizNoEventType(String relationBizNo, String eventType);

}
