package cn.caijiajia.payment.job.event;

import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

import static cn.caijiajia.payment.job.event.AbstractEventHandleShardingJob.SIGN_CONTRACT_SYNC_RESULT_JOB;

/**
 * @description 支付宝同步App交易结果
 * @date 2021-10-07
 */
@JobInfo(jobName = SIGN_CONTRACT_SYNC_RESULT_JOB)
public class SignContractSyncResultJob extends AbstractEventHandleShardingJob {

    @Override
    protected String getJobName() {
        return SIGN_CONTRACT_SYNC_RESULT_JOB;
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
        return Lists.newArrayList(EventHandlerTypeEnum.SIGN_CONTRACT_SYNC_RESULT.name());
    }
}
