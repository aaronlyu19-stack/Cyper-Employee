package cn.caijiajia.fundcore.job.sync;

import cn.caijiajia.fundcore.job.base.BatchHandleTaskExecutor;
import cn.caijiajia.fundcore.service.fundcore.sync.SyncRepayDateToLoanService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;


@Slf4j
@JobInfo(jobName = "syncRepayDateToLoanJob")
public class SyncRepayDateToLoanJob extends BatchHandleTaskExecutor {

    @Autowired
    private SyncRepayDateToLoanService syncRepayDateToLoanService;

    @Override
    protected void handleTaskByDate(Date date) {
        syncRepayDateToLoanService.syncRepayDateToLoanByDate(date);
    }

    @Override
    protected void handleTaskByOther(String str) {
        syncRepayDateToLoanService.syncRepayDateToLoanByOrderNo(str);
    }
}
