package cn.sunline.batch.monitor;

import java.util.LinkedHashMap;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.caijiajia.metrics.client.api.ServiceMetrics;
import cn.sunline.batch.api.constant.KBConstants;
import cn.sunline.batch.infrastructure.server.repos.RKbBatchInst;
import cn.sunline.batch.infrastructure.shared.enums.JobStatusDef;
import cn.sunline.batch.infrastructure.shared.model.KbBatchInst;
import cn.sunline.common.exception.ProcessException;

/**
 * 监听批量执行完成后的状态发送告警信息
 * 
 * @author Ly
 *
 */
@Component
public class JobWarnListenter implements JobExecutionListener {

	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private RKbBatchInst rkbBatchInst;

	@Autowired
	private ServiceMetrics serviceMetrics;

	@Override
	public void beforeJob(JobExecution jobExecution) {

	}

	@Override
	public void afterJob(JobExecution jobExecution) {
		try {
			String jobStatus = jobExecution.getStatus().name();
			LinkedHashMap<String, String> tags = new LinkedHashMap();
			String batchInstId = jobExecution.getJobParameters().getString(KBConstants.JOB_PARAMS_BATCH_INST_ID);
			KbBatchInst inst = rkbBatchInst.findById(Long.valueOf(batchInstId))
					.orElseThrow(new ProcessException("批量实例不存在"));
			tags.put("batchInst", inst.getJobXmlId());
			tags.put("jobStatus", jobExecution.getExitStatus().getExitCode());
			System.out.println(jobStatus);
			if (JobStatusDef.FAILED.toString().equals(jobStatus) 
					|| JobStatusDef.UNKNOWN.toString().equals(jobStatus) 
					|| JobStatusDef.STARTED.toString().equals(jobStatus)) {
				// 批量执行失败暴露指标,预留端点/actuator/prometheus
				serviceMetrics.count("loancorejobBatch", tags, 1.0);
			}
			if (JobStatusDef.COMPLETED.toString() == jobStatus) {
				serviceMetrics.count("loancorejobBatch", tags, 0.0);
			}
		} catch (Exception e) {
			logger.debug("批量实例不存在");
		}

	}

}
