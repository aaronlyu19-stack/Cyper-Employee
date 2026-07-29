package cn.sunline.cls.own.batch.daily.s6000;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;

/**
 * 结息处理作业
 * 暂不开放，为了回溯不按期结息
 * @author liruilin
 */
public class P6030InterestStatement implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BatchStatusFacility batchFacility;
//	@Autowired
//	private IntSettleManager intSettleManager;
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		for (LoanInfo info : infos) {
			if (logger.isDebugEnabled()) {
				logger.debug("结息处理");
				logger.debug("billNo --------------- " + info.getLoan().getBillNo());
			}
			
			try{
				if (batchFacility.shouldProcess(info.getLoan().getNextCycleDate())){
					logger.debug("执行结息开始");
//					intSettleManager.settleTermCycleDate(info);
				}
			}catch (Exception e) {
				logger.error("结息处理作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		return line;
	}
}
