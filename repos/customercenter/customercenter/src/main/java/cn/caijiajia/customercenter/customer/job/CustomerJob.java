package cn.caijiajia.customercenter.customer.job;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;

/**
 * example占位文件，后面需要被删除
 * 需要配置次job在 摩卡系统->我的应用->配置Job->添加
 * <p>
 * 本地IDE暂不支持调度，需要部署到 dev/sit 来测试验证
 * <p>
 * 注意配置的job名称为 syncJob (即spring bean 默认的name)
 * <p>
 * 两个execute方法，按需实现一个
 */
@JobInfo
@Slf4j
public class CustomerJob extends JobExecutor {


    // can not be canceled
    @Override
    public JobResult execute(String externalData) {
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    // can be canceled
    @Override
    public JobResult execute(String jobScheduleId, String externalData) {
        boolean cond = true;
        while (getRunningFlag(jobScheduleId) && cond) {
            log.info("Do job, job param={}", externalData);
            cond = false;
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
