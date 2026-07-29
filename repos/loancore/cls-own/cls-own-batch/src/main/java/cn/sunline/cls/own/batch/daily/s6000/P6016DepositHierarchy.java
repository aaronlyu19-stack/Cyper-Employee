package cn.sunline.cls.own.batch.daily.s6000;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.posting.AgeCodeManager;
import cn.sunline.cls.base.facility.posting.PaymentHier;
import cn.sunline.cls.param.enums.AgingChgMode;

/**
 * 溢缴款还款分配
 * 
 * @author yuyang
 */
@Component
public class P6016DepositHierarchy implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private AgeCodeManager ageCodeManager;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private PaymentHier paymentHier;
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		for (LoanInfo info : infos) {
			if(logger.isDebugEnabled()) {
				logger.debug("溢缴款还款分配, billNo[{}]", info.getLoan().getBillNo());
			}
			
			try{
				if(loanManager.getDepositBal(info.getLoan()).compareTo(BigDecimal.ZERO) <=0) return line;
				if(logger.isDebugEnabled()) 
					logger.debug("depositBalBefore ----- " + info.getLoan().getDepositBal());
				
				//溢缴款还款分配
				paymentHier.depositHier(info);
				if(logger.isDebugEnabled()) 
					logger.debug("depositBalAfter ------ " + info.getLoan().getDepositBal());
				
				loanManager.statLoan(info);
				ageCodeManager.updateAgeCode(info, AgingChgMode.D);
				
			}catch (Exception e) {
				logger.error("溢缴款还款分配, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		return line;
	}
}
