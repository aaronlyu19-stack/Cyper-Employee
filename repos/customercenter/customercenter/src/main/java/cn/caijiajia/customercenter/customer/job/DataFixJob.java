package cn.caijiajia.customercenter.customer.job;

import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;

/**
 * 数据修复任务
 *
 * @author 付晓飞
 * @date 2025/3/31 11:06
 */
@JobInfo
public class DataFixJob extends JobExecutor {

    @Override
    public JobResult execute(String externalData) {
        return super.execute(externalData);
    }
}
