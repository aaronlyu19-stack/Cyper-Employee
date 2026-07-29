package cn.caijiajia.fundcore.job.clearing;

import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.enums.SyncFileComponentType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.ClearingPlanSynchronizer;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

@Slf4j
@JobInfo(jobName = "syncComponentBankPlanFileJob")
public class SyncComponentBankPlanFileJob extends JobExecutor {

    @Autowired
    private ClearingPlanSynchronizer clearingPlanSynchronizer;

    /**
     * 异步开启分润资方还款计划文件数据同步任务
     *
     * @param externalData
     * @return
     */
    @Override
    public JobResult execute(String externalData) {
        try {
            String bank = externalData.split(",", 2)[0];
            String date = externalData.split(",", 2)[1];
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            ClearingSyncComponentBo clearingSyncComponentBo = new ClearingSyncComponentBo();
            clearingSyncComponentBo.setFileType(SyncFileComponentType.BENEFIT_PLAN);
            clearingSyncComponentBo.setBank(bank);
            if (StringUtils.isNotEmpty(date)) {
                clearingSyncComponentBo.setSyncDate(date);
            } else {
                clearingSyncComponentBo.setSyncDate(LocalDateUtils.localDate2String(LocalDate.now().minusDays(1), DateStyle.YYYYMMDD));
            }
            clearingPlanSynchronizer.syncPlan(clearingSyncComponentBo);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("异步数据同步异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

}
