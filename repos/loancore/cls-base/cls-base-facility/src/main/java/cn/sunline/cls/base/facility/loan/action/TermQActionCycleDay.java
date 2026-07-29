package cn.sunline.cls.base.facility.loan.action;

import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.base.facility.util.KcDateUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.helper.DateEvaluator;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.term.BuilderHelper;
import cn.sunline.cls.base.facility.loan.action.term.ITermBuilder;
import cn.sunline.cls.base.facility.attach.CycleDayChangeItem;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;

/**
 * 变更还款日
 *
 * </br>业务流程：
 * </br>1.变更还款日手续费入账
 * </br>2.期供转移历史表
 * </br>3.计算生效期数（生效的期供）、计算下一还款日
 * </br>4.利息计提补差，重算生效期供的应还利息
 * </br>5.更新生效期供的还款日；顺延后续期供的还款日
 * </b4>6.一些借据的统计信息更新
 *
 * @author Lisy
 */
@Service("termQActionCycleDay")
public class TermQActionCycleDay extends BaseAction {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private BuilderHelper buildHelper;
	@Autowired
	private DateEvaluator dateEvaluator;

	@Override
	protected void process(LoanInfo info, ITermBuilder builder, boolean isTrial) {

		CycleDayChangeItem attachInfo = (CycleDayChangeItem) info.getAttachInfo();
		Product pd = info.getProduct();
		ClsLoan loan = info.getLoan();
		ClsLoanReg loanReg = info.getLoanReg();

		//手续费入账及贷记交易，入到当期
		if (loanReg.getTxnFeeAmt().compareTo(BigDecimal.ZERO) > 0) {
			//入账，借记
			txnManager.postingTxn(info, info.getOrder(), info.getCurrTerm(), TxnCode.T412, loanReg.getTxnFeeAmt());
			//还款，贷记
			txnManager.postingTxn(info, info.getOrder(), info.getCurrTerm(), TxnCode.T422, loanReg.getTxnFeeAmt());
		}

		//生效的期数
		Integer expireTermNo;
		//新账单日
		Integer newCycleDay = attachInfo.getNewCycleDay();
		Integer origCycleDay = loan.getCycleDay();
		//业务日期
		Date processDate = info.getProcessDate();
		//是否更新Loan上的下一账单日
		Boolean updateNextCycleDate = false;

		logger.debug("当前期数[{}]，业务日期[{}]，原下一账单日[{}]，申请变更日[{}]", loan.getTermNo(), KC.date.format(processDate, KC.datetimePattern.DATE), loan.getNextCycleDate(), newCycleDay);

		//上一账单日，用于比较两个账单日间隔是否在最小间隔值内
		Date lastCycleDate = null;

		//新到期还款日
		Date newPmtDueDate = null;

		//首期且未过账单日就变更还款日
		if (loan.getLastCycleDate() == null) {
			logger.debug("业务场景1：首期且未过结息日");
			lastCycleDate = loan.getSetupDate();

			expireTermNo = loan.getTermNo();
			//则需要变更下一账单日
			updateNextCycleDate = true;

			//如果未到账单日，且当天与下一账单日间隔超过一个月，则向前跳月
			if ((KcDateUtils.getMonthOfYear(processDate) < KcDateUtils.getMonthOfYear(loan.getNextCycleDate()) ||
					//考虑跨年的情况
					KcDateUtils.getYear(processDate) < KcDateUtils.getYear(loan.getNextCycleDate()))
					&& KcDateUtils.getDayOfMonth(processDate) < newCycleDay) {
				newPmtDueDate = KC.date.addMonths(KC.date.setDays(loan.getNextCycleDate(), newCycleDay), -1);
			} else {
				newPmtDueDate = KC.date.setDays(loan.getNextCycleDate(), newCycleDay);
			}
		}
		//当月未过账单日
		else if (KcDateUtils.getDayOfMonth(processDate) < origCycleDay && KcDateUtils.getMonthOfYear(processDate) == KcDateUtils.getMonthOfYear(loan.getNextCycleDate())) {
			logger.debug("业务场景2：当月未过结息日");
			expireTermNo = loan.getTermNo();
			//则需要变更下一账单日
			updateNextCycleDate = true;
			//如果新账单日已经在“昨天”，则跳月
			//如果新账单日在业务日期当天，也需要跳月；因为可能已经过了批扣时间
			if (KcDateUtils.getDayOfMonth(processDate) >= newCycleDay) {
				newPmtDueDate = KC.date.addMonths(KC.date.setDays(loan.getNextCycleDate(), newCycleDay), 1);
			} else {
				newPmtDueDate = KC.date.setDays(loan.getNextCycleDate(), newCycleDay);
			}
		} else if (KC.date.isSameDay(processDate, loan.getNextCycleDate())) {
			logger.debug("业务场景3：结息日当天变更");
			//账单日当天，当前期数还未变更，故需去下一期
			expireTermNo = loan.getTermNo() + 1;
			//到了夜间批量时，会在结转时自动顺延下一账单日，故不更新下一账单日字段

			//上一账单日即当天
			lastCycleDate = processDate;
//			
			ClsTerm expireTerm = info.getTermMap().get(expireTermNo);
			if (expireTerm == null) {
				//生效期数已经超出贷款有效期，不再变更
				throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "生效期数超出贷款最大期数");
			}

			newPmtDueDate = KC.date.setDays(expireTerm.getPmtDueDate(), newCycleDay);
		} else {
			logger.debug("业务场景4：当月已过结息日");
			//否则已过账单日，需要更新下一账单日
			updateNextCycleDate = true;
			//已过了账单日，故termNo已增加了，取当期生效
			expireTermNo = loan.getTermNo();

			//如果新账单日在今天之后，也应该向前跳月，否则可能出现这一账期太长的情况
			if (KcDateUtils.getDayOfMonth(processDate) < newCycleDay) {
				newPmtDueDate = KC.date.addMonths(KC.date.setDays(loan.getNextCycleDate(), newCycleDay), -1);
			} else {
				newPmtDueDate = KC.date.setDays(loan.getNextCycleDate(), newCycleDay);
			}
		}

		//如果变更后为当天，则应向后跳一个月；否则可能错过批量
		if (KC.date.isSameDay(newPmtDueDate, info.getProcessDate())) {
			logger.debug("变更后日期为当天，向后跳一个月");
			newPmtDueDate = KC.date.addMonths(newPmtDueDate, 1);
		}

		//如果当天不是账单日，则取上一账单日
		if (lastCycleDate == null) {
			lastCycleDate = loan.getLastCycleDate();
		}

		//账单日当天变更还款日
		if (KC.date.daysBetween(lastCycleDate, newPmtDueDate) < pd.cycleDayChangeTermMinDays.intValue()) {
			//小于间隔容忍日期，跳月
			logger.debug("参数判断小于变更还款日间隔天数，月数+1");
			newPmtDueDate = KC.date.addMonths(newPmtDueDate, 1);
		} else {
			//不跳月
		}

		logger.debug("生效期数[{}]，新到期还款日[{}]", expireTermNo, KC.date.format(newPmtDueDate, KC.datetimePattern.DATE));

		ClsTerm expireTerm = info.getTermMap().get(expireTermNo);

		if (expireTerm != null) {
			//期供转移历史表
			buildHelper.refreshTermReserveUnXfr(info, isTrial);

			if (!expireTerm.getTermStatus().isEnd()) {
				//由于账单日变更，因此生效期的利息产生变更，需要补记；可能为负
				int intFillupDays = KC.date.daysBetween(expireTerm.getPmtDueDate(), newPmtDueDate);

				logger.debug("原到期还款日[{}]", expireTerm.getPmtDueDate());

				expireTerm.setPmtDueDate(newPmtDueDate);
				//更新账单日、到期还款日
				expireTerm.setGraceDate(dateEvaluator.getGraceDate(newPmtDueDate, info.getProduct()));

				logger.debug("更新到期还款日，第[{}]期，到期还款日[{}]，宽限日[{}]", expireTerm.getTermNo(), newPmtDueDate, expireTerm.getGraceDate());

				//补记利息
				BigDecimal dayIntRt = Calculator.calcDayIntRt(info.getLoan().getIntRate(), info.getLoan().getIntRatePeriod());
				// 利息计算基数为未到期本金；可能为负，同样处理
				BigDecimal fillupInt = loan.getXfrOutPrin().multiply(dayIntRt).multiply(new BigDecimal(intFillupDays)).setScale(RESULT_SCALE, ROUNDING_MODE);

				logger.debug("利息补记，期数[{}]，间隔天数[{}]，补记金额[{}]", expireTerm.getTermNo(), intFillupDays, fillupInt);

				//更新期供利息
				expireTerm.setSchdInt(expireTerm.getSchdInt().add(fillupInt));
				expireTerm.setSchdAmt(expireTerm.getSchdAmt().add(fillupInt));
				expireTerm.setSchdTotalAmt(expireTerm.getSchdTotalAmt().add(fillupInt));
				loan.setSchdTotalAmt(loan.getSchdTotalAmt().add(fillupInt));
			} else {
				//已还款的，不做变更，不补差，直接跳过
				logger.debug("该期已做提前还款，结息日不变更，期数[{}]", expireTerm.getTermNo());
			}

			//更新下一账单日
			if (updateNextCycleDate) {
				logger.debug("更新借据上的下一结息日，原结息日[{}]，原账龄提升日[{}]，新结息日[{}]", loan.getNextCycleDate(), loan.getNextAgingDate(), newPmtDueDate);
				loan.setNextCycleDate(newPmtDueDate);
				//如果未做提前还款，则以下日期在结息日时会自动变更，此处就不再变更
				if (!expireTerm.getTermStatus().isEnd()) {
					logger.debug("借据原到期还款日[{}]，宽限日[{}]，约定扣款日[{}]", loan.getPmtDueDate(), loan.getGraceDate(), loan.getDdDate());

					loan.setPmtDueDate(dateEvaluator.getPmtDueDate(loan.getNextCycleDate(), info.getProduct()));
					loan.setGraceDate(dateEvaluator.getGraceDate(expireTerm.getPmtDueDate(), info.getProduct()));
					loan.setDdDate(dateEvaluator.getDdDate(expireTerm.getPmtDueDate(), info.getProduct()));

					logger.debug("更新借据到期还款日[{}]，宽限日[{}]，约定扣款日[{}]", loan.getPmtDueDate(), loan.getGraceDate(), loan.getDdDate());
				}
				loan.setNextAgingDate(dateEvaluator.getNextAgingDate(loan, info.getProduct().agingType));
				logger.debug("更新借据账龄提升日[{}]", loan.getNextAgingDate());
			}

			//修改后面的期的到期还款日
			for (Integer termNo = expireTermNo + 1; termNo <= loan.getLoanTerm(); termNo++) {
				ClsTerm term = info.getTermMap().get(termNo);

				newPmtDueDate = DateUtils.getNextCycleDate(newPmtDueDate, info.getProduct(), info.getLoanReg().getRepayMethod(), loan.getCycleInterval());

				if (!term.getTermStatus().isEnd()) {
					logger.debug("原到期还款日[{}]", term.getPmtDueDate());
					term.setPmtDueDate(newPmtDueDate);
					term.setGraceDate(dateEvaluator.getGraceDate(newPmtDueDate, info.getProduct()));
					logger.debug("更新到期还款日，第[{}]期，到期还款日[{}]，宽限日[{}]", term.getTermNo(), newPmtDueDate, term.getGraceDate());
				} else {
					logger.debug("该期已做提前还款，结息日不变更，期数[{}]", term.getTermNo());
				}
			}
		} else {
			//生效期数已经超出贷款有效期，不再变更
			throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "生效期数超出贷款最大期数");
		}

		// 更新loan
		loan.setCycleDay(newCycleDay);
		loan.setCycleChangeCnt(loan.getCycleChangeCnt() + 1);

		// 更新到期还款日
		ClsTerm term = info.getTermMap().get(loan.getLoanTerm());
		loan.setExpireDate(term.getPmtDueDate());

		// 记录贷款事件
		loanManager.saveLoanEvent(info.getLoan(), LoanEventConstants.CYCLE_DAY_CHANGE, info.getProcessTime(), "账单日变更成功, 由[" + origCycleDay + "]变更为[" + attachInfo.getNewCycleDay() + "],生效期数[" + expireTermNo + "]");
	}

}
