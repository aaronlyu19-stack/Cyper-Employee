package cn.caijiajia.payment.job.event;

import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

import static cn.caijiajia.payment.job.event.AbstractEventHandleShardingJob.EVENT_JOB_NAME_ALIPAY_APP_SYNC_RESULT_JOB;
import static cn.caijiajia.payment.job.event.AbstractEventHandleShardingJob.EVENT_JOB_NAME_BATCH_SILENT_SIGN_JOB;

/**
 * 批量导卡签约job
 * @date 2021/11/25
 */
@JobInfo(jobName = EVENT_JOB_NAME_BATCH_SILENT_SIGN_JOB)
public class BatchSilentSignEventJob extends AbstractEventHandleShardingJob {

    @Override
    protected String getJobName() {
        return EVENT_JOB_NAME_BATCH_SILENT_SIGN_JOB;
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
        return Lists.newArrayList(EventHandlerTypeEnum.YEEPAY_BATCH_SILENT_SIGN.name());
    }
}
