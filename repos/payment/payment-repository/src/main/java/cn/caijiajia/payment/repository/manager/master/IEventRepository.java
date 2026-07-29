package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.repository.dto.TEvent;

import java.util.Date;
import java.util.List;

/**
 * event操作
 *
 * @date 2021-09-16 10:08d
 */
public interface IEventRepository {

    /**
     * 查询当日最早的事件
     *
     * @param eventType
     * @param currentDay
     * @param extendLikeValue
     * @return
     */
    TEvent getFirstEvent(String eventType, Date currentDay, String extendLikeValue);

    /**
     * 查询最新的事件
     *
     * @param startDate       开始时间
     * @param endDate         结束时间
     * @param handleStatus    处理状态
     * @param eventType       事件类型
     * @param handleType      处理类型
     * @param extendLikeValue 模糊查询参数
     * @return 最新的事件
     */
    TEvent getLatestEvent(Date startDate, Date endDate, List<String> handleStatus, String eventType,
                          String handleType, String extendLikeValue);

    /**
     * 根据唯一索引（event_noe）查询
     *
     * @param eventNo
     * @return
     */
    TEvent getEventWithBlobsByUniqueKeyEventNo(String eventNo);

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
    List<TEvent> listNeedHandleEvents(Date deadlineHandleDate, Long lastEventId, Integer count, Integer maxEventHandleTimesOnFailed, List<String> handleStatus, List<String> eventTypes, Integer shardingTotal, Integer shardingItem);

    /**
     * 主键更新值非空列
     *
     * @param eventId
     * @param updateTEvent
     * @return
     */
    int updateByPrimaryKeySelective(Long eventId, TEvent updateTEvent);

    /**
     * 主键 + event执行状态 删除
     *
     * @param eventId
     * @param eventHandleStatusEnum
     * @return
     */
    int deleteByPrimaryKeyAndHandleStatus(Long eventId, EventHandleStatusEnum eventHandleStatusEnum);

    /**
     * insert event
     *
     * @param tEvent
     * @return
     */
    int insertSelective(TEvent tEvent);

}
