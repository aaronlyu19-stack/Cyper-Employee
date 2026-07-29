package cn.sunline.batch.exectorJob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.cls.own.batch.userstatus.UserStatusSendService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2020/12/29 13:42
 */
@JobInfo(jobName = "sendUserStatusJob")
public class SendUserStatusJob extends JobExecutor {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private UserStatusSendService userStatusSendService;

    @Override
    public JobResult execute(String externalData) {
        try {
            userStatusSendService.sendMsg();
        }catch (Exception e){
            logger.error("发送消息异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
