package cn.sunline.cls.own.batch.daily.s6000;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsBatchStatus;
import cn.sunline.cls.infrastructure.shared.model.QClsBatchStatus;
import cn.sunline.cls.own.batch.tools.PrepareContext;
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
public class TestSystemStatusRecover implements Tasklet {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private PrepareContext prepareContext;


	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		prepareContext.clear();
		return RepeatStatus.FINISHED;
	}
}
