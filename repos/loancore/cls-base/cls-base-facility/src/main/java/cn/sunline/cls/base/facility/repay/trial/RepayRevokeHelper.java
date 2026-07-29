package cn.sunline.cls.base.facility.repay.trial;

import cn.sunline.cls.base.facility.attach.RepayItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.helper.DateEvaluator;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.interest.IntAcruManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.KC;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.sunline.cls.base.facility.constants.Constants.*;
import static cn.sunline.cls.param.constants.BucketConstants.*;
import static cn.sunline.cls.param.enums.BucketRadix.UNPAID_PRIN;
import static cn.sunline.cls.param.enums.BucketRadix.ZERO;

/**
 * 还款回溯 日期动作分析
 * 日期段
 * 	0
 * 		还款日期 == 冲正日期
 * 			还款当日冲正
 * 				不需要回溯、补记
 * 				冲正还款金额
 * 					本金、利息、逾期利息、罚息、费
 * 				交易流水、会计流水
 * 				如果在宽限期内
 * 					补记逾期利息
 * 						冲正日 - 到期日
 * 					补记罚息
 * 						冲正日 - 到期日
 * 	0.0
 * 		还款日 -》冲正日 -》到期日  -》宽限日
 * 			同0
 * 			利息计提处理
 * 				原还款利息>计提利息时需要冲正
 * 	1
 * 		还款日 -》到期日 -》冲正日 -》宽限日
 * 			逾期利息
 * 				> 0 回溯
 * 				补记
 * 				冲正日-到期日
 * 			罚息
 * 				> 0 回溯
 * 				补记
 * 				冲正日-到期日
 * 			冲正还款金额
 * 				本金、利息、逾期利息、罚息、费
 * 			交易流水、会计流水
 * 	2
 * 		还款日 -》到期日 -》宽限日 -》冲正日
 * 			逾期利息
 * 				不处理
 * 			同1
 * 	3
 * 		到期日 -》还款日 -》冲正日 -》宽限日
 * 			逾期利息
 * 				> 0 回溯
 * 				补记
 * 				冲正日-还款日
 * 			罚息
 * 				> 0 回溯
 * 				补记
 * 				冲正日-还款日
 * 			冲正还款金额
 * 				本金、利息、逾期利息、罚息、费
 * 			交易流水、会计流水
 * 	4
 * 		到期日 -》还款日 -》宽限日 -》冲正日
 * 			逾期利息
 * 				不处理
 * 			同3
 * 	5
 * 		到期日 -》宽限日 -》还款日 -》冲正日
 * 			逾期利息
 * 				不处理
 * 			同3
 */
@Component
public class RepayRevokeHelper {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private AcctingManager acctingManager;
	@Autowired
	private IntAcruManager intAcruManager;
	@Autowired
	private DateEvaluator dateEvaluator;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private TermManager termManager;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private BnpManager bnpManager;

	public static final String ACRU_LOG_PATTERN = "借据［{}］第［{}］期［{}］成分，基数金额[{}]，日利率[{}]，天数［{}］，累计金额［{}］";

	private static final int LOAN_STATUS_HST_LENGTH = 36;

	// 还款冲正时bnptype转bnp   原代码只处理了这几种bnp
	private static final BiMap<String, String> bnpType2Bnp = HashBiMap.create();

	static {
		bnpType2Bnp.put(BucketConstants.PRINCIPAL, BucketConstants.CTD_PRINCIPAL);
		bnpType2Bnp.put(BucketConstants.INTEREST, BucketConstants.CTD_INTEREST);
		bnpType2Bnp.put(BucketConstants.LOAN_SERV_FEE, BucketConstants.CTD_LOAN_SERV_FEE);
		bnpType2Bnp.put(BucketConstants.PENALTY, BucketConstants.ACRU_PEN);
		bnpType2Bnp.put(BucketConstants.INTEREST_DELAY, ACRU_INT_DELAY);
		bnpType2Bnp.put(BucketConstants.TXN_FEE, BucketConstants.CTD_TXN_FEE); // FIXME 如果修改了展期手续费存放地址此处需要修改
	}


	/**
	 * @param loan
	 * @param repayTxn
	 * @param repayTxnGls
	 * @param repayItem
	 * @param info
	 * @param reg
	 */
	public void revokeBnpService(ClsLoan loan, ClsTxn repayTxn, List<ClsTxnGl> repayTxnGls,
								 RepayItem repayItem, LoanInfo info /* 不知道为啥服务里不王info里放值 */,
								 ClsRepayReg reg) {
		// 根据需求不考虑还多期的情况
		info.setLoan(loan);
		ClsTerm term = termManager.findClsTermByBillNoAndTermNo(repayTxn.getBillNo(), repayTxnGls.get(0).getTermNo());

		// 获取还款余额成分对应的金额map  key：通过txn的bnpType转为bnp  value：入账金融
		Map<String, BigDecimal> repayBnpAmt = repayTxnGls.parallelStream().collect(
				Collectors.toMap(txnGl -> {
					String bnp = bnpType2Bnp.get(txnGl.getBnpType());
					if (StringUtils.isBlank(bnp)) { // bnp转化失败
						logger.warn("bnp转化失败，txngl[{}]对应的余额成分类型[{}]，无法转换为bnp，保存为空串");
					}
					return bnp;
				}, txnGl -> txnGl.getBnpAmt()));

		logger.info("还款撤销处理，pmtDueDat[{}], graceDate[{}], repayDate[{}], processDate[{}]"
				, this.dateSafeformat(term.getPmtDueDate())
				, this.dateSafeformat(term.getGraceDate())
				, this.dateSafeformat(reg.getApplyTime())
				, this.dateSafeformat(info.getProcessDate())
		);

		int backDateDays = 0; //回溯 、补记天数
		// 正式开始分日期场景 处理还款冲正
		if (KC.date.truncatedDateCompareTo(reg.getApplyTime(), info.getProcessDate()) == 0) {
			// 0 还款当天撤销

			// 0.1 还款撤销
			doRepayBnpRevoke(loan, term, repayTxn, repayItem, reg, repayBnpAmt, info);

			// 0.2 宽限期内还款撤销 需要补记罚息
			backDateDays = KC.date.daysBetween(term.getPmtDueDate(), info.getProcessDate());
			if (backDateDays > 0) {
				// TODO 逾期利息补记 罚息补记
			}
		} else if (KC.date.truncatedDateCompareTo(info.getProcessDate(), term.getPmtDueDate()) <= 0) {
			// 00 还款冲正时 还款期未到期

			// 00.1 还款撤销
			doRepayBnpRevoke(loan, term, repayTxn, repayItem, reg, repayBnpAmt, info);

			//00.2 计提处理
			BigDecimal acctingInt = calcAcctingInt(loan, term, info);
			acctingManager.acctingInt(info, term, TxnCode.G991, acctingInt.subtract(term.getAcctingInt()), acctingInt);
		} else {
			// 其他1、2、3、4、5场景 统一处理  计算回溯/补记天数
			if (KC.date.truncatedDateCompareTo(reg.getApplyTime(), term.getPmtDueDate()) <= 0) {
				backDateDays = KC.date.daysBetween(term.getPmtDueDate(), info.getProcessDate());
			} else {
				backDateDays = KC.date.daysBetween(reg.getApplyTime(), info.getProcessDate());
			}
			if (backDateDays > 0) {

				// 借助现有逻辑 累计逾期利息、罚息
				if(term.getAcruIntDelay().compareTo(BigDecimal.ZERO) > 0 && KC.date.truncatedDateCompareTo(info.getProcessDate(), term.getGraceDate()) <= 0){
					// 回溯 日期反向 计息 会计流水是负金额 而不是冲正交易码  transitAcru  Backdatelog 不处理
					intAcruManager.acruSingleTerm(info, term, ACRU_INT_DELAY, RadixUtils.getRadixAmt(BucketRadix.CTD_PRIN, loan, term), loan.getIntRate(), loan.getIntRatePeriod(), -backDateDays);
				} else {
					logger.debug("本次还款撤销时，不需要处理逾期利息");
				}

				penBackDate(loan, term, -backDateDays, info);
			}

			// 还款冲正
			doRepayBnpRevoke(loan, term, repayTxn, repayItem, reg, repayBnpAmt, info);

			if (backDateDays > 0) {
				// 借助现有逻辑 累计逾期利息、罚息
				intAcruManager.acruSingleTerm(info, term, ACRU_INT_DELAY, RadixUtils.getRadixAmt(BucketRadix.CTD_PRIN, loan, term), loan.getIntRate(), loan.getIntRatePeriod(), -backDateDays);

				penBackDate(loan, term, backDateDays, info);
			}

		}

		// 更新loan lastRepayDate 统计loan上金额
		loanManager.statLoan(info);
	}

	/**
	 * 罚息累计
	 * @param loan
	 * @param term
	 * @param backDateDays
	 * @param info
	 */
	private void penBackDate(ClsLoan loan, ClsTerm term, int backDateDays, LoanInfo info) {
		// 获取罚息利率
		BigDecimal rate = BigDecimal.ZERO;
		if(info.getLoan().getPenUpDate() == null){
			rate = info.getLoan().getPenRate();
		} else {
			rate = info.getLoan().getPenUpRate();
			logger.debug("罚息已升档，按照升档罚息利率[{}]计算", rate);
		}
		if(info.getLoan().getRepayMethod() == RepayMethod.AT && info.getLoan().getPenRadix() != UNPAID_PRIN){
			RespCode.E_002.exception("随借随还产品只能使用未还本金作为罚息基数");
		}

		if(info.getLoan().getPenRadix() == UNPAID_PRIN){
			RespCode.E_002.exception("使用未还本金计算罚息的贷款，不支持还款撤销");
		} else if (info.getLoan().getPenRadix() == ZERO){
			return;
		} else {
			intAcruManager.acruSingleTerm(info, term, ACRU_PEN, RadixUtils.getRadixAmt(info.getLoan().getPenRadix(), info.getLoan(), term), loan.getIntRate(), loan.getIntRatePeriod(), backDateDays);
		}

	}

	private String dateSafeformat(Date date) {
		if(date ==  null){
			return "";
		}
		return KC.date.format(date, "yyyy-MM-dd");
	}


	/**
	 * 计算计提金额
	 *
	 * @param loan
	 * @param term
	 * @param acctingIntBeginDate
	 * @param info
	 * @return
	 */
	private BigDecimal calcAcctingInt(ClsLoan loan, ClsTerm term, LoanInfo info) {
		// 计算计息金额
		BigDecimal baseAmt = bnpManager.getDueBnpBal(term, info.getTermFeeMap(), CTD_PRINCIPAL).add(bnpManager.getDueBnpBal(term, info.getTermFeeMap(), PAST_PRINCIPAL));

		// 计算日利率
		BigDecimal dailyRate = Calculator.calcDayIntRt(loan.getIntRate(), loan.getIntRatePeriod());

		// 计息天数
		Date acctingIntBeginDate = null;//获取上一期到期日期 作为计提开始日期
		if (term.getTermNo() == 1) {
			acctingIntBeginDate = loan.getSetupDate();
		} else {
			ClsTerm lastTerm = termManager.findClsTermByBillNoAndTermNo(loan.getBillNo(), term.getTermNo() - 1);
			acctingIntBeginDate = lastTerm.getPmtDueDate();
		}
		int days = KC.date.getIntervalDays(acctingIntBeginDate, info.getProcessDate());
		BigDecimal acctingInt = Calculator.calcAcruAmt(baseAmt, dailyRate, days).setScale(RESULT_SCALE, ROUNDING_MODE);
		logger.debug(ACRU_LOG_PATTERN, loan.getBillNo(), term.getTermNo(), "acctingInt", baseAmt, dailyRate, days, acctingInt );
		return acctingInt;
	}

	public static void main(String[] args) {
		String fromStr = "20181101230000";
		String toStr = "20181102000000";
		String formatePattern = "yyyyMMddHHmmss";
		System.out.println(KC.date.daysBetween(KC.date.parse(fromStr, formatePattern), KC.date.parse(toStr, formatePattern)));
	}


	/**
	 * 执行还款撤销
	 *
	 * @param loan
	 * @param term
	 * @param repayTxn
	 * @param repayItem
	 * @param reg
	 * @param repayBnpAmt
	 * @param info
	 */
	private void doRepayBnpRevoke(ClsLoan loan, ClsTerm term, ClsTxn repayTxn, RepayItem repayItem, ClsRepayReg reg, Map<String, BigDecimal> repayBnpAmt, LoanInfo info) {
		// 更新原txn状态 ，目前代码没留口子
		// 生成还款撤销txn
		ClsTxn revokeTxn = txnManager.saveTxn(loan, null, TxnCode.V806, repayTxn.getPostAmt(), info.getProcessDate(), info.getProcessTime());

		// 更新termbnp金额 due金额 已还金额 tot金额
		for (Map.Entry<String, BigDecimal> entry : repayBnpAmt.entrySet()) {// 遍历bnp金额 冲正
			if (StringUtils.isBlank(entry.getKey())) {
				continue;// 跳过非正常bnp 构建map时已经输出warn日志
			}
			bnpManager.updateDueBnpBal(loan, term, info.getTermFeeMap(), entry.getKey(), entry.getValue(), DbCrInd.D);
			bnpManager.addPaidBnpBal(loan, term, info.getTermFeeMap(), entry.getKey(), entry.getValue().negate()); //冲正 paid 负金额

			// 更新tot金额
			bnpManager.addTotSchdBnp(loan, term, info.getTermFeeMap(), entry.getKey(), entry.getValue().negate());

			BalSheet balSheet = acctingManager.getBalSheet(term, info.getProcessDate(), info.isBatch());

			// 生成txnGl
			txnManager.saveTxnGl(null, loan, term, revokeTxn, bnpType2Bnp.inverse().get(entry.getKey()), entry.getValue(), balSheet, info.getProcessDate());
		}

		// 更新term上状态 日期 term上还清日期 termstatus loanStatus
		if (term.getTermStatus() == TermStatus.S) {
			loan.setPaidOutTermNo(loan.getPaidOutTermNo() - 1);
		}

		if (KC.date.truncatedDateCompareTo(info.getProcessDate(), term.getPmtDueDate()) > 0) {
			term.setTermStatus(TermStatus.O);
			if (loan.getLoanStatus().isEnd()) {
				loan.setLoanStatus(LoanStatus.O);
			}
		} else {
			term.setTermStatus(TermStatus.U);
			if (loan.getLoanStatus().isEnd()) {
				loan.setLoanStatus(LoanStatus.N);
			}
		}
		term.setPaidOutDate(null);
		term.setPaidOutTime(null);
	}


}
