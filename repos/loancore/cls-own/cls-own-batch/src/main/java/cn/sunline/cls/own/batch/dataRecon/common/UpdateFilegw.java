package cn.sunline.cls.own.batch.dataRecon.common;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.query.ReconInquirer;
import cn.sunline.cls.infrastructure.server.repos.RClsRepayPlanDdbx;
import cn.sunline.cls.infrastructure.shared.model.ClsFileInfo;
import cn.sunline.cls.infrastructure.shared.model.QClsRepayPlanDdbx;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.job.flow.JobExecutionDecider;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 清表
 * @author gaomeiling
 *
 */
public class UpdateFilegw implements Tasklet {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ReconInquirer reconInquirer;

	@Autowired
	private BatchStatusFacility batchStatusFacility;



	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		Date bizDate = batchStatusFacility.getSystemStatus().getBizDate();
		try {
			logger.info("------------更新文件表标记为S------------");
			ClsFileInfo clsFileInfo = reconInquirer.findFileInfoByBizDateAndInterfaceId(bizDate, getReconSource());
			clsFileInfo.setProcessFlag("S");
			reconInquirer.saveFileInfo(clsFileInfo);
			return RepeatStatus.FINISHED;
		} catch (Exception e) {
			logger.warn("------------更新文件表标记为S异常------------",e);
			throw e;
		}
	}
	public String getReconSource(){
		return null;
	}

}
