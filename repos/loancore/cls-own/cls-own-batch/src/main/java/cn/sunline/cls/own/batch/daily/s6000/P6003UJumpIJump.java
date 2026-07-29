package cn.sunline.cls.own.batch.daily.s6000;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import org.joda.time.DateTime;
import org.joda.time.Interval;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.own.batch.common.BatchWarner;
import cn.sunline.common.KC;

/**
 * 跳批检查
 * 
 * @author yuyang
 */
@Component
public class P6003UJumpIJump implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BatchStatusFacility batchFacility;

	@Autowired
	private BatchWarner batchWarner;

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;
	@Autowired
	private P6000EntityUtil p6000EntityUtil;

	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		List<Long> billNos = new ArrayList<>();
		for (LoanInfo info : infos) {
			if(logger.isDebugEnabled()) {
				logger.debug("跳批检查: batchDate[{}], lastBatchDate[{}]", KC.date.format(info.getProcessDate(),KC.datetimePattern.DATE), KC.date.format(batchFacility.getLastBatchDate(),KC.datetimePattern.DATE));
			}
			try{
				Date lastBatchDate = batchFacility.getLastBatchDate();
				Date batchDate = batchFacility.getBatchDate();
				
				// 跳过了结转日
				if(KC.date.containsRightOpen(info.getLoan().getNextCycleDate(), lastBatchDate, batchDate)
						&& KC.date.truncatedCompareTo(info.getLoan().getNextCycleDate(), info.getLoan().getExpireDate(), Calendar.DATE) <=0){
					logger.warn("批量跳过了结转日");
					batchWarner.saveWarning(batchDate, info.getLoan(), "批量跳过结转日:"+ KC.date.format(info.getLoan().getNextCycleDate(), KC.datetimePattern.DATE));
				}
			}catch (Exception e) {
				logger.error("跳批检查作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
			billNos.add(info.getLoan().getId());
		}
		if(loanCoreAppConfig.getDailyJobCfgBo().isP6003UJumpIJumpLogSwitch()){
			logger.debug("P6003UJumpIJump数据处理,loanId为:{}", KC.json.serializerNoType(billNos));
		}
		p6000EntityUtil.flushEntity();
		return line;
	}

}
