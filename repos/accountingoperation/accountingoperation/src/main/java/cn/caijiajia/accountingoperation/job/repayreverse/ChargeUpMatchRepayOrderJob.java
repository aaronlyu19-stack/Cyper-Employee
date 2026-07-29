package cn.caijiajia.accountingoperation.job.repayreverse;

import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.accountingoperation.service.impl.negotiateRepayment.NegotiateRepayJobService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;


/**
 * 对存量溢缴款大于0的流水数据批量刷新repayOrder
 * @author xiayu
 */
@Slf4j
@JobInfo(jobName = "chargeUpMatchRepayOrderJob")
public class ChargeUpMatchRepayOrderJob extends JobExecutor {

    @Resource
    private ChargeUpService chargeUpService;

    /**
     * 对存量溢缴款大于0的流水数据批量刷新repayOrder
     * @param externalData 数据
     * @return 结果
     */
    @Override
    public JobResult execute(String externalData) {
        log.info("negotiateRepayCancelJob开始执行处理逻辑");
        chargeUpService.chargeUpMatchRepayOrder(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
