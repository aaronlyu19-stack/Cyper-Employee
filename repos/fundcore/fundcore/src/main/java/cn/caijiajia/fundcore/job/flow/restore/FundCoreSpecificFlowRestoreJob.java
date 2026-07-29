package cn.caijiajia.fundcore.job.flow.restore;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.FundCoreSpecificFlowRestoreService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 针对特定的任务单独配置重试时间
 */
@JobInfo(jobName = "fundCoreSpecificFlowRestoreJob")
@Slf4j
public class FundCoreSpecificFlowRestoreJob extends FundcoreJobExecutor {
    @Autowired
    private Configs configs;

    @Autowired
    private FundCoreSpecificFlowRestoreService fundCoreSpecificFlowRestoreService;

    @Override
    protected void executeInternal(String externalData) {
        if (jobTempCancelInterceptor.intercept()) {
            return;
        }

        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        if (configs.getSpecificBizFlowJobBsKey() != null &&
                CollectionUtils.isNotEmpty(configs.getSpecificBizFlowJobBsKey().get(bank))) {
            fundCoreSpecificFlowRestoreService.processSpecificTask();
        }
    }
}
