package cn.caijiajia.accountingoperation.job.repayreverse;

import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveInfoService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Author: Xia Yu
 * @Description: 将loan预约信息同步到ao
 * @Date:Create: in 2024/2/26 14:45
 */
@Slf4j
@JobInfo(jobName = "syncReserveInfoFromLoanJob")
public class SyncReserveInfoFromLoanJob extends JobExecutor {

    @Autowired
    private OfflineRepayReserveInfoService reserveInfoService;

    @Override
    public JobResult execute(String externalData) {
        log.info("syncReserveInfoFromLoanJob开始执行处理逻辑，参数{}", externalData);
        reserveInfoService.syncReserveInfoFromLoan(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
