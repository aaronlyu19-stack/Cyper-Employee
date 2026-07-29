package cn.sunline.batch.exectorJob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.acm.service.OperationService;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2022/05/18 18:40
 */

@JobInfo(jobName = "synchBinLogReconProcessJob")
public class SynchBinLogReconProcessJob extends JobExecutor {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private OperationService operatorService;

    @Override
    public JobResult execute(String externalData) {
        try {
            logger.info("启动批量实例id为:{}",externalData);
            KC.threadLocal.setUserId(Constants.USER_ID);
            KC.threadLocal.setCurrentOrg(Constants.ORG);
            operatorService.startBatch(Arrays.asList(externalData));
        }catch (Exception e){
            logger.error("发送ReconProcessJob消息异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
