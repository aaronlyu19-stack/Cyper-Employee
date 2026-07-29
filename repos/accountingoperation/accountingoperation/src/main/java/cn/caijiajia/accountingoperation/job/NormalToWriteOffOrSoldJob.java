package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.writeoff.WriteOffService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author LiLinZhi
 * @date 2018-08-30 下午5:17
 */
@JobInfo
public class NormalToWriteOffOrSoldJob extends JobExecutor {

    @Autowired
    private WriteOffService writeOffService;

    @Override
    public JobResult execute(String externalData) {
        // WRITE_OFF,bucketName,HXBC20180801001_FocusLoanWriteOff.txt,soldTo,soldTime
        String[] writeOffInfo = externalData.trim().split(",");
        writeOffService.writeOffOrSold(writeOffInfo);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
