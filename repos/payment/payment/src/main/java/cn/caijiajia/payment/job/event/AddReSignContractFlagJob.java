package cn.caijiajia.payment.job.event;

import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

import static cn.caijiajia.payment.job.event.AbstractEventHandleShardingJob.ADD_RE_SIGN_CONTRACT_FLAG_JOB;

/**
 * 协议签约重新签约打标
 * @date 2025-04-18
 */
@JobInfo(jobName = ADD_RE_SIGN_CONTRACT_FLAG_JOB)
public class AddReSignContractFlagJob extends AbstractEventHandleShardingJob {

    @Override
    protected String getJobName() {
        return ADD_RE_SIGN_CONTRACT_FLAG_JOB;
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
        return Lists.newArrayList(EventHandlerTypeEnum.ADD_RE_CONTRACTING_TAG.name());
    }
}
