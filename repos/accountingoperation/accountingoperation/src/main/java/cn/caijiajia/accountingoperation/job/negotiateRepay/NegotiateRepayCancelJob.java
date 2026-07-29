package cn.caijiajia.accountingoperation.job.negotiateRepay;

import cn.caijiajia.accountingoperation.service.impl.negotiateRepayment.NegotiateRepayJobService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;


/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/28 15:38
 */
@Slf4j
@JobInfo(jobName = "negotiateRepayCancelJob")
public class NegotiateRepayCancelJob extends JobExecutor {

    @Resource
    private NegotiateRepayJobService negotiateRepayJobService;
    @Override
    public JobResult execute(String externalData) {
        log.info("negotiateRepayCancelJob开始执行处理逻辑");
        negotiateRepayJobService.negotiateRepayAutoCancel(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
