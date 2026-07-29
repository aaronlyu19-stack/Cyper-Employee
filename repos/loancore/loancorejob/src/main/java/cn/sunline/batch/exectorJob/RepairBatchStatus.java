package cn.sunline.batch.exectorJob;

import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.acm.service.OperationService;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;

@JobInfo(jobName = "repairBatchStatus")
public class RepairBatchStatus extends JobExecutor {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private OperationService operatorService;

	// externalData 在配置Trigger时或者手动触发job时传入,需在配置Trigger时这是值为我们批量的batchInstId
	@Override
	public JobResult execute(String externalData) {
		try {
			KC.threadLocal.setUserId(Constants.USER_ID);
			KC.threadLocal.setCurrentOrg(Constants.ORG);
			operatorService.repairBatchStatus(externalData);
		} catch (Exception e) {
			logger.error("修复批量异常", e);
			return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
		}
		return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
	}
}
