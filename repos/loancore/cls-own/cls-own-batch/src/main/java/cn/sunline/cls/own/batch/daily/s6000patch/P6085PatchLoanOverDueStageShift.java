package cn.sunline.cls.own.batch.daily.s6000patch;

import cn.sunline.cls.base.facility.common.RepayCommonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;

/**
 * 逾期结转调外部系统
 * 
 * @author huyc
 */
public class P6085PatchLoanOverDueStageShift implements ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private RepayCommonService repayCommonService;

	@Override
	public LineItem<LoanInfo> process(LineItem<LoanInfo> line) throws Exception {
		LoanInfo info = line.getLineObject();
		ClsLoan loan = info.getLoan();
		if (logger.isDebugEnabled()) {
			logger.debug("逾期结转调外部系统处理");
			logger.debug("billNo --------------- " + info.getLoan().getBillNo());
		}
		// 先判断当日日终批量结束时借据的逾期状态和上一日日终借据逾期状态是否相等
		repayCommonService.generateShiftExceedStatus( info, loan);
		return line;
	}
}
