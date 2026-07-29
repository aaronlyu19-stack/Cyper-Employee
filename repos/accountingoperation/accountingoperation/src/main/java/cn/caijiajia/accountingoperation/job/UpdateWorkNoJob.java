package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.UpdateWorkNoService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * date 2019/12/9
 * time 下午5:29
 *
 * @author lilongsheng
 */
@Slf4j
@JobInfo
public class UpdateWorkNoJob extends JobExecutor {
    @Autowired
    private UpdateWorkNoService updateWorkNoService;

    @Override
    public JobResult execute(String bankSerial) {
        updateWorkNoService.updateWorkNo(bankSerial);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
