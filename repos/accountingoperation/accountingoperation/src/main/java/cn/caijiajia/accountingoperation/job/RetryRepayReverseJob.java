package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.service.RepayReverseService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * date 2019/7/20
 * time 上午10:02
 * 重试还款冲销工单job
 * @author lilongsheng
 */

@Slf4j
@JobInfo
public class RetryRepayReverseJob extends JobExecutor {
    @Autowired
    private RepayReverseService repayReverseService;

    @Autowired
    private Configs configs;

    @Override
    /**
     * 参数模板:工单号,机构号（ParameterThreadLocal.getEnterprise()）
     */
    public JobResult execute(String externalParameter) {
        int retryJobUpdateErrorRecord = configs.getRepayReverseConfig().getRetryJobUpdateErrorRecord();
        if (retryJobUpdateErrorRecord == 1) {
            repayReverseService.retryRepayReverse(externalParameter, true, ChargeSubTypeEnum.REPAY_REVERSE_WORK);

        } else {
            repayReverseService.retryRepayReverse(externalParameter, false, ChargeSubTypeEnum.REPAY_REVERSE_WORK);

        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
