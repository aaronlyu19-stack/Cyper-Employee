package cn.caijiajia.customercenter.customer.job;

import cn.caijiajia.customercenter.customer.service.datafix.CustomerOnceFixService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 客户中心号码服务修复任务
 *
 * @author 付晓飞
 * @date 2025/2/21 13:50
 */
@Slf4j
@JobInfo
public class CustomerContactCollectionFixImportJob extends JobExecutor {

    @Resource
    private CustomerOnceFixService customerOnceFixService;

    /**
     * 执行任务
     *
     * @param externalData 外部数据,
     * @return {@link JobResult}
     */
    @Override
    public JobResult execute(String externalData) {
        customerOnceFixService.importContactCollectionFix();
        return JobResult.success();
    }
}
