package cn.sunline;

import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

/**
 * 监听批量执行完成后的状态发送告警信息
 * 
 * @author Ly
 *
 */
@Component
public class JobWarnListenter implements JobExecutionListener {


	@Override
	public void beforeJob(JobExecution jobExecution) {

	}

	@Override
	public void afterJob(JobExecution jobExecution) {


	}

}
