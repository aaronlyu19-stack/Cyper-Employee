package cn.sunline.cls.own.batch.daily.s6000patch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.xfr.Transfer;
import cn.sunline.cls.base.facility.loan.xfr.TransferFactory;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.common.KC;

/**
 * 结息日期供结转
 * 
 * @author yuyang
 */
public class P6010PatchLoanTransfer implements ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private TransferFactory transferFactory;
	@Autowired
	private LoanManager loanManager;
	
	@Override
	public LineItem<LoanInfo> process(LineItem<LoanInfo> line) throws Exception {
		LoanInfo info = line.getLineObject();
		if(logger.isDebugEnabled()) {
			logger.debug("期供结转作业,billNo[{}],nextCycleDate[{}],expireDate[{}]", info.getLoan().getBillNo() 
					,KC.date.format(info.getLoan().getNextCycleDate(), KC.datetimePattern.DATE)
					,KC.date.format(info.getLoan().getExpireDate(), KC.datetimePattern.DATE));
		}
		
		try{
			ClsLoan loan = info.getLoan();
			if(KC.date.truncatedDateCompareTo(loan.getNextCycleDate(), info.getProcessDate()) >0) return line;
			
			logger.debug("借据[{}]第[{}]期结转开始", info.getLoan().getBillNo(), info.getLoan().getTermNo());
			
			// 正常转移
			Transfer transfer = transferFactory.defineXfr(loan.getRepayMethod().getXfrIn());
			transfer.cycleDayXfr(info, info.getCurrTerm());
			
			
			// 期数翻盘
			if(loan.getTermNo().intValue() != loan.getLoanTerm().intValue()){
				loan.setTermNo(loan.getTermNo() +1);
			}
			
			if(info.getCurrTerm() != null){
				info.setCurrTerm(info.getTermMap().get(loan.getTermNo()));
			}
			
			// 更新loan
			loanManager.statLoan(info);
		}catch (Exception e) {
			logger.error("期供结转作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
			throw e;
		}
		return line;
	}
}
