package cn.sunline.cls.own.batch.daily.s6000;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;

/**
 * 优惠券还款分配
 * 
 * @author yuyang
 */
@Component
public class P6015CouponHierarchy implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
//		logger.debug("优惠券还款分配");
//		logger.debug("contrNo -------------- " + info.getAcct().getLoanAcctNo());
//		logger.debug("billNo --------------- " + info.getLoan().getBillNo());
		
		try{
			
			// TODO 
//			ageCodeManager.updateAgeCode(info);
//			loanManager.statOverDue(info);
			
		}catch (Exception e) {
			logger.error("利息补计作业异常, 合同号{}", infos.get(0).getLoan().getLoanAcctNo());
			throw e;
		}
		return line;
	}
}
