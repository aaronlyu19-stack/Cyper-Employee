package cn.sunline.cls.base.facility.loan.backdate;

import static cn.sunline.cls.param.constants.BucketConstants.ACRU_COMP;
import static cn.sunline.cls.param.constants.BucketConstants.ACRU_INT;
import static cn.sunline.cls.param.constants.BucketConstants.ACRU_INT_DELAY;
import static cn.sunline.cls.param.constants.BucketConstants.ACRU_PEN;
import static cn.sunline.cls.param.constants.BucketConstants.ACRU_PEN_PURPOSE;
import static cn.sunline.cls.param.constants.BucketConstants.CTD_LATE_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.CTD_MULCT_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.acruBnps;
import static cn.sunline.cls.param.constants.BucketConstants.transitMap;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.Map.Entry;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.interest.IntAcruManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.util.KcDateUtils;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsBackdateLog;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.BackdateDirection;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 息费回溯管理员
 * TODO出罚金、滞纳金回溯交易
 *
 * @author liruilin
 */
@Service
public class BackdateManager {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private IntAcruManager intAcruManager;
	@Autowired
	private AcctingManager acctingManager;
	@Autowired
	private TermManager termManager;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private BnpManager bnpManager;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	/**
	 * 机构参数isBackdate是且loan逾期 需要回溯
	 *
	 * @param loan
	 * @return
	 */
	public boolean needBackdate(ClsLoan loan) {
		return Constants.isBackdate.getBooleanValue() && loan.getOverDueDate() != null;
	}

	/**
	 * 计算需要回溯的日期
	 *
	 * @param info
	 * @return
	 */
	public int calcBackDay(LoanInfo info, ClsTxn repayTxn) {
		if (repayTxn == null) {
			RespCode.E_999.exception("还款分配回溯失败，找不到还款交易");
		}
		if (info.getLoan().getOverDueDate() == null) {
			return 0;
		}
		// 普通交易还款需要回溯
		// 大于1年的交易, 视为测试环境
		if (KC.date.truncatedDateCompareTo(info.getProcessDate(), KC.date.addYears(repayTxn.getTxnDate(), 1)) > 0) {
			Date newDate = new Date();
			logger.debug("早于1年前的交易, 视为测试环境。交易时间[{}]，系统时间[{}]", repayTxn.getTxnDate(), newDate);
			return KC.date.daysBetween(repayTxn.getTxnDate(), newDate);
		} else {
			return KC.date.daysBetween(KcDateUtils.trunMaxDate(repayTxn.getTxnDate(), info.getLoan().getOverDueDate()), info.getProcessDate());
		}
	}

	/**
	 * 息费回溯
	 *
	 * @param info
	 */
	public void backdate(LoanInfo info) {
		for (ClsTerm term : info.getTermList()) {
			backdateTerm(info, term, info.getTermFeeMap());
		}
	}

	/**
	 * 根据term的pmtDueDate计算罚息升档日期
	 *
	 * @param loan
	 * @param term
	 * @param product
	 * @return
	 */
	public Date calcPenUpDate(ClsLoan loan, ClsTerm term, Product product) {
		Date penUpDate = null;

//		if (loan.getCpdDate() == null) {
//			loan.setCpdDate(term.getPmtDueDate());
//		}
		loan.setOverDueDate(term.getPmtDueDate());
//		loan.setDpdDate(term.getPmtDueDate());

		switch (product.penaltyUpType) {
			case O:
				if (loan.getOverDueDate() != null) {
					penUpDate = KC.date.addDays(loan.getOverDueDate(), product.penaltyUpVal);
				}
				break;
			case C:
//				if (loan.getCpdDate() != null) {
//					penUpDate = KC.date.addDays(loan.getCpdDate(), product.penaltyUpVal);
//				}
				break;
			case D:
//				if (loan.getDpdDate() != null) {
//					penUpDate = KC.date.addDays(loan.getDpdDate(), product.penaltyUpVal);
//				}
				break;
			default:
				break;
		}
		return penUpDate;
	}


	/**
	 * 指定期息费回溯
	 *
	 * @param info
	 * @param term
	 * @param termFeeMap
	 */
	private void backdateTerm(LoanInfo info, ClsTerm term, Map<String, ClsTermFee> termFeeMap) {
		for (Entry<String, String> entry : transitMap.entrySet()) {
			switch (entry.getKey()) {
				case CTD_MULCT_FEE:
					backdateBnpPosting(info, term, termFeeMap, entry.getKey(), entry.getValue(), TxnCode.G302);
					break;
				case CTD_LATE_FEE:
					backdateBnpPosting(info, term, termFeeMap, entry.getKey(), entry.getValue(), TxnCode.G312);
					break;
				default:
					backdateBnp(info, term, termFeeMap, entry.getKey(), entry.getValue());
			}
		}
	}


	/**
	 * 指定期罚金、滞纳金回溯，出交易
	 *
	 * @param info
	 * @param term
	 * @param termFeeMap
	 * @param targetBnp
	 * @param transitBnp
	 * @return
	 */
	private BigDecimal backdateBnpPosting(LoanInfo info, ClsTerm term, Map<String, ClsTermFee> termFeeMap, String targetBnp, String transitBnp, TxnCode txnCode) {
		BigDecimal acruAmt = bnpManager.getDueBnpBal(term, termFeeMap, targetBnp);
		BigDecimal transitAmt = bnpManager.getTransitBnpBal(term, transitBnp);

		// 若在途金额0, backdate一定0
		if (transitAmt.compareTo(BigDecimal.ZERO) <= 0) {
			return BigDecimal.ZERO;
		}

		BigDecimal backdateAmt = BigDecimal.ZERO;
		BigDecimal backdateBal = BigDecimal.ZERO;
		if (transitAmt.compareTo(acruAmt) > 0) {
			backdateAmt = acruAmt;
		} else {
			backdateAmt = transitAmt;
			backdateBal = acruAmt.subtract(transitAmt);
		}

		this.saveBackdateLog(info, info.getBackdateTxn(), term, BackdateDirection.B, targetBnp, backdateAmt);

//		bnpManager.setBnpAmt(loan, term, termFeeMap, targetBnp, backdateBal, DbCrInd.C);

		// 清空在途息费
		bnpManager.setTransitBnpBal(term, transitBnp, BigDecimal.ZERO);
		logger.debug("借据[{}]第[{}]期[{}]发生息费回溯，回溯前金额[{}]，在途累计金额[{}]，回溯金额[{}]，回溯后余额（等候交易入账）[{}]", info.getLoan().getBillNo(), term.getTermNo(), targetBnp, acruAmt, transitAmt, backdateAmt, backdateBal);

		txnManager.postingTxn(info, info.getOrder(), term, txnCode, backdateAmt);
		return backdateAmt;
	}


	/**
	 * 指定期、acruBnp回溯
	 * 如果出现负数，记0
	 *
	 * @param info
	 * @param term
	 * @param termFeeMap
	 * @param targetBnp
	 * @param transitBnp
	 * @return
	 */
	private BigDecimal backdateBnp(LoanInfo info, ClsTerm term, Map<String, ClsTermFee> termFeeMap, String targetBnp, String transitBnp) {
		BigDecimal acruAmt = bnpManager.getAcruBnpBal(term, targetBnp);
		BigDecimal transitAmt = bnpManager.getTransitBnpBal(term, transitBnp);

		// 若在途金额0, backdate一定0
		if (transitAmt.compareTo(BigDecimal.ZERO) <= 0) {
			return BigDecimal.ZERO;
		}

		BigDecimal backdateAmt = BigDecimal.ZERO;
		BigDecimal backdateBal = BigDecimal.ZERO;
		if (transitAmt.compareTo(acruAmt) > 0) {
			backdateAmt = acruAmt;
		} else {
			backdateAmt = transitAmt;
			backdateBal = acruAmt.subtract(transitAmt);
		}

		bnpManager.setAcruBnpBal(term, targetBnp, backdateBal);

		this.saveBackdateLog(info, info.getBackdateTxn(), term, BackdateDirection.B, targetBnp, backdateAmt);

		if (Constants.isDailyAccting.getBooleanValue()) {

			txnManager.saveTxnGl(info.getLoan(), term, targetBnp, backdateAmt.setScale(Constants.RESULT_SCALE, Constants.ROUNDING_MODE), acctingManager.getAcctingBackdateTxnCode(targetBnp), info.getBalSheetMap().get(term.getTermNo()), info.getProcessDate());
			// TODO 回溯会计
//			acctingManager.acctingBackdate(info, term, targetBnp, backdateAmt, info.getBalSheet());
		}

		// 清空在途息费
		bnpManager.setTransitBnpBal(term, transitBnp, BigDecimal.ZERO);
		logger.debug("借据[{}]第[{}]期[{}]发生息费回溯，回溯前金额[{}]，在途累计金额[{}]，回溯金额[{}]，回溯后余额[{}]", info.getLoan().getBillNo(), term.getTermNo(), targetBnp, acruAmt, transitAmt, backdateAmt, backdateBal);
		return backdateAmt;
	}

	/**
	 * 保存回溯日志信息
	 *
	 * @param loanInfo
	 * @param txn
	 * @param targetBnp
	 * @param backdateAmt
	 */
	public void saveBackdateLog(LoanInfo loanInfo, ClsTxn txn, ClsTerm term, BackdateDirection backdateDirection, String targetBnp, BigDecimal backdateAmt) {
		ClsBackdateLog log = new ClsBackdateLog();

		if (loanInfo.getOrder() != null) {
			log.setLoanAcctNo(loanInfo.getOrder().getLoanAcctNo());
			log.setBillNo(loanInfo.getOrder().getBillNo());
			log.setOrderId(loanInfo.getOrder().getOrderId());
		}
		if (loanInfo.getCompenOrder() != null) {
			log.setLoanAcctNo(loanInfo.getCompenOrder().getLoanAcctNo());
			log.setBillNo(loanInfo.getCompenOrder().getBillNo());
			log.setOrderId(loanInfo.getCompenOrder().getFundCompenId());
		}
		log.setTermNo(term.getTermNo());
		log.setTxnSeq(txn.getTxnSeq());
		log.setTxnDate(txn.getTxnDate());
		log.setPostDate(txn.getPostDate());
		log.setBackdateDirection(backdateDirection);
		log.setBnpType(targetBnp);
		log.setBackdateAmt(backdateAmt);
		em.persist(log);
	}

	/**
	 * 息费回溯补偿
	 *
	 * @param info
	 * @param txn
	 * @param penUpDate
	 * @param days
	 */
	public void acruInt(LoanInfo info, ClsTxn txn, Date penUpDate, int days) {
		for (String acruBnp : acruBnps) {
			if (intAcruManager.checkAcru(acruBnp, info.getLoan(), info.getProduct(), days)) {
				switch (acruBnp) {
					case ACRU_INT:
						intAcruManager.acruInt(acruBnp, info, days);
						break;
					case ACRU_INT_DELAY:
						ClsTerm term = termManager.findLastTermO(info);
						if (term == null) {
							logger.warn("借据[{}]找不到延迟利息入账对应期[{}]，无法利息入账", info.getLoan().getBillNo(), KC.date.truncatedCompareTo(info.getProcessDate(), info.getLoan().getExpireDate(), Calendar.DATE) > 0 ? info.getLoan().getTermNo() : info.getLoan().getTermNo() - 1);
							break;
						}
						intAcruManager.acruSingleTerm(info, term, ACRU_INT_DELAY, RadixUtils.getRadixAmt(BucketRadix.UNPAID_PRIN, info.getLoan(), term), info.getLoan().getIntRate(), info.getLoan().getIntRatePeriod(), days);
						break;
					case ACRU_PEN:
						if (info.getLoan().getRepayMethod() == RepayMethod.AT && info.getLoan().getPenRadix() != BucketRadix.UNPAID_PRIN) {
							RespCode.E_002.exception("随借随还产品只能使用未还本金作为罚息基数");
						}

						this.acruPen(info, txn, penUpDate);
						break;
					case ACRU_PEN_PURPOSE:
						// TODO 挪用罚息计息逻辑还不清晰
						logger.info("挪用罚息暂时不计息");
						break;
					case ACRU_COMP:
						// 复利补偿
						logger.info("复利暂时不回溯补偿");
						break;
					default:
						throw new ProcessException("未知的计息类型：" + acruBnp);
				}
			}
		}
	}

	/**
	 * 罚息回溯补偿
	 *
	 * @param info
	 * @param txn
	 * @param penUpDate
	 */
	public void acruPen(LoanInfo info, ClsTxn txn, Date penUpDate) {
		switch (info.getLoan().getPenRadix()) {
			case UNPAID_PRIN:
				acruPenMaxTerm(txn, penUpDate, info);
				break;
			case SCHD_PRIN:
			case SCHD_PRIN_INT:
			case CTD_PRIN:
			case CTD_PRIN_INT:
				// 按期回溯补偿
				for (ClsTerm term : info.getTermList()) {
					acruPenTerm(txn, penUpDate, term, info);
				}
				break;
			case ZERO:
				break;
			default:
				throw new ProcessException(RespCode.E_002.name(), "累计罚息失败，不支持的罚息计息基数" + info.getLoan().getPenRadix());
		}
	}

	private void acruPenTerm(ClsTxn txn, Date penUpDate, ClsTerm term, LoanInfo info) {
		int normalDays = 0;
		int penUpDays = 0;
		if (KcNumberUtils.gtZero(term.getDueBal())) {
			Date beginDate = KcDateUtils.trunMaxDate(txn.getTxnDate(), term.getPmtDueDate());

			if (penUpDate == null || KC.date.truncatedDateCompareTo(penUpDate, info.getProcessDate()) >= 0) {
				// 没有升档日期，或升档在入账日期后 补息日期为 b -> p
				normalDays = KC.date.daysBetween(beginDate, info.getProcessDate());
				logger.debug("罚息回溯补偿，未升档[{}]-[{}]补偿天数[{}]", KC.date.format(beginDate, KC.datetimePattern.DATE), KC.date.format(info.getProcessDate(), KC.datetimePattern.DATE), normalDays);
			} else if (KC.date.truncatedDateCompareTo(penUpDate, beginDate) <= 0) {
				penUpDays = KC.date.daysBetween(beginDate, info.getProcessDate());
				logger.debug("罚息回溯补偿，升档[{}]-[{}]补偿天数[{}]", KC.date.format(beginDate, KC.datetimePattern.DATE), KC.date.format(info.getProcessDate(), KC.datetimePattern.DATE), penUpDays);
			} else {
				normalDays = KC.date.daysBetween(beginDate, penUpDate);
				penUpDays = KC.date.daysBetween(penUpDate, info.getProcessDate());
				logger.debug("罚息回溯补偿，未升档[{}]-[{}]补偿天数[{}]，升档[{}]-[{}]补偿天数[{}]",
						KC.date.format(beginDate, KC.datetimePattern.DATE), KC.date.format(penUpDate, KC.datetimePattern.DATE), normalDays,
						KC.date.format(penUpDate, KC.datetimePattern.DATE), KC.date.format(info.getProcessDate(), KC.datetimePattern.DATE), penUpDays);
			}

			intAcruManager.acruSingleTerm(info, term, ACRU_PEN, RadixUtils.getRadixAmt(info.getLoan().getPenRadix(), info.getLoan(), term), info.getLoan().getPenRate(), info.getLoan().getPenRatePeriod(), normalDays);
			intAcruManager.acruSingleTerm(info, term, ACRU_PEN, RadixUtils.getRadixAmt(info.getLoan().getPenRadix(), info.getLoan(), term), info.getLoan().getPenUpRate(), info.getLoan().getPenRatePeriod(), penUpDays);
		}

	}

	private void acruPenMaxTerm(ClsTxn txn, Date penUpDate, LoanInfo info) {
		int normalDays = 0;
		int penUpDays = 0;
		Date beginDate = KcDateUtils.trunMaxDate(txn.getTxnDate(), info.getLoan().getOverDueDate());

		if (penUpDate == null || KC.date.truncatedDateCompareTo(penUpDate, info.getProcessDate()) >= 0) {
			// 没有升档日期，或升档在入账日期后 补息日期为 b -> p
			normalDays = KC.date.daysBetween(beginDate, info.getProcessDate());
			logger.debug("罚息回溯补偿，未升档[{}]-[{}]补偿天数[{}]", KC.date.format(beginDate, KC.datetimePattern.DATE), KC.date.format(info.getProcessDate(), KC.datetimePattern.DATE), normalDays);
		} else if (KC.date.truncatedDateCompareTo(penUpDate, beginDate) <= 0) {
			penUpDays = KC.date.daysBetween(beginDate, info.getProcessDate());
			logger.debug("罚息回溯补偿，升档[{}]-[{}]补偿天数[{}]", KC.date.format(beginDate, KC.datetimePattern.DATE), KC.date.format(info.getProcessDate(), KC.datetimePattern.DATE), penUpDays);
		} else {
			normalDays = KC.date.daysBetween(beginDate, penUpDate);
			penUpDays = KC.date.daysBetween(penUpDate, info.getProcessDate());
			logger.debug("罚息回溯补偿，未升档[{}]-[{}]补偿天数[{}]，升档[{}]-[{}]补偿天数[{}]，升档[]",
					KC.date.format(beginDate, KC.datetimePattern.DATE), KC.date.format(penUpDate, KC.datetimePattern.DATE), normalDays,
					KC.date.format(penUpDate, KC.datetimePattern.DATE), KC.date.format(info.getProcessDate(), KC.datetimePattern.DATE), penUpDays);
		}

		ClsTerm termO = termManager.findLastTermO(info);
		if (termO == null) {
			logger.warn("借据[{}]找不到罚息入账对应期[{}]，无法罚息入账", info.getLoan().getBillNo(), KC.date.truncatedCompareTo(info.getProcessDate(), info.getLoan().getExpireDate(), Calendar.DATE) > 0 ? info.getLoan().getTermNo() : info.getLoan().getTermNo() - 1);
			return;
		}
		intAcruManager.acruSingleTerm(info, termO, ACRU_PEN, RadixUtils.getRadixAmt(info.getLoan().getPenRadix(), info.getLoan(), null), info.getLoan().getPenRate(), info.getLoan().getPenRatePeriod(), normalDays);
		intAcruManager.acruSingleTerm(info, termO, ACRU_PEN, RadixUtils.getRadixAmt(info.getLoan().getPenRadix(), info.getLoan(), null), info.getLoan().getPenUpRate(), info.getLoan().getPenRatePeriod(), penUpDays);
	}
}
