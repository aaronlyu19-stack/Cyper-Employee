package cn.sunline.cls.own.batch.daily.s6000patch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.interest.IntAcruManager;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;

/**
 * 当日利息累计
 * 
 * @author liruilin
 */
public class P6027PatchInterestAcruToday implements ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());	
	
	@Autowired
	private IntAcruManager intAcruManager;
	
	@Override
	public LineItem<LoanInfo> process(LineItem<LoanInfo> line) throws Exception {
		LoanInfo info = line.getLineObject();
		if(logger.isDebugEnabled()) {
			logger.debug("当日利息累计处理, billNo[{}]", info.getLoan().getBillNo());
		}
		try{
			ClsTerm term = info.getOrigCurrTerm();
			int days = DateUtils.getOverDueDays(term.getPmtDueDate(), info.getProcessDate(), info.isBatch());
			logger.info("借据号:{}计算出需要补计罚息的天数为:{}",term.getBillNo(), days);
			// 利息补记
			intAcruManager.acruAllInt(info, days);
		}catch (Exception e) {
			logger.error("当日计息作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
			throw e;
		}
		return line;
	}
}
