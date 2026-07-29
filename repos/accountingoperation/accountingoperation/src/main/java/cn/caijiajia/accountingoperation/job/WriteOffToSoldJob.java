package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.writeoff.WriteOffService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author LiLinZhi
 * @date 2018-08-30 下午6:26
 */
@Slf4j
@JobInfo
public class WriteOffToSoldJob extends JobExecutor {

    @Autowired
    private WriteOffService writeOffService;

    @Override
    public JobResult execute(String externalData) { // writeOffBatchNo,soldTo,soldTime
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        String[] soldInfo = externalData.trim().split(",");
        String writeOffBatchNo = soldInfo[0];
        String soldTo = soldInfo[1];
        Date soldTime;
        try {
            //2018-08-30 10:10:10
            soldTime = format.parse(soldInfo[2]);
        } catch (Exception e) {
            log.error("时间格式转换出错，externalData : " + externalData, e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }

        writeOffService.writeOffToSoldOrder(writeOffBatchNo, soldTo, soldTime);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
