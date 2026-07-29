package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.writeoff.WriteOffService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author LiLinZhi
 * @date 2018-08-30 下午2:49
 */

/**
 * 撤销核销job，batchNo：核销批次号
 */
@JobInfo
public class UndoWriteOffJob extends JobExecutor {

    @Autowired
    private WriteOffService writeOffService;

    @Override
    public JobResult execute(String externalData) {
        writeOffService.undoWriteOff(externalData);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
