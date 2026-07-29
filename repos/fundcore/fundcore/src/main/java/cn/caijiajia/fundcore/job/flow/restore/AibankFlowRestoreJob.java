package cn.caijiajia.fundcore.job.flow.restore;

import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.job.flow.BizFlowJobBsKeyService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.FundCoreFlowRestoreService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;

/**
 * @Description 百信生产验证专用 重跑指定的业务流
 * @Author zhuangyusong
 * @Date 2020/1/14 6:59 下午
 **/
@JobInfo(jobName = "aibankFlowRestoreJob")
@Slf4j
public class AibankFlowRestoreJob extends FundcoreJobExecutor {

    @Autowired
    private FundCoreFlowRestoreService fundCoreFlowRestoreService;

    @Autowired
    private Configs configs;

    @Autowired
    private BizFlowJobBsKeyService bizFlowJobBsKeyService;

    @Override
    protected void executeInternal(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        List<String> bizSerialList = Arrays.asList(externalData.split(","));
        if(StringUtils.isNotEmpty(bank)){
            if (configs.getBizFlowJobBsKey() != null && CollectionUtils.isNotEmpty(configs.getBizFlowJobBsKey().get(bank))){
                List<BfFlowInfo> aibankInitBfFlowList = fundCoreFlowRestoreService.getAibankInitBfFlowList(bizFlowJobBsKeyService.queryBizFlowBizKey(bank), bizSerialList);
                fundCoreFlowRestoreService.processTask(aibankInitBfFlowList, bank);
                List<BfFlowInfo> aibankPausedBfFlowList = fundCoreFlowRestoreService.getAibankPausedBfFlowList(bizFlowJobBsKeyService.queryBizFlowBizKey(bank), bizSerialList);
                fundCoreFlowRestoreService.processTask(aibankPausedBfFlowList, bank);
            }
            log.info("百信数据库路由Key：{}", DbKeyThreadlocalStore.getBankThreadLocal());
        }else {
            log.info("资方信息为空！");
        }
    }
}
