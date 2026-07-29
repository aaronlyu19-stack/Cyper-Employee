package cn.caijiajia.repayengine.service.job;

import cn.caijiajia.repayengine.common.enums.HandleStatus;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.event.EventType;
import cn.caijiajia.repayengine.service.event.IEventService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * 还款结果消息定时发送任务
 *
 * @author lujie
 * @date 2020-02-20
 */
@JobInfo(jobName = "eventHandleJobRepayResultMsgSender")
public class EventHandleJobRepayResultMsgSender extends AbstractEventHandleShardingJob {

    @Autowired
    private IEventService eventService;

    @Override
    public String getJobName() {
        return "eventHandleJobRepayResultMsgSender";
    }

    @Override
    public String getRepayType() {
        return StringUtils.EMPTY;
    }

    @Override
    public String getRepayWay() {
        return StringUtils.EMPTY;
    }

    @Override
    public List<String> getHandleStatus(EventJobParams eventJobParams) {
        return Lists.newArrayList(StringUtils.EMPTY);
    }

    /**
     * 查询需要发送消息的Event事件列表
     */
    @Override
    protected List<Event> getEvents(Long lastEventId, Date date, AbstractEventHandleShardingJob.EventJobParams eventJobParams) {
        return eventService.queryNeedHandleEventsV2(eventJobParams.getShardingTotal(), eventJobParams.getShardingItem(),
                LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault()), lastEventId, eventJobParams.getEventLimitOrDefaultV2(), eventJobParams.getMaxFailureTimesOrDefault(),
                Lists.newArrayList(HandleStatus.INIT, HandleStatus.RETRY, HandleStatus.FAILED),
                Lists.newArrayList(EventType.EVENTTYPE_MSG_REPAY_RESULT));
    }
}
