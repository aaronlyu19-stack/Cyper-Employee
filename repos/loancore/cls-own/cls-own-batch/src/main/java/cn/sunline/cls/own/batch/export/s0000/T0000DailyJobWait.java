package cn.sunline.cls.own.batch.export.s0000;

import static cn.sunline.cls.base.facility.constants.Constants.CLS_DAILY_JOB;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsBatchStatus;
import cn.sunline.cls.infrastructure.shared.model.QClsBatchStatus;
import cn.sunline.common.KC;
import cn.sunline.dbs.KD;

/**
 * 日终批量状态监听作业
 * 
 * @author chenpengyu 13526652680
 * 2017年7月10日 下午5:19:42
 */
public class T0000DailyJobWait implements Tasklet {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	private static int collPollInterval = 30000;
	
	@Autowired
	private BatchStatusFacility batchStatusFacility;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	
	QClsBatchStatus batchStatus = QClsBatchStatus.clsBatchStatus;
	
	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		
		ClsBatchStatus status = new JPAQueryFactory(em).selectFrom(batchStatus).where(batchStatus.batchJobId.eq(CLS_DAILY_JOB)).fetchOne();
		if(status != null
				&& KC.date.truncatedDateCompareTo(batchStatusFacility.getBatchDate(), status.getCompletedDate()) == 0){
			logger.info("日终批量作业已完成, 卸数批量作业开始...");
			return RepeatStatus.FINISHED;
		}

		try {
			logger.info("日终批量作业未完成, 轮循等待[{}]秒...", collPollInterval/1000);  //轮循等待数据
			Thread.sleep(collPollInterval);
		} catch (Exception e) {
			logger.warn("轮循等待异常", e);
		}
		return RepeatStatus.CONTINUABLE;
	}
}
