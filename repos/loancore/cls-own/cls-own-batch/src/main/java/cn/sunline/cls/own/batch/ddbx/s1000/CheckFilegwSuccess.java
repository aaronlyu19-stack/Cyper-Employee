package cn.sunline.cls.own.batch.ddbx.s1000;

import java.util.Date;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsFileInfo;
import cn.sunline.cls.infrastructure.shared.model.QClsFileInfo;

/**
 * 轮询查询cls_file_info今日文件是否送达
 * @author gaomeiling
 *
 */
public class CheckFilegwSuccess implements Tasklet {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	private static int collPollInterval = 300000;

	private static String DBBX_INTERFACE_ID = "d.loancorejob.ccic.interest.file";
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private BatchStatusFacility batchStatusFacility;
	private QClsFileInfo qClsFileInfo = QClsFileInfo.clsFileInfo;
	
	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		Date bizDate = batchStatusFacility.getSystemStatus().getBizDate();
		while(true){
			ClsFileInfo clsFileInfo = new JPAQueryFactory(em).selectFrom(qClsFileInfo).where(qClsFileInfo.bizDate.eq(bizDate),qClsFileInfo.interfaseId.eq(DBBX_INTERFACE_ID)).fetchFirst();
			if(null != clsFileInfo){
				logger.info("------------大地保险日终文件已经送达，开始处理文件------------");
				return RepeatStatus.FINISHED;
			}
			try {
				logger.info("------------大地保险日终文件未到达, 轮循等待[{}]分钟------------", collPollInterval/60000);  //轮循等待数据
				Thread.sleep(collPollInterval);
			} catch (Exception e) {
				logger.warn("轮循等待异常", e);
			}
		}
	}
}
