package cn.caijiajia.fundcore.job.flow.restore;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.FundCoreRechargeFlowRestoreService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 协议回灌业务重试job
 */
@JobInfo(jobName = "fundCoreRechargeFlowRestoreJob")
@Slf4j
public class FundCoreRechargeFlowRestoreJob extends FundcoreJobExecutor {
    @Autowired
    private Configs configs;

    @Autowired
    private FundCoreRechargeFlowRestoreService fundCoreRechargeFlowRestoreService;

    @Override
    protected void executeInternal(String externalData) {

        if (jobTempCancelInterceptor.intercept()) {
            return;
        }

        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        if (configs.getRechargeBizFlowJobBsKey() != null &&
                CollectionUtils.isNotEmpty(configs.getRechargeBizFlowJobBsKey().get(bank))) {
            fundCoreRechargeFlowRestoreService.processSpecificTask();
        }
    }
}
