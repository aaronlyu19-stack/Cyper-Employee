package cn.caijiajia.customercenter.operation.job;

import cn.caijiajia.customercenter.operation.service.SystemConfigService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;

import javax.annotation.Resource;

/**
 * 推送系统配置任务
 *
 * @author 付晓飞
 * @date 2025/8/28 14:40
 */
@JobInfo
public class PushSystemConfigJob extends JobExecutor {

    @Resource
    private SystemConfigService systemConfigService;

    @Override
    public JobResult execute(String externalData) {
        systemConfigService.pushSystemConfig();
        return JobResult.success();
    }
}
