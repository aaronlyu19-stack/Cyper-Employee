package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.repository.dto.TEvent;
import cn.caijiajia.payment.repository.dto.TEventExample;
import cn.caijiajia.payment.repository.manager.master.IEventRepository;
import cn.caijiajia.payment.repository.master.TEventMapper;
import cn.caijiajia.payment.util.CollectionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * event 操作
 *
 * @date 2021-09-16 10:11
 */
@Repository
public class EventRepositoryImpl implements IEventRepository {

    @Autowired
    private TEventMapper tEventMapper;

    @Override
    public TEvent getFirstEvent(String eventType, Date currentDay, String extendLikeValue) {
        Args.notBlank(eventType, "eventType");
        Args.notNull(currentDay, "currentDay");
        TEventExample example = new TEventExample();
        TEventExample.Criteria criteria = example.createCriteria()
                .andEventTypeEqualTo(eventType)
                .andCreateAtGreaterThanOrEqualTo(currentDay);
        if(StringUtils.isNotBlank(extendLikeValue)){
            criteria.andEventDataJsonStrLike(extendLikeValue);
        }
        example.setOrderByClause("create_at asc limit 1");
        List<TEvent> tEventList = tEventMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isNotEmpty(tEventList)) {
            return tEventList.get(0);
        }
        return null;
    }

    @Override
    public TEvent getLatestEvent(Date startDate, Date endDate, List<String> handleStatus, String eventType,
                                 String handleType,String extendLikeValue) {
        Args.notNull(startDate, "startDate");
        Args.notNull(endDate, "endDate");
        Args.notEmpty(handleStatus, "handleStatus");
        Args.notBlank(eventType, "eventType");
        Args.notBlank(handleType, "handleType");
        TEventExample example = new TEventExample();
        TEventExample.Criteria criteria = example.createCriteria()
                .andEventTypeEqualTo(eventType)
                .andHandleTypeEqualTo(handleType)
                .andHandleStatusIn(handleStatus)
                .andCreateAtBetween(startDate, endDate);
        if(StringUtils.isNotBlank(extendLikeValue)){
            criteria.andEventDataJsonStrLike(extendLikeValue);
        }
        example.setOrderByClause("create_at desc limit 1");
        List<TEvent> tEventList = tEventMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isNotEmpty(tEventList)) {
            return tEventList.get(0);
        }
        return null;
    }

    @Override
    public TEvent getEventWithBlobsByUniqueKeyEventNo(String eventNo) {
        Args.notNull(eventNo, "eventNo");

        TEventExample example = new TEventExample();
        example.createCriteria()
                .andEventNoEqualTo(eventNo);
        List<TEvent> tEvents = tEventMapper.selectByExampleWithBLOBs(example);

        if (CollectionUtil.isEmpty(tEvents)) {
            return null;
        } else if (tEvents.size() > 1) {
            throw new CjjServerException(ErrorRspCodeEnum.EVENT_UNIQUE_KEY_MUL_DATA_ERROR.getCode(), ErrorRspCodeEnum.EVENT_UNIQUE_KEY_MUL_DATA_ERROR.getMsg());
        }
        return tEvents.get(0);
    }

    @Override
    public List<TEvent> listNeedHandleEvents(Date deadlineHandleDate, Long lastEventId, Integer count, Integer maxEventHandleTimesOnFailed, List<String> handleStatus, List<String> eventTypes, Integer shardingTotal, Integer shardingItem) {
        Args.notNull(deadlineHandleDate, "deadlineHandleDate");
        Args.notNull(lastEventId, "lastEventId");
        Args.notNull(count, "count");
        Args.notNull(maxEventHandleTimesOnFailed, "maxEventHandleTimesOnFailed");
        Args.notEmpty(handleStatus, "handleStatus");
        Args.notEmpty(eventTypes, "eventTypes");
        Args.notNull(shardingTotal, "shardingTotal");
        Args.notNull(shardingItem, "shardingItem");

        List<TEvent> handleEventList = tEventMapper.listNeedHandleEvents(deadlineHandleDate, lastEventId, count, maxEventHandleTimesOnFailed, handleStatus, eventTypes, shardingTotal, shardingItem);

        return handleEventList;
    }

    @Override
    public int updateByPrimaryKeySelective(Long eventId, TEvent updateTEvent) {
        Args.notNull(eventId, "eventId");
        Args.notNull(updateTEvent, "updateTEvent");

        TEventExample example = new TEventExample();
        example.createCriteria()
                .andIdEqualTo(eventId);

        return tEventMapper.updateByExampleSelective(updateTEvent, example);
    }

    @Override
    public int deleteByPrimaryKeyAndHandleStatus(Long eventId, EventHandleStatusEnum eventHandleStatusEnum) {
        Args.notNull(eventId, "eventId");
        Args.notNull(eventHandleStatusEnum, "eventHandleStatusEnum");

        TEventExample example = new TEventExample();
        example.createCriteria()
                .andIdEqualTo(eventId)
                .andHandleStatusEqualTo(eventHandleStatusEnum.toString());

        return tEventMapper.deleteByExample(example);
    }

    @Override
    public int insertSelective(TEvent tEvent) {
        Args.notNull(tEvent, "tEvent");
        Args.notBlank(tEvent.getEventNo(), "eventNo");
        Args.notBlank(tEvent.getEventType(), "eventType");
        Args.notBlank(tEvent.getEventDataJsonStr(), "eventDataJsonStr");
        Args.notBlank(tEvent.getHandleStatus(), "handleStatus");

        return tEventMapper.insertSelective(tEvent);
    }
}
