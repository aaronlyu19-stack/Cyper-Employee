package cn.caijiajia.fundcore.job.sync;

import cn.caijiajia.fundcore.job.base.BatchHandleTaskExecutor;
import cn.caijiajia.fundcore.service.fundcore.sync.SyncUpdateLocalRepayPlanService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@Slf4j
@JobInfo(jobName = "syncUpdateLocalRepayPlanJob")
public class SyncUpdateLocalRepayPlanJob extends BatchHandleTaskExecutor {

    @Autowired
    private SyncUpdateLocalRepayPlanService syncUpdateLocalRepayPlanService;

    @Override
    protected void handleTaskByDate(Date date) {
        syncUpdateLocalRepayPlanService.syncRepayPlanByDate(date);
    }

    @Override
    protected void handleTaskByOther(String str) {
        syncUpdateLocalRepayPlanService.syncRepayPlanByOrderNo(str);
    }
}
