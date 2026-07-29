package cn.sunline.cls.own.batch.ddbx.s1000;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.server.repos.RClsRepayPlanDdbx;
import cn.sunline.cls.infrastructure.shared.model.QClsRepayPlanDdbx;

/**
 * 清表
 * @author gaomeiling
 *
 */
public class CleanFilegw implements Tasklet {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private RClsRepayPlanDdbx rClsRepayPlanDdbx;
	
	QClsRepayPlanDdbx qClsRepayPlanDdbx = QClsRepayPlanDdbx.clsRepayPlanDdbx;
	
	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		try {
			logger.info("------------大地保险日终清表------------");
			rClsRepayPlanDdbx.deleteAll(rClsRepayPlanDdbx.findAll(qClsRepayPlanDdbx.retryFlag.ne("Y").or(qClsRepayPlanDdbx.retryFlag.isNull())));
			return RepeatStatus.FINISHED;
		} catch (Exception e) {
			logger.warn("------------大地保险日终清表异常------------",e);
			throw e;
		}
	}
}
