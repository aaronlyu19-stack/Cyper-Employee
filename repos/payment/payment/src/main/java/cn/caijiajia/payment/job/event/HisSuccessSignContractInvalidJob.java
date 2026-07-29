package cn.caijiajia.payment.job.event;

import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

import static cn.caijiajia.payment.job.event.AbstractEventHandleShardingJob.HIS_SUCCESS_SIGN_CONTRACT_INVALID_JOB;

/**
 * 历史成功协议签约刷新为失效
 * @date 2025-04-18
 */
@JobInfo(jobName = HIS_SUCCESS_SIGN_CONTRACT_INVALID_JOB)
public class HisSuccessSignContractInvalidJob extends AbstractEventHandleShardingJob {

    @Override
    protected String getJobName() {
        return HIS_SUCCESS_SIGN_CONTRACT_INVALID_JOB;
    }

    /**
     * 获取需要处理的事件状态列表
     *
     * @param eventJobParams 事件任务参数
     * @return 优先返回参数中指定状态列表，未指定时返回默认三种状态（INIT, RETRY, FAILED）
     */
    @Override
    protected List<String> listHandleStatus(EventJobParams eventJobParams) {
        if (!CollectionUtils.isEmpty(eventJobParams.getHandleStatus())) {
            return eventJobParams.getHandleStatus();
        }
        return Lists.newArrayList(EventHandleStatusEnum.INIT.name(), EventHandleStatusEnum.RETRY.name(), EventHandleStatusEnum.FAILED.name());
    }

    /**
     * 获取需要处理的事件类型列表
     *
     * @param eventJobParams 事件任务参数
     * @return 优先返回参数中指定事件类型列表，未指定时返回默认的重新签约标记类型
     */
    @Override
    protected List<String> listEventType(EventJobParams eventJobParams) {
        if (!CollectionUtils.isEmpty(eventJobParams.getEventTypes())) {
            return eventJobParams.getEventTypes();
        }
        return Lists.newArrayList(EventHandlerTypeEnum.HIS_SUCCESS_SIGN_CONTRACT_INVALID.name());
    }
}
