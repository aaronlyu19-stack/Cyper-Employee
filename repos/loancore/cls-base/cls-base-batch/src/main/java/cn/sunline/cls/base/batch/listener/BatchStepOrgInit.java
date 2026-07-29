package cn.sunline.cls.base.batch.listener;

import static cn.sunline.common.constant.Constants.ORG;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.stereotype.Service;

import cn.sunline.common.KC;

/**
 * step前设定org
 * 
 * @author liruilin
 */
@Service("batchStepOrgInit")
public class BatchStepOrgInit implements StepExecutionListener{
	
	@Override
	public void beforeStep(StepExecution stepExecution) {
		KC.threadLocal.setCurrentOrg(ORG);
	}

	@Override
	public ExitStatus afterStep(StepExecution stepExecution) {
		return stepExecution.getExitStatus();
	}

}
