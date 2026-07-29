package cn.sunline.cls.base.batch.listener;

import static cn.sunline.common.constant.Constants.ORG;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;

import cn.sunline.common.KC;

/**
 * step报错
 * 
 * @author yuyang
 */
public class BatchStepFailedNotifier implements StepExecutionListener{
	private Logger logger = LoggerFactory.getLogger(getClass());
	
//	private UnifiedParameterFacility unifiedParameterFacility;
	
	@Override
	public void beforeStep(StepExecution stepExecution) {
		
	}

	@Override
	public ExitStatus afterStep(StepExecution stepExecution) {
		if(stepExecution.getStatus() == BatchStatus.FAILED || stepExecution.getStatus() == BatchStatus.ABANDONED){
			String jobName = stepExecution.getJobExecution().getJobInstance().getJobName();
			String stepName = stepExecution.getStepName();
			Date processDate = stepExecution.getJobParameters().getDate("batch.date");
			logger.debug("{}日批量执行异常，目前执行到：{}, {}", processDate, jobName, stepName);
			
			//如果step发生失败，发送提醒
			List<Throwable> exceptions = stepExecution.getFailureExceptions();
			for (Throwable e : exceptions) {
				logger.debug("批量［" + jobName + "］step［" + stepName  + "］执行失败", e);
			} 
//			SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日");
			for (String mobile : loadMobile().values()) {
				try {
					logger.debug("向手机{}，发送批量失败短信", mobile);
					// TODO 批量step失败短信
//					downMsgFacility.sendMessage(SMDMessageCategory.PPSBatchFailedSMS.name(), "", "", Gender.M.name(),
//							mobile, new Date(), new MapBuilder<String, Object>().add("processDate", sdf.format(processDate)) .add("jobName", jobName).build());
				} catch (Exception e) {
					logger.error("批量［" + jobName + "］step［" + stepName  + "］失败提醒短信发送失败", e);
				}
			}
		}
		return stepExecution.getExitStatus();
	}

	private Map<String, String> loadMobile() {
		KC.threadLocal.setCurrentOrg(ORG);
		Map<String, String> map = null;
		try {
//			map = unifiedParameterFacility.retrieveParameterObject(null, Organization.class).operatorMobileMap;
		} catch (Exception e) {
			logger.error("批量失败提醒短信，获取运维人员手机失败", e);
			map = new HashMap<String, String>();
		}
		return map;
	}

//	public void setDownMsgFacility(DownMsgFacility downMsgFacility) {
//		this.downMsgFacility = downMsgFacility;
//	}

//	public void setUnifiedParameterFacility(UnifiedParameterFacility unifiedParameterFacility) {
//		this.unifiedParameterFacility = unifiedParameterFacility;
//	}

}
