package cn.caijiajia.payment.service.common.event;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.domain.bo.common.event.Event;

import java.util.Date;
import java.util.List;

/**
 * event 服务
 *
 * @date 2021-09-16 10:57
 */
public interface IEventService {

    /**
     * 查询当日最早的事件
     * @param eventType 事件类型
     * @param currentDay 当日日期
     * @param extendLikeValue 模糊查询参数
     * @return
     */
    Event getFirstEvent(String eventType,Date currentDay, String extendLikeValue);

    /**
     * 查询最新的事件
     *
     * @param startDate    开始时间
     * @param endDate      结束时间
     * @param handleStatus 处理状态
     * @param eventType    事件类型
     * @param handleType   处理类型
     * @param extendLikeValue   模糊查询参数
     * @return 最新的事件
     */
    Event getLatestEvent(Date startDate, Date endDate, List<String> handleStatus, String eventType, String handleType,String extendLikeValue);


    /**
     * 根据唯一索引（event_no）查询
     *
     * @param eventNo
     * @return
     */
    Event getEventWithBlobsByUniqueKeyEventNo(String eventNo);

    /**
     * 查询当前分片待执行 event 列表
     *
     * @param deadlineHandleDate
     * @param lastEventId
     * @param count
     * @param maxEventHandleTimesOnFailed
     * @param handleStatus
     * @param eventTypes
     * @param shardingTotal
     * @param shardingItem
     * @return
     */
    List<Event> listNeedHandleEvents(Date deadlineHandleDate, Long lastEventId, Integer count, Integer maxEventHandleTimesOnFailed, List<String> handleStatus, List<String> eventTypes, Integer shardingTotal, Integer shardingItem);

    /**
     * 处理 event 执行结果
     *
     * @param eventNo
     * @param handleStatusEnum
     * @param handleMsg
     * @param operNo
     * @throws CjjServerException
     */
    void handledEvent(String eventNo, EventHandleStatusEnum handleStatusEnum, String handleMsg, String operNo) throws CjjServerException;

    /**
     * 新增 event
     *
     * @param event
     * @param operator
     * @return
     */
    int insertEvent(Event event, String operator);

    /**
     * 更新事件
     *
     * @param eventId 事件id
     * @param event   事件
     */
    void updateByPrimaryKeySelective(Long eventId, Event event);

}
