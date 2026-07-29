package cn.sunline.cls.own.batch.daily.s6000;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.interest.IntAcruManager;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import cn.sunline.common.KC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * 利息补计作业
 * @author liruilin
 */
public class P6007InterestAcruFillUp implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private IntAcruManager intAcruManager;
	@Autowired
	private P6000EntityUtil p6000EntityUtil;
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		for (LoanInfo info : infos) {
			try{
				Date lastBatchDate = batchFacility.getLastBatchDate();
				Date batchDate = info.getProcessDate();
				// 补计日期
				Date patchDate = KC.date.addDays(lastBatchDate, 1);
				int patchDays = KC.date.daysBetween(patchDate, batchDate);
				if(patchDays > 0){
					if(logger.isDebugEnabled()) {
						logger.debug("利息补记天数[{}], 合同号[{}], 借据号[{}]", patchDays, info.getLoan().getLoanAcctNo(), info.getLoan().getBillNo());
					}
					// 利息补记
					intAcruManager.acruAllInt(info, patchDays);
				}
			}catch (Exception e) {
				logger.error("利息补计作业异常, 合同号{}, 借据号{}", info.getLoan().getLoanAcctNo(), info.getLoan().getBillNo());
				throw e;
			}
		}
		p6000EntityUtil.flushEntity();
		return line;
	}
}
