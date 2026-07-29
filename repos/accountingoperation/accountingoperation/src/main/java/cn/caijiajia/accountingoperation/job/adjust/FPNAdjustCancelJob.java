package cn.caijiajia.accountingoperation.job.adjust;

import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustService;
import cn.caijiajia.accountingoperation.service.impl.negotiateRepayment.NegotiateRepayJobService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;


/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/28 15:38
 */
@Slf4j
@JobInfo(jobName = "fpnAdjustCancelJob")
public class FPNAdjustCancelJob extends JobExecutor {

    @Autowired
    private AccountAdjustService accountAdjustService;
    @Override
    public JobResult execute(String externalData) {
        log.info("fpnAdjustCancelJob开始执行处理逻辑");
        accountAdjustService.fpnAdjustCancel(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
