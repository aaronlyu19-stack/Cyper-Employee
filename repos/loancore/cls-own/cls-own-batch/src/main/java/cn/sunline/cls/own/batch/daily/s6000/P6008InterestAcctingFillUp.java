package cn.sunline.cls.own.batch.daily.s6000;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.KC;

/**
 * 利息补计作业
 * @author liruilin
 */
public class P6008InterestAcctingFillUp implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private AcctingManager acctingManager;
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		for (LoanInfo info : infos) {
			logger.debug("借据[{}]利息计提补计处理，batchDate[{}], lastBatchDate[{}]", info.getLoan().getBillNo(), KC.date.format(info.getProcessDate(), KC.datetimePattern.DATE), KC.date.format(batchFacility.getLastBatchDate(), KC.datetimePattern.DATE));
			
			try{
				if(info.getLoan().getRepayMethod() == RepayMethod.AT){
					logger.debug("随借随还暂不计提补记");
					return line;
				}
				ClsTerm term = info.getCurrTerm();
				if(term.getTermStatus() != TermStatus.U){
					logger.debug("当期termStatus[{}]不是未到期，不计提", term.getTermStatus());
					return line;
				}
				logger.debug("计提补记开始");
				
				Date lastBatchDate = batchFacility.getLastBatchDate();
				Date batchDate = info.getProcessDate();
				
				
				// 补计日期
				Date patchDate = KC.date.addDays(lastBatchDate, 1);
				
				int patchDays = KC.date.daysBetween(patchDate, batchDate);
				if(patchDays > 0){
					logger.debug("利息计提补记天数[{}]", patchDays);
					// 利息计提补记
					acctingManager.acctingIntFillup(info, patchDate, KC.date.addDays(batchDate, -1));
				}
				
			}catch (Exception e) {
				logger.error("利息计提补计作业异常, 合同号{}, 借据号{}", info.getLoan().getLoanAcctNo(), info.getLoan().getBillNo());
				throw e;
			}
		}
		return line;
	}
}
