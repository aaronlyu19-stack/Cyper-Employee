package cn.sunline.cls.own.batch.daily.s9000;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsBatchStatus;
import cn.sunline.cls.infrastructure.shared.model.QClsBatchStatus;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import static cn.sunline.cls.base.facility.constants.Constants.CLS_DAILY_JOB;

/**
 * 批量作业完成通知
 *
 * @author yuyang
 */
public class T9000JobCompleted implements Tasklet {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchStatusFacility;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsBatchStatus batchStatus = QClsBatchStatus.clsBatchStatus;

	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		// acm扩展
		ClsBatchStatus status = new JPAQueryFactory(em).selectFrom(batchStatus).where(batchStatus.batchJobId.eq(CLS_DAILY_JOB)).fetchOne();
		if (status == null) {
			status = new ClsBatchStatus();
			status.setBatchJobId(CLS_DAILY_JOB);
		}
		status.setCompletedDate(batchStatusFacility.getBatchDate());
		em.merge(status);

		logger.info("日终批量作业已完成");
		return RepeatStatus.FINISHED;
	}
}
