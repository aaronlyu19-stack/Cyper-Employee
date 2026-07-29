package cn.sunline.cls.own.batch.dataRecon.common;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsFileInfo;
import cn.sunline.cls.infrastructure.shared.model.QClsFileInfo;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.JobExecutionDecider;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;

/**
 * 轮询查询cls_file_info今日文件是否送达
 * @author gaomeiling
 *
 */
public class CheckFilegwParseSuccess implements JobExecutionDecider {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private BatchStatusFacility batchStatusFacility;
	private QClsFileInfo qClsFileInfo = QClsFileInfo.clsFileInfo;


	private static String FILE_PROCEES_S = "S";

	@Override
	public FlowExecutionStatus decide(JobExecution jobExecution,
									  StepExecution stepExecution) {
		Date bizDate = batchStatusFacility.getSystemStatus().getBizDate();
		ClsFileInfo clsFileInfo = new JPAQueryFactory(em).selectFrom(qClsFileInfo)
				.where(qClsFileInfo.bizDate.eq(bizDate),qClsFileInfo.interfaseId.eq(getReconSource())).fetchFirst();
		if(null != clsFileInfo && FILE_PROCEES_S.equals(clsFileInfo.getProcessFlag())){
			logger.info("------------日终文件已处理------------");
			return  new FlowExecutionStatus("YES");
		}else {
			logger.info("------------日终文件已经送达，开始处理文件------------");
			return new FlowExecutionStatus("NO");
		}
	}
	public String getReconSource(){
		return null;
	}
}
