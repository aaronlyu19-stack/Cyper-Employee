package cn.sunline.batch.exectorJob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.acm.model.VSystemStatus;
import cn.sunline.acm.service.OperationService;
import cn.sunline.cls.base.service.comm.SystemStatusRedisOperator;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo(jobName = "switchDate")
public class SwitchDate extends JobExecutor {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private OperationService operatorService;
	@Autowired
	private SystemStatusRedisOperator redisOperator;

	// externalData 在配置Trigger时或者手动触发job时传入,需在配置Trigger时这是值为我们批量的batchInstId
	/*
	 * {"processDate":"2020-06-20" }
	 * 
	 * @see
	 * cn.caijiajia.schedulerplus.client.JobExecutor#execute(java.lang.String)
	 */
	@Override
	public JobResult execute(String externalData) {
		VSystemStatus vSystemStatus = new VSystemStatus();
		vSystemStatus.setOrg(Constants.ORG);
		KC.threadLocal.setUserId(Constants.USER_ID);
		KC.threadLocal.setCurrentOrg(Constants.ORG);
		if(KC.string.isEmpty(externalData)){
			vSystemStatus.setProcessDate(null);
		}else{
			vSystemStatus.setProcessDate(DateUtils.parse(externalData, "yyyy-MM-dd"));
		}
		try {
			operatorService.switchDate(vSystemStatus);
			redisOperator.refreshSystemStatus(Constants.ORG);
		} catch (Exception e) {
			logger.error("日切异常", e);
			return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE); 
		}
		return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
	}
	
}
