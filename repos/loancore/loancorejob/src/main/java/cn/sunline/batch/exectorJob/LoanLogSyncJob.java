package cn.sunline.batch.exectorJob;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import cn.sunline.cls.base.facility.datafix.constants.SyncStatus;
import cn.sunline.cls.infrastructure.shared.model.LoanLogSyncTask;
import cn.sunline.cls.own.batch.syncloanlog.LoanLogSyncService;
import cn.sunline.cls.own.batch.syncloanlog.bo.LoanLogSyncExternalParam;
import cn.sunline.cls.own.batch.utils.SchedulerUtils;
import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * 账务流水同步Job
 */
@JobInfo(jobName = "loanLogSyncJob")
public class LoanLogSyncJob extends JobExecutor {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanLogSyncService loanLogSyncService;

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        try {
            // 分片信息
            Integer shardingItem = Optional.ofNullable(shardingContext.getShardingItem()).orElse(0);
            Integer shardingTotal = Optional.ofNullable(shardingContext.getShardingTotal()).orElse(1);
            log.info(String.format("分片总数=%s, 当前分片=%s", shardingTotal, shardingItem));

            LoanLogSyncExternalParam syncExternalParam = Optional
                    .ofNullable(externalData)
                    .filter(StringUtils::isNotBlank)
                    .map(data -> new Gson().fromJson(data, LoanLogSyncExternalParam.class))
                    .orElse(new LoanLogSyncExternalParam());

            List<LoanLogSyncTask> tasks = loanLogSyncService.findSyncTask(
                    Arrays.asList(SyncStatus.INIT.name(), SyncStatus.FAILED.name()),
                    syncExternalParam.getLimit(),
                    shardingTotal,
                    shardingItem
            );
            SchedulerExt scheduler = SchedulerUtils.getSchedulerExt(syncExternalParam.getThreadNum());
            for (LoanLogSyncTask task : tasks) {
                SchedulerUtils.scheduler(scheduler, task, loanLogSyncService::handleSyncTasks);
            }
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
