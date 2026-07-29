package cn.sunline.cls.own.batch.daily.s6000;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;

/**
 * 正常利息计提
 *
 * @author liruilin
 */
public class P6055InterestAccting implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private AcctingManager acctingManager;

	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		for (LoanInfo info : infos) {
			logger.debug("batchDate[{}]，正常利息计提，借据号[{}]，", KC.date.format(info.getProcessDate(), KC.datetimePattern.DATE), info.getLoan().getBillNo());
			
			try {
				if (info.getLoan().getRepayMethod() == RepayMethod.AT) {
					logger.debug("随借随还暂不计提");
					return line;
				}
				
				ClsTerm term = info.getCurrTerm();
				if (term == null || term.getTermStatus() != TermStatus.U) {
					logger.debug("当期不计提");
					return line;
				}
				logger.debug("计提开始");
				BigDecimal acctingAmt = BigDecimal.ZERO;
				BigDecimal acctingBal = term.getSchdInt();
				
				// 算头不算尾
				if (KC.date.isSameDay(KC.date.addDays(term.getPmtDueDate(), -1), info.getProcessDate())) {
					logger.debug("按日计提期末补差");
					// 补差
					acctingAmt = term.getSchdInt().subtract(term.getAcctingInt()).setScale(RESULT_SCALE, ROUNDING_MODE);
					// 且清零acctingAmt
				} else {
					// 按日息计算
					acctingBal = acctingManager.calcAcctingBal(info.getLoan(), info.getProcessDate());
					if (acctingBal.compareTo(term.getSchdInt()) > 0) {
						// 超过schdInt则使用schdInt
						acctingBal = term.getSchdInt();
					}
					acctingAmt = acctingBal.subtract(term.getAcctingInt());
				}
				
				// 利息计提
				acctingManager.acctingInt(info, term, TxnCode.G991, acctingAmt, acctingBal);
				
			} catch (Exception e) {
				logger.error("利息补计作业异常, 合同号{}, 借据号{}", info.getLoan().getLoanAcctNo(), info.getLoan().getBillNo());
				throw e;
			}
		}
		return line;
	}

}
