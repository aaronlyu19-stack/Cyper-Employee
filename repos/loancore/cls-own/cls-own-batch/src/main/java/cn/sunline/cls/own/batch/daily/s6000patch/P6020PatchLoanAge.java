package cn.sunline.cls.own.batch.daily.s6000patch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.helper.DateEvaluator;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.posting.AgeCodeManager;
import cn.sunline.cls.param.enums.AgingChgMode;
import cn.sunline.common.KC;

/**
 * 提升账龄处理
 * 
 * @author yuyang
 */
public class P6020PatchLoanAge implements ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private AgeCodeManager ageCodeManager;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private DateEvaluator dateEvaluator;

	@Override
	public LineItem<LoanInfo> process(LineItem<LoanInfo> line) throws Exception {
		LoanInfo info = line.getLineObject();
		if(logger.isDebugEnabled()) {
			logger.debug("提升账龄处理, billNo[{}]", info.getLoan().getBillNo());
		}
		try{
			if(KC.date.truncatedDateCompareTo(info.getLoan().getNextAgingDate(), info.getProcessDate()) >0) return line;
			loanManager.statLoan(info);
			ageCodeManager.updateAgeCode(info, AgingChgMode.C);
			// 计算下个账龄提升日期
			info.getLoan().setNextAgingDate(dateEvaluator.getNextDate(info.getLoan().getNextAgingDate(), info.getLoan().getRepayMethod(), info.getProduct().cycleTypeMap.get(info.getLoan().getRepayMethod()), info.getLoan().getCycleInterval()));
		}catch (Exception e) {
			logger.error("提升账龄处理作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
			throw e;
		}
		return line;
	}
}
