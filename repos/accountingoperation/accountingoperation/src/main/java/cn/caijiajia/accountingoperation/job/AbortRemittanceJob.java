package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.remittance.RemittanceService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * date 2019/7/20
 * time 上午10:02
 *
 * @author lilongsheng
 */

@Slf4j
@JobInfo
public class AbortRemittanceJob extends JobExecutor {
    @Autowired
    private RemittanceService remittanceService;

    @Override
    public JobResult execute(String workOrderNos) {
//       格式： ******,******
        remittanceService.abortRemittanceJob(workOrderNos);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
