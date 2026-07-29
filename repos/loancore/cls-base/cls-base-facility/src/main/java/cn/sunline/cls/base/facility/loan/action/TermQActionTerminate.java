package cn.sunline.cls.base.facility.loan.action;

import static cn.sunline.cls.base.facility.constants.BlockCodeConstants.BLOCK_CODE_T;
import static cn.sunline.cls.param.constants.BucketConstants.GUARANTEE_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.LOAN_SERV_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.TERM_SERV_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.settleBnps;

import java.math.BigDecimal;

import cn.sunline.cls.base.facility.loan.action.BaseAction;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.loan.action.term.BuildInfo;
import cn.sunline.cls.base.facility.loan.action.term.BuilderHelper;
import cn.sunline.cls.base.facility.loan.action.term.ITermBuilder;
import cn.sunline.cls.base.facility.loan.interest.IntSettleManager;
import cn.sunline.cls.base.facility.loan.xfr.TransferFactory;
import cn.sunline.cls.base.facility.posting.BlockCodeManager;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.posting.PaymentHier;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;

/**
 * 固定期限终止
 *
 * @author yuyang
 */
@Service("termQActionTerminate")
public class TermQActionTerminate extends BaseAction {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BlockCodeManager blockCodeManager;
	@Autowired
	private IntSettleManager intSettleManager;
	@Autowired
	private TransferFactory transferFactory;
	@Autowired
	private AcctingManager acctingManager;
	@Autowired
	private BuilderHelper buildHelper;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private TermManager termManager;
	@Autowired
	private PaymentHier paymentHier;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private BnpManager bnpManager;

	@Override
	protected void process(LoanInfo info, ITermBuilder builder, boolean isTrial) {
		ClsLoan loan = info.getLoan();
		logger.debug("借据[{}]终止执行开始", loan.getBillNo());
		// 记录term balSheet值
		acctingManager.loadBalSheet(info);

		ClsTerm nextTerm = buildHelper.refreshTermReserveCurr(info, isTrial);

		// 往期结息
		for (ClsTerm term : info.getTermList()) {
			logger.debug("往期期供处理, 第[{}]期", term.getTermNo());
			for (String bnp : settleBnps) {
				intSettleManager.settleTermInt(info, term, bnp);
			}
		}

		ClsTerm term;
		if (nextTerm != null) {
			logger.debug("下期期供处理, 第[{}]期", nextTerm.getTermNo());
			// 存在未结转的期 过了expiredDate后直接在批量中处理了

			boolean isCycdate = KC.date.truncatedDateCompareTo(info.getProcessDate(), loan.getNextCycleDate()) == 0;
			boolean isCurr = nextTerm.getTermNo() == loan.getTermNo();

			if (info.isBatch() && isCycdate) {

				// 移除当期
				ClsTerm currTerm = info.getTermMap().get(loan.getTermNo());
				if (currTerm != null) {
					buildHelper.removeTermInfo(info, currTerm, isTrial);
				}

				// 更新当前期 loan的termNo回滚
				loan.setTermNo(loan.getTermNo() - 1);
				logger.debug("周期日批量终止(当期已结转)，loan期数回滚为[{}]", loan.getTermNo());

				term = info.getTermMap().get(loan.getTermNo());
				term.setSchdPrin(term.getSchdPrin().add(loan.getXfrOutPrin()));
				term.setSchdAmt(term.getSchdAmt().add(loan.getXfrOutPrin()));
				term.setSchdTotalAmt(term.getSchdTotalAmt().add(loan.getXfrOutPrin()));
				term.setCtdPrin(term.getCtdPrin().add(loan.getXfrOutPrin()));
				term.setDueBal(term.getDueBal().add(loan.getXfrOutPrin()));
				
				loan.setSchdTotalAmt(loan.getSchdTotalAmt().add(loan.getXfrOutPrin()));
				// 终止本金转入交易
				txnManager.postingTxn(info, info.getOrder(), term, TxnCode.G105, loan.getXfrOutPrin());

			} else {
				logger.debug("非批量周期日重算还款计划");

//				Map<String, ClsTermFee> termFeeMap = null;
//				if (isCurr) {
//					// 是当前期,移除当前期
//					termFeeMap = buildHelper.removeTermInfo(info, nextTerm, isTrial);
//				} else {
//					termFeeMap = Maps.newHashMap();
//				}

				// 不是周期日，没有结转下来
				builder.build(info, BuildInfo.buildInfo(loan.getXfrOutPrin(), nextTerm.getAcctingInt(), info.getProcessDate(), nextTerm.getTermNo()), isTrial);
				term = info.getTermMap().get(loan.getTermNo());
				// term.setTermStatus(TermStatus.O);
				//
				// // 终止本金转入交易
				// txnManager.postingTxn(info, info.getOrder(), term, TxnCode.G105, loan.getXfrOutPrin());
				// term.setCtdPrin(term.getSchdPrin());

				// 结息, 当天不计息
				term.setAcctingInt(nextTerm.getAcctingInt());

				if (isCycdate && isCurr) {
					//是还款日并且是当期（未提前还款），需要收取费用
					// 更新固定费
					bnpManager.setSchdServFeeBal(loan, term, null, LOAN_SERV_FEE, nextTerm.getSchdLoanServFee());
					bnpManager.setSchdServFeeBal(loan, term, null, TERM_SERV_FEE, nextTerm.getSchdTermFee());
					bnpManager.setSchdServFeeBal(loan, term, null, GUARANTEE_FEE, nextTerm.getSchdGuaranteeFee());
				}

				for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()) {
					ClsTermFee termFee = info.getTermFeeMap().get(termManager.getTermFeeKey(nextTerm.getTermNo(), loanFeeDef.getLoanFeeCd()));
					BigDecimal feeAmt = termFee.getSchdFeeAmt();
					if (feeAmt != null && KcNumberUtils.gtZero(feeAmt)) {
						// 更新应还
						bnpManager.setSchdServFeeBal(loan, term, termFee, loanFeeDef.getLoanFeeCd(), feeAmt);
					}
				}

				transferFactory.defineXfr(loan.getRepayMethod().getXfrIn()).cycleDayXfr(info, term);

				// txnManager.postingTxn(info, info.getOrder(), term, TxnCode.G201, nextTerm.getAcctingInt());

			}

			if (KcNumberUtils.gtZero(loan.getDepositBal())) {
				// 还存在溢缴款则分配
				paymentHier.depositHier(info);
				loanManager.statLoan(info);
			}


			// 统计一下
			buildHelper.statFee(info, loan);
			loanManager.statLoan(info);

			// 更新借据
			loan.setLoanTerm(loan.getTermNo());
			loan.setXfrOutPrin(BigDecimal.ZERO);
			loan.setExpireDate(info.getProcessDate());
			loanManager.updateLoanStatusHst(loan);
			loan.setLoanStatus(LoanStatus.T);
			loan.setBlockCode(blockCodeManager.addBlockCode(loan.getBlockCode(), BLOCK_CODE_T));

			// 更新合同
			info.getContr().setBlockCode(blockCodeManager.addBlockCode(info.getContr().getBlockCode(), BLOCK_CODE_T));
		}

		// 事件记录
		if (!isTrial) {
			loanManager.saveLoanEvent(info.getLoan(), LoanEventConstants.TERMINATE, info.getProcessTime(), "贷款已终止, 终止原因[" + info.getLoan().getTerminateReason() + "|" + info.getLoan().getTerminateReason().getDesc() + "]");
		}

	}

}
