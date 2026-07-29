package cn.caijiajia.payment.job.event;

import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

import static cn.caijiajia.payment.job.event.AbstractEventHandleShardingJob.SYNC_ACCOUNT_TRANS_INFO_EVENT_JOB;

@JobInfo(jobName = SYNC_ACCOUNT_TRANS_INFO_EVENT_JOB)
public class SyncAccountTransInfoEventJob extends AbstractEventHandleShardingJob {

    @Override
    protected String getJobName() {
        return SYNC_ACCOUNT_TRANS_INFO_EVENT_JOB;
    }

    @Override
    protected List<String> listHandleStatus(EventJobParams eventJobParams) {
        if (!CollectionUtils.isEmpty(eventJobParams.getHandleStatus())) {
            return eventJobParams.getHandleStatus();
        }
        return Lists.newArrayList(EventHandleStatusEnum.INIT.name(), EventHandleStatusEnum.RETRY.name(), EventHandleStatusEnum.FAILED.name());
    }

    @Override
    protected List<String> listEventType(EventJobParams eventJobParams) {
        if (!CollectionUtils.isEmpty(eventJobParams.getEventTypes())) {
            return eventJobParams.getEventTypes();
        }
        return Lists.newArrayList(EventHandlerTypeEnum.QUERY_ACCOUNT_TRANS_INFO.name(), EventHandlerTypeEnum.QUERY_ACCOUNT_ELECTRONIC_BILL_INFO.name(), EventHandlerTypeEnum.QUERY_ACCOUNT_BALANCE_INFO.name());
    }
}
