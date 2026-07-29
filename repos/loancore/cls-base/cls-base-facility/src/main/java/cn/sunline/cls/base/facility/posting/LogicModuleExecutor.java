package cn.sunline.cls.base.facility.posting;

import java.math.BigDecimal;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.manager.StmtManager;
import cn.sunline.cls.base.facility.manager.TermExtManager;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.KC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.interest.IntSettleManager;
import cn.sunline.cls.base.facility.loan.xfr.Transfer;
import cn.sunline.cls.base.facility.loan.xfr.TransferFactory;
import cn.sunline.cls.base.facility.manager.RepayManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.yer.dictionary.enums.RespCode;

import static cn.sunline.cls.param.constants.BucketConstants.*;

/**
 * 交易入账逻辑模块
 * 
 * @author yuyang
 */
@Component
public class LogicModuleExecutor {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	private static final String EXEC_CREDIT_ERROR = "贷调金额不能大于余额: ";
	
	@Autowired
	private IntSettleManager intSettleManager;
	@Autowired
	private TransferFactory transferFactory;
	@Autowired
	private AgeCodeManager ageCodeManager;
	@Autowired
	private AcctingManager acctingManager;
	@Autowired
	private RepayManager repayManager;
	@Autowired
	private PaymentHier paymentHier;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private BnpManager bnpManager;
	@Autowired
	private TxnManager txnManager;
	
	@Autowired
	private TermManager termManager;
	
	@Autowired
	private SystemStatusService systemStatusService;

	@Autowired
	private StmtManager stmtManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private TermExtManager termExtManager;

	/**
	 * 执行入账逻辑模块
	 * @param info
	 * @param txn
	 * @param processTerm
	 * @param processTermFee
	 * @return
	 */
	public PostingFlag executeLogicModule(LoanInfo info, ClsTxn txn,ClsTerm processTerm, ClsTermFee processTermFee) {
		logger.debug("executeLogicalModule - " + txn.getTxnCode().getLogicModule());
		
		switch (txn.getTxnCode().getLogicModule()) {
			case PRIN_D:	this.defaultLogicMoudel(info, txn, processTerm, CTD_PRINCIPAL, PRINCIPAL);							return PostingFlag.F00;
			case PRIN_C:	this.principalCredit(info, txn,processTerm);														return PostingFlag.F00;

			case PRIN_D_ADJ:	 this.financialShAdjustPost(info, txn, processTerm, CTD_PRINCIPAL, PRINCIPAL, null);				return PostingFlag.F00;
			case PRIN_C_ADJ:	 this.financialShAdjustPost(info, txn, processTerm, CTD_PRINCIPAL, PRINCIPAL, false);				 return PostingFlag.F00;

			case INT_D:	this.defaultLogicMoudel(info, txn, processTerm, CTD_INTEREST, INTEREST);							return PostingFlag.F00;
			case INT_C:	this.defaultLogicMoudel(info, txn, processTerm, CTD_INTEREST, INTEREST);							return PostingFlag.F00;
			case INT_D_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_INTEREST, INTEREST, null);						return PostingFlag.F00;
			case INT_C_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_INTEREST, INTEREST, false);					return PostingFlag.F00;

			case INTDELAY_D:	this.defaultLogicMoudel(info, txn, processTerm, CTD_INTEREST_DELAY, INTEREST_DELAY);				return PostingFlag.F00;
			case INTDELAY_C:	this.defaultLogicMoudel(info, txn, processTerm, CTD_INTEREST_DELAY, INTEREST_DELAY);				return PostingFlag.F00;
			case INTDELAY_D_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_INTEREST_DELAY, INTEREST_DELAY, null);			return PostingFlag.F00;
			case INTDELAY_C_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_INTEREST_DELAY, INTEREST_DELAY, false);		return PostingFlag.F00;

			case PEN_D:	this.defaultLogicMoudel(info, txn, processTerm, CTD_PENALTY, PENALTY);								return PostingFlag.F00;
			case PEN_C:	this.defaultLogicMoudel(info, txn, processTerm, CTD_PENALTY, PENALTY);								return PostingFlag.F00;
			case PEN_D_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_PENALTY, PENALTY, null);						return PostingFlag.F00;
			case PEN_C_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_PENALTY, PENALTY, false);						return PostingFlag.F00;
			case PEN_C_WAV:	this.financialAdjustPost(info, txn, processTerm, CTD_PENALTY, PENALTY, true);						return PostingFlag.F00;

			case PENPURPOSE_D:	this.defaultLogicMoudel(info, txn, processTerm, CTD_PENALTY_PURPOSE, PENALTY_PURPOSE);				return PostingFlag.F00;
			case PENPURPOSE_C:	this.defaultLogicMoudel(info, txn, processTerm, CTD_PENALTY_PURPOSE, PENALTY_PURPOSE);				return PostingFlag.F00;
			case PENPURPOSE_D_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_PENALTY_PURPOSE, PENALTY_PURPOSE, null);		return PostingFlag.F00;
			case PENPURPOSE_C_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_PENALTY_PURPOSE, PENALTY_PURPOSE, false);		return PostingFlag.F00;
			case PENPURPOSE_C_WAV:	this.financialAdjustPost(info, txn, processTerm, CTD_PENALTY_PURPOSE, PENALTY_PURPOSE, true);		return PostingFlag.F00;

			case COMP_D:	this.defaultLogicMoudel(info, txn, processTerm, CTD_COMPOUND, COMPOUND);							return PostingFlag.F00;
			case COMP_C:	this.defaultLogicMoudel(info, txn, processTerm, CTD_COMPOUND, COMPOUND);							return PostingFlag.F00;
			case COMP_D_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_COMPOUND, COMPOUND, null);						return PostingFlag.F00;
			case COMP_C_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_COMPOUND, COMPOUND, false);					return PostingFlag.F00;
			case COMP_C_WAV:	this.financialAdjustPost(info, txn, processTerm, CTD_COMPOUND, COMPOUND, true);						return PostingFlag.F00;

			case MULCT_D:	this.defaultLogicMoudel(info, txn, processTerm, CTD_MULCT_FEE, MULCT_FEE);							return PostingFlag.F00;
			case MULCT_C:	this.defaultLogicMoudel(info, txn, processTerm, CTD_MULCT_FEE, MULCT_FEE);							return PostingFlag.F00;
			case MULCT_D_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_MULCT_FEE, MULCT_FEE, null);					return PostingFlag.F00;
			case MULCT_C_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_MULCT_FEE, MULCT_FEE, false);					return PostingFlag.F00;
			case MULCT_C_WAV:	this.financialAdjustPost(info, txn, processTerm, CTD_MULCT_FEE, MULCT_FEE, true);					return PostingFlag.F00;
			case MULCT_C_BACK:	this.backdatePost(info, txn, processTerm, CTD_MULCT_FEE, MULCT_FEE);					return PostingFlag.F00;

			case LATEFEE_D:	this.defaultLogicMoudel(info, txn, processTerm, CTD_LATE_FEE, LATE_FEE);							return PostingFlag.F00;
			case LATEFEE_C:	this.defaultLogicMoudel(info, txn, processTerm, CTD_LATE_FEE, LATE_FEE);							return PostingFlag.F00;
			case LATEFEE_D_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_LATE_FEE, LATE_FEE, null);						return PostingFlag.F00;
			case LATEFEE_C_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_LATE_FEE, LATE_FEE, false);					return PostingFlag.F00;
			case LATEFEE_C_WAV:	this.financialAdjustPost(info, txn, processTerm, CTD_LATE_FEE, LATE_FEE, true);						return PostingFlag.F00;
			case LATEFEE_C_BACK:	this.backdatePost(info, txn, processTerm, CTD_MULCT_FEE, MULCT_FEE);					return PostingFlag.F00;

			case TXNFEE_D:	this.defaultLogicMoudel(info, txn, processTerm, CTD_TXN_FEE, TXN_FEE);								return PostingFlag.F00;
			case TXNFEE_C:	this.defaultLogicMoudel(info, txn, processTerm, CTD_TXN_FEE, TXN_FEE);								return PostingFlag.F00;
			case TXNFEE_D_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_TXN_FEE, TXN_FEE, null);						return PostingFlag.F00;
			case TXNFEE_C_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_TXN_FEE, TXN_FEE, false);						return PostingFlag.F00;

			case ADVSETTLEFEE_D_ADJ:	this.financialShAdjustPost(info, txn, processTerm, ADV_SETTLE_FEE, ADV_SETTLE_FEE, null);		return PostingFlag.F00;
			case ADVSETTLEFEE_C_ADJ:	this.financialShAdjustPost(info, txn, processTerm, ADV_SETTLE_FEE, ADV_SETTLE_FEE, false);		return PostingFlag.F00;

			case LOANFEE_D:	this.defaultLogicMoudel(info, txn, processTerm, CTD_LOAN_SERV_FEE, LOAN_SERV_FEE);					return PostingFlag.F00;
			case LOANFEE_C:	this.defaultLogicMoudel(info, txn, processTerm, CTD_LOAN_SERV_FEE, LOAN_SERV_FEE);					return PostingFlag.F00;
			case LOANFEE_D_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_LOAN_SERV_FEE, LOAN_SERV_FEE, null);			return PostingFlag.F00;
			case LOANFEE_C_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_LOAN_SERV_FEE, LOAN_SERV_FEE, false);			return PostingFlag.F00;

			case TERMFEE_D:	this.defaultLogicMoudel(info, txn, processTerm, CTD_TERM_SERV_FEE, TERM_SERV_FEE);					return PostingFlag.F00;
			case TERMFEE_C:	this.defaultLogicMoudel(info, txn, processTerm, CTD_TERM_SERV_FEE, TERM_SERV_FEE);					return PostingFlag.F00;
			case TERMFEE_D_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_TERM_SERV_FEE, TERM_SERV_FEE, null);			return PostingFlag.F00;
			case TERMFEE_C_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_TERM_SERV_FEE, TERM_SERV_FEE, false);			return PostingFlag.F00;

			case GUARFEE_D:	this.defaultLogicMoudel(info, txn, processTerm, CTD_GUARANTEE_FEE, GUARANTEE_FEE);					return PostingFlag.F00;
			case GUARFEE_C:	this.defaultLogicMoudel(info, txn, processTerm, CTD_GUARANTEE_FEE, GUARANTEE_FEE);					return PostingFlag.F00;
			case GUARFEE_D_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_GUARANTEE_FEE, GUARANTEE_FEE, null);			return PostingFlag.F00;
			case GUARFEE_C_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_GUARANTEE_FEE, GUARANTEE_FEE, false);			return PostingFlag.F00;

			case AMC_FEE_D:	this.defaultLogicMoudel(info, txn, processTerm, CTD_AMC_FEE, AMC_FEE);					return PostingFlag.F00;
			case AMC_FEE_C:	this.defaultLogicMoudel(info, txn, processTerm, CTD_AMC_FEE, AMC_FEE);					return PostingFlag.F00;
			case AMC_FEE_D_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_AMC_FEE, AMC_FEE, null);			return PostingFlag.F00;
			case AMC_FEE_C_ADJ:	this.financialShAdjustPost(info, txn, processTerm, CTD_AMC_FEE, AMC_FEE, false);			return PostingFlag.F00;

			case SERVFEE_D:	this.defaultLogicMoudel(info, txn, processTerm, processTermFee.getLoanFeeCd(), processTermFee.getLoanFeeCd());		return PostingFlag.F00;
			case SERVFEE_C:	this.defaultLogicMoudel(info, txn, processTerm, processTermFee.getLoanFeeCd(), processTermFee.getLoanFeeCd());		return PostingFlag.F00;
			case SERVFEE_D_ADJ:	this.financialShAdjustPost(info, txn, processTerm, processTermFee.getLoanFeeCd(), processTermFee.getLoanFeeCd(), null); return PostingFlag.F00;
			case SERVFEE_C_ADJ:	this.financialShAdjustPost(info, txn, processTerm, processTermFee.getLoanFeeCd(), processTermFee.getLoanFeeCd(), false); return PostingFlag.F00;

			case REPAY_C:	this.execRepay(info,txn); 																			return PostingFlag.F00;
			case DEPOSIT_D:   this.depositDebit(info,txn);																		return PostingFlag.F00;

			// 返现金额调整
			case REBATE_PRIN_D_ADJ:
			case REBATE_INT_D_ADJ:
			case REBATE_GUARFEE_D_ADJ:
			case REBATE_PREFEE_D_ADJ:
			case REBATE_PRIN_C_ADJ:
			case REBATE_INT_C_ADJ:
			case REBATE_GUARFEE_C_ADJ:
			case REBATE_PREFEE_C_ADJ:
			case REBATE_AMC_FEE_D_ADJ:
			case REBATE_AMC_FEE_C_ADJ:
			// 保费子成分金额调整
			case SUB_GUARFEE_IN_D_ADJ:
			case SUB_GUARFEE_IN_C_ADJ:
			case SUB_GUARFEE_OUT_D_ADJ:
			case SUB_GUARFEE_OUT_C_ADJ:
				termExtManager.handleTermExtAdjust(processTerm.getTermId(), txn.getTxnCode(), txn.getTxnAmt());
				return PostingFlag.F00;
			default:
				return PostingFlag.F09;
		}
	}

	/**
	 * 默认逻辑模块
	 * 
	 * @param info
	 * @param term
	 * @param bnp
	 * @param bnpType
	 */
	private void defaultLogicMoudel(LoanInfo info, ClsTxn txn, ClsTerm term, String bnp, String bnpType) {
		bnpManager.updateDueBnpBal(info.getLoan(), term, info.getTermFeeMap(), bnp, txn.getPostAmt(), txn.getDbCrInd());
		
		if(txn.getDbCrInd() == DbCrInd.D
//				 && info.getTxn().getTxnCode().getTxnGroup() != TxnGroup.G90
				&& bnps.contains(bnp)) {
			// 记录累计值 调账记录累计值
			bnpManager.addTotBnpBal(info.getLoan(), term, bnp, txn.getPostAmt());
			// 增加未还金额
			bnpManager.doSetUnpaidBal(info.getLoan(), term, bnpType);
		} else if (txn.getDbCrInd() == DbCrInd.C) {
			bnpManager.addPaidBnpBal(info.getLoan(), term, info.getTermFeeMap(), bnp, txn.getPostAmt());
		}
		//获取表内外标识
		BalSheet balSheet = acctingManager.getBalSheet(term, info.getProcessDate(), false);
		txnManager.saveTxnGl(info.getOrder(), info.getLoan(), term, txn, bnpType, txn.getPostAmt(), balSheet, info.getProcessDate());
	}

	/**
	 * 本金贷记
	 * 
	 * @param info
	 */
	private void principalCredit(LoanInfo info, ClsTxn txn, ClsTerm term){
		BigDecimal postAmt = txn.getPostAmt();
		BigDecimal ctdAmt = bnpManager.getDueBnpBal(term, info.getTermFeeMap(), CTD_PRINCIPAL);
		BigDecimal pastAmt = bnpManager.getDueBnpBal(term, info.getTermFeeMap(), PAST_PRINCIPAL);
		
		// 贷调不能调成负
		if(postAmt.compareTo(ctdAmt.add(pastAmt)) >0){
			throw new ProcessException(EXEC_CREDIT_ERROR +ctdAmt.add(pastAmt));
		}
		if(postAmt.compareTo(pastAmt) >0){
			bnpManager.setDueBnpBal(info.getLoan(), term, info.getTermFeeMap(), PAST_PRINCIPAL, BigDecimal.ZERO);
			bnpManager.setDueBnpBal(info.getLoan(), term, info.getTermFeeMap(), CTD_PRINCIPAL, ctdAmt.add(pastAmt).subtract(postAmt));
		}else{
			bnpManager.setDueBnpBal(info.getLoan(), term, info.getTermFeeMap(), PAST_PRINCIPAL, pastAmt.subtract(postAmt));
		}
		
		txnManager.saveTxnGl(info.getOrder(), info.getLoan(), term, txn, PRINCIPAL, postAmt, info.getBalSheetMap().get(term.getTermNo()), info.getProcessDate());
	}

	/**
	 * 指定借据还款
	 * @param info
	 */
	public void execRepay(LoanInfo info, ClsTxn txn){
		ClsLoan loan = info.getLoan();
		// 当期还款金额
		loan.setCtdPaidAmt(loan.getCtdPaidAmt().add(txn.getPostAmt()));
		
		// 上次还款日期
		if(txn.getPostAmt().compareTo(BigDecimal.ZERO) > 0){
			loan.setLastRepayDate(info.getProcessDate());
		}
		
		// 还款交易分配及入账处理
		BigDecimal remainAmt = paymentHier.txnHier(info, txn, info.getOrder());
		
		// 还款金额不够或刚好，尝试溢缴款分配
		if(remainAmt.compareTo(BigDecimal.ZERO) <= 0){
			paymentHier.depositHier(info);
		}
		
		if(info.getPostMethod() == null){
			logger.warn("还款交易，未上送溢缴款入账方式，按溢缴款方式入账");
			info.setPostMethod(DepositPostMethod.D);
		}
		
		if(loan.getRepayMethod() != RepayMethod.AT){
			switch (info.getPostMethod()) {
			case C:
				remainAmt = repayCurr(info, txn, remainAmt);
				break;
			case A:
				remainAmt = repayAll(info, txn, remainAmt);
				break;
			default:
				break;
			}
		}
		
		// 溢缴款入账
		paymentHier.depositPost(info, txn, info.getOrder(), remainAmt);
	}


	/**
	 * 指数禾定借据还款
	 * @param info
	 * @param txn
	 * @param repayInfo
	 */
	public PostingFlag execRepay(LoanInfo info, ClsTxn txn,ClsTerm processTerm,String repayInfo){
		ClsLoan loan = info.getLoan();
		// 当期还款金额
		loan.setCtdPaidAmt(loan.getCtdPaidAmt().add(txn.getPostAmt()));

		// 上次还款日期
		if(txn.getPostAmt().compareTo(BigDecimal.ZERO) > 0){
			loan.setLastRepayDate(info.getProcessDate());
		}

		// 还款交易分配及入账处理
		paymentHier.txnHier(info, txn, info.getOrder(),repayInfo);

		return PostingFlag.F00;
	}
	
	/**
	 * 数禾指定借据还款撤销
	 * @param info
	 * @param txn
	 * @param repayInfo
	 */
	public PostingFlag execRepayRevoke(LoanInfo info, ClsTxn txn,ClsTerm processTerm,String repayInfo){
		ClsLoan loan = info.getLoan();
		// 当期还款金额
		loan.setCtdPaidAmt(loan.getCtdPaidAmt().add(txn.getPostAmt()));
		
		// 上次还款日期
//		if(txn.getPostAmt().compareTo(BigDecimal.ZERO) > 0){
//			loan.setLastRepayDate(info.getProcessDate());
//		}
		
		// 还款交易分配及入账处理
		paymentHier.txnHierRevoke(info, txn, info.getOrder(),repayInfo);
		
		return PostingFlag.F00;
	}
	
	
	/**
	 * 还未来
	 * @param info
	 * @param remainAmt
	 * @return
	 */
	private BigDecimal repayAll(LoanInfo info, ClsTxn txn, BigDecimal remainAmt) {
		ClsLoan loan = info.getLoan();
		int startTermNo = loan.getPaidOutTermNo() + 1;
		info.getTermList().clear();
		
		BigDecimal trialAmt = remainAmt.add(loan.getDepositBal());
		
		for (int termNo = startTermNo; termNo <= loan.getLoanTerm(); termNo++) {
			ClsTerm term = info.getTermMap().get(termNo);
			if(term == null){
				break;
			}
			// 试算 
			trialAmt = repayManager.trialTermRepay(loan, term, trialAmt, info.getProcessDate());
			
			if(trialAmt.compareTo(BigDecimal.ZERO) >= 0){
				// 能还够清 结转 加入termsList
				Transfer transfer = transferFactory.defineXfr(loan.getRepayMethod().getXfrIn());
				transfer.cycleDayXfr(info, term);
				

				// 能还清，计提
				if(Constants.isDailyAccting.getBooleanValue()){
					// BigDecimal acctingAmt = term.getSchdInt().subtract(term.getAcctingInt());
					acctingManager.acctingInt(info, term, TxnCode.G991, term.getSchdInt().subtract(term.getAcctingInt()), term.getSchdInt());
					// txnManager.saveTxnGl(info.getLoan(), term, INTEREST, acctingAmt, TxnCode.G419, BalSheet.N, info.getProcessDate());
				}
			} else {
				break;
			}
		}
		
		if(info.getTermList() != null && !info.getTermList().isEmpty()){
			// 存在结转 
			
			// 金额还款分配
			remainAmt = paymentHier.amtHier(info, txn, info.getOrder(), remainAmt);
			
			if (remainAmt.compareTo(BigDecimal.ZERO) <= 0) {
				//  交易金额全部还完，需要考虑溢缴款参与才能完成还款分配
				paymentHier.depositHier(info);
			}
			
			ClsTerm nextTerm = info.getTermMap().get(info.getLoan().getPaidOutTermNo() + 1);
			// 更新loan的状态
			if(nextTerm != null){
				loan.setPmtDueDate(nextTerm.getPmtDueDate());
			}
		}
		return remainAmt;
	}

	/**
	 * 还当期
	 * @param info
	 * @param remainAmt
	 * @return
	 */
	private BigDecimal repayCurr(LoanInfo info, ClsTxn txn, BigDecimal remainAmt) {
		ClsLoan loan = info.getLoan();
		ClsTerm currTerm = info.getCurrTerm();
		
		if(currTerm == null){
			paymentHier.depositPost(info, txn, info.getOrder(), remainAmt);
		}
		// 试算 
		if(repayManager.trialTermRepay(loan, currTerm, remainAmt.add(loan.getDepositBal()), info.getProcessDate()).compareTo(BigDecimal.ZERO) >= 0){
			// 能还够清 结转当期 
			Transfer transfer = transferFactory.defineXfr(loan.getRepayMethod().getXfrIn());
			if(transfer.cycleDayXfr(info, currTerm)){
				info.getTermList().clear();
				info.getTermList().add(currTerm);
				
				// 能还当期，计提
				if(Constants.isDailyAccting.getBooleanValue()){
					BigDecimal acctingAmt = currTerm.getSchdInt().subtract(currTerm.getAcctingInt());
					acctingManager.acctingInt(info, currTerm, TxnCode.G992, acctingAmt, currTerm.getSchdInt());
					txnManager.saveTxnGl(info.getLoan(), currTerm, INTEREST, acctingAmt, TxnCode.G419, BalSheet.N, info.getProcessDate());
				}
			}
			
			// 金额还款分配
			remainAmt = paymentHier.amtHier(info, txn, info.getOrder(), remainAmt);
			
			if (remainAmt.compareTo(BigDecimal.ZERO) <= 0) {
				//  交易金额全部还完，需要考虑溢缴款参与才能完成还款分配
				paymentHier.depositHier(info);
			}
			
			ClsTerm nextTerm = info.getTermMap().get(info.getCurrTerm().getTermNo() +1);
			// 更新loan的状态
			if(nextTerm != null && loan.getPmtDueDate().compareTo(nextTerm.getPmtDueDate()) < 0){
				loan.setPmtDueDate(nextTerm.getPmtDueDate());
			}
			
		} 
		return remainAmt;
	}

	/**
	 * 溢缴款提取
	 */
	private void depositDebit(LoanInfo info, ClsTxn txn) {
		ClsLoan loan = info.getLoan();
		loan.setDepositBal(loan.getDepositBal().subtract(txn.getPostAmt()));
		
		txnManager.saveDepositTxnGl(info.getOrder(), loan, txn, DEPOSIT, txn.getPostAmt(), BalSheet.N);
	}
	
	/**
	 * 罚金、滞纳金回溯、回溯补偿
	 * 减totBnp值
	 * @param info
	 * @param txn
	 * @param term
	 * @param bucketObject
	 * @param bnpType
	 */
	private void backdatePost(LoanInfo info, ClsTxn txn, ClsTerm term, String bucketObject, String bnpType){
		bnpManager.updateDueBnpBal(info.getLoan(), term, info.getTermFeeMap(), bucketObject, txn.getPostAmt(), txn.getDbCrInd());
		
		if(needTotBnps.contains(bucketObject)){
			if(txn.getDbCrInd() == DbCrInd.D){
				// 记录累计值 记录累计值
				bnpManager.addTotBnpBal(info.getLoan(), term, bucketObject, txn.getPostAmt());
			} else if(txn.getDbCrInd() == DbCrInd.C){
				bnpManager.subtractTotBnpBal(info.getLoan(), term, bucketObject, txn.getPostAmt());
			}
		}
		txnManager.saveTxnGl(info.getOrder(), info.getLoan(), term, txn, bnpType, txn.getPostAmt(), info.getBalSheetMap().get(term.getTermNo()), info.getProcessDate());
	}
	
	/**
	 * 调账交易入账
	 * @param unableOverflow 不允许调成负数
	 */
	private void financialAdjustPost(LoanInfo info, ClsTxn txn, ClsTerm term, String bnp, String bnpType,Boolean unableOverflow) {
		//贷调结息
		if(DbCrInd.C == txn.getTxnCode().getDbCrInd() && settleBnps.contains(bnp)){
			intSettleManager.settleTermInt(info, term, txn.getPostAmt(), bnp);
		}
		//余额
		BigDecimal ctdAmt = bnpManager.getDueBnpBal(term, info.getTermFeeMap(), bnp);
		logger.debug("调账交易，成分[{}]当前余额[{}]",bnp,ctdAmt);
		//入账金额
		BigDecimal postAmt = txn.getPostAmt();
		
		if(DbCrInd.C == txn.getTxnCode().getDbCrInd()){
			
			if(ctdAmt.compareTo(postAmt)<0){
				if(unableOverflow){
					//贷调更新减免金额--不允许调穿
					bnpManager.addWavBnp(term, info.getTermFeeMap(), bnp, ctdAmt);
				}else{
					//溢缴款入账
					logger.debug("贷调金额溢出，入溢缴款，金额[{}]",postAmt.subtract(ctdAmt));
					paymentHier.depositPost(info, txn, info.getOrder(), postAmt.subtract(ctdAmt));
					//贷调更新减免金额--允许调穿
					bnpManager.addWavBnp(term, info.getTermFeeMap(), bnp, postAmt);
				}
				postAmt = ctdAmt;
			}else{
				bnpManager.addWavBnp(term, info.getTermFeeMap(), bnp, postAmt);
			}
		}else{
			//借调更新应还金额
			bnpManager.addTotSchdBnp(info.getLoan(), term, info.getTermFeeMap(), bnp, postAmt);
			//借调后，期供状态更新为逾期
			term.setTermStatus(TermStatus.O);
			if(term.getPaidOutDate()!=null){
				term.setPaidOutDate(null);
			}
			if(term.getPaidOutTime()!=null){
				term.setPaidOutTime(null);
			}

			loanManager.statLoan(info);
			//重新统计逾期信息，贷记交易在调用处已经统计过，因此不重复调用
			ageCodeManager.updateAgeCode(info, AgingChgMode.A);
		}
		
		bnpManager.updateDueBnpBal(info.getLoan(), term, info.getTermFeeMap(), bnp, postAmt, txn.getDbCrInd());
		//获取表内外标识
		BalSheet balSheet = acctingManager.getBalSheet(term, info.getProcessDate(), false);
		txnManager.saveTxnGl(info.getOrder(), info.getLoan(), term, txn, bnpType, postAmt, balSheet, info.getProcessDate());
		
		//如果有溢缴款，则进行溢缴款分配
		if(info.getLoan().getDepositBal().compareTo(BigDecimal.ZERO)>0){
			logger.debug("溢缴款还款分配开始");
			logger.debug("depositBalBefore ----- " + info.getLoan().getDepositBal());
			
			//溢缴款还款分配
			paymentHier.depositHier(info);
			logger.debug("depositBalAfter ------ " + info.getLoan().getDepositBal());
			
			ageCodeManager.updateAgeCode(info, AgingChgMode.D);
		}
	}

	/**
	 * 调账交易入账(数禾调账，调应还）
	 * 
	 * @param unableOverflow
	 *            不允许调成负数
	 */
	private void financialShAdjustPost(LoanInfo info, ClsTxn txn, ClsTerm term, String bnp, String bnpType,
			Boolean unableOverflow) {
		// 逾期，进行累计罚息，转ctd
		if (term.getTermStatus() == TermStatus.O
				&& KC.date.truncatedDateCompareTo(info.getProcessDate(), term.getGraceDate()) > 0) {
			Transfer transfer = transferFactory.defineXfr(TermType.Q);
			term = transfer.overDayXfrClsTerm(info, term);
		}
		// 判断调整的期数是否结转
		boolean isXFR = term.getTermStatus().isXfr();
		// 判断调整的期数是否结清
		boolean isEnd = term.getTermStatus().isEnd();
		// 已结转未结清处理
		if (isXFR && !isEnd) {
			// 余额
			BigDecimal ctdAmt = bnpManager.getDueBnpBal(term, info.getTermFeeMap(), bnp);
			logger.debug("调账交易，成分[{}]当前余额[{}]", bnp, ctdAmt);
//			if (ctdAmt.compareTo(BigDecimal.ZERO) <= 0) {
//				throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + bnp + "余额成分已结清，不允许调账");
//			}
			// 入账金额
			BigDecimal postAmt = txn.getPostAmt();

			if (ctdAmt.compareTo(postAmt) < 0) {
				throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "贷调金额不能大于余额成分金额");
			} else {
				bnpManager.addAdjBnpXFR(info, term, info.getTermFeeMap(), bnp, postAmt);
				// 期供结清判断
				if (KcNumberUtils.leZero(termManager.getTermBalWithAcru(term, info.getProcessDate()))
						&& term.getTermStatus() != TermStatus.U) {

					// 逾期不管宽限日内、外；结清 结清都变为累计罚息、和累计滞纳金都为0
					if (term.getTermStatus() == TermStatus.O) {
						term.setAcruPen(BigDecimal.ZERO);
						term.setTotLateFee(BigDecimal.ZERO);
					}
					Integer paidOutTermNo = info.getLoan().getPaidOutTermNo();
					info.getLoan().setPaidOutTermNo(paidOutTermNo + 1);
					term.setPaidOutDate(info.getProcessDate());
					term.setPaidOutTime(systemStatusService.getSystemStatus().getBizDateTime());
					term.setTermStatus(TermStatus.S);
					term.setOverDueStage(OverDueStage.M0.name());

					ageCodeManager.resetAgeCode(term);

					//如果是账单制产品更新账单还款状态
					stmtManager.updateClsStmtRepayStatus(term);
				}
				loanManager.statLoan(info);
				// 重新统计逾期信息，贷记交易在调用处已经统计过，因此不重复调用
				ageCodeManager.updateAgeCode(info, AgingChgMode.A);
			}
			// 获取表内外标识
			BalSheet balSheet = acctingManager.getBalSheet(term, info.getProcessDate(), false);
			txnManager.saveTxnGl(info.getOrder(), info.getLoan(), term, txn, bnpType, postAmt, balSheet,
					info.getProcessDate());
		} else if (!isXFR) {
			// 应还金额
			BigDecimal schdAmt = bnpManager.getDueSchdBnpBal(term, info.getTermFeeMap(), bnp);
			logger.debug("调账交易，成分[{}]当前余额[{}]", bnp, schdAmt);
			// 入账金额
			BigDecimal postAmt = txn.getPostAmt();

			if (schdAmt.compareTo(postAmt) < 0) {
				throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "贷调金额不能大于余额成分金额");
			} else {
				bnpManager.addAdjBnp(info, term, info.getTermFeeMap(), bnp, postAmt);
				
				
				// 期供结清判断
				if (KcNumberUtils.leZero(term.getUnpaidAmt())) {
					Integer paidOutTermNo = info.getLoan().getPaidOutTermNo();
					info.getLoan().setPaidOutTermNo(paidOutTermNo + 1);
					term.setPaidOutDate(info.getProcessDate());
					term.setPaidOutTime(systemStatusService.getSystemStatus().getBizDateTime());
					term.setTermStatus(TermStatus.S);

					ageCodeManager.resetAgeCode(term);

					//如果是账单制产品更新账单还款状态
					stmtManager.updateClsStmtRepayStatus(term);
				}
				
				loanManager.statLoan(info);
				// 重新统计逾期信息，贷记交易在调用处已经统计过，因此不重复调用
				ageCodeManager.updateAgeCode(info, AgingChgMode.A);
			}
			// 获取表内外标识
			BalSheet balSheet = acctingManager.getBalSheet(term, info.getProcessDate(), false);
			txnManager.saveTxnGl(info.getOrder(), info.getLoan(), term, txn, bnpType, postAmt, balSheet,
					info.getProcessDate());
		}
		// 更新分期工单调账金额
		termExtManager.recordAdjustChangeAmt(term, txn.getPostAmt());
	}
	
//	/**
//	 * 指定借据还款
//	 * 溢缴款入当期
//	 * @param info
//	 * @param txn
//	 */
//	private void execRepayCurr(LoanInfo info, ClsTxn txn) {
//		ClsLoan loan = info.getLoan();
//		// 当期还款金额
//		loan.setCtdPaidAmt(loan.getCtdPaidAmt().add(txn.getPostAmt()));
//		// 上次还款日期
//		loan.setLastRepayDate(txn.getPostDate());
//		
//		if(txn.getPostAmt().compareTo(BigDecimal.ZERO) > 0){
//			info.getLoan().setLastRepayDate(info.getProcessDate());
//		}
//		
//		// 还款交易分配及入账处理
//		BigDecimal remainAmt = paymentHier.txnHier(info, txn);
//		if(loan.getRepayMethod() ==RepayMethod.AT){
//			// 溢缴款入账
//			paymentHier.depositPost(info, remainAmt);
//		}
//		
//		if(remainAmt.compareTo(BigDecimal.ZERO) > 0){
//			// 存在溢缴款，需要入账当期
//			if( backdateManager.calcBackDay(info, txn) > 0 && KC.date.containsRightOpen(loan.getLastCycleDate(), txn.getTxnDate(), txn.getPostDate())){
//				// 入账日期大于交易日期 且跨账单日 不需结转当期，因为当期已经结转
//				// 溢缴款入账
//				paymentHier.depositPost(info, remainAmt);
//			} else {
//				if(info.getCurrTerm() == null){
//					paymentHier.depositPost(info, remainAmt);
//				}
//				// 试算 
//				if(repayManager.trialTermRepay(loan, info.getCurrTerm(), remainAmt, info.getProcessDate()).compareTo(BigDecimal.ZERO) >= 0){
//					// 能还够清 结转当期 
//					Transfer transfer = transferFactory.defineXfr(loan.getRepayMethod().getXfrIn());
//					if(transfer.cycleDayXfr(info, info.getCurrTerm())){
//						info.getTermList().clear();
//						info.getTermList().add(info.getCurrTerm());
//						
//						// 金额还款分配
//						remainAmt = paymentHier.amtHier(info, remainAmt);
//						
//						ClsTerm nextTerm = info.getTermMap().get(info.getCurrTerm().getTermNo() +1);
//						// 更新loan的状态
//						loan.setLastRepayDate(loan.getPmtDueDate());
//						loan.setPmtDueDate(nextTerm == null ? null : nextTerm.getPmtDueDate());
//					}
//					
//				} 
//				// 溢缴款入账
//				paymentHier.depositPost(info, remainAmt);
//				
//			}
//		}
//		
//	}
//
//	/**
//	 * 指定借据还款
//	 * 溢缴款入未来期
//	 * @param info
//	 * @param txn
//	 */
//	private void execRepayAll(LoanInfo info, ClsTxn txn) {
//		ClsLoan loan = info.getLoan();
//		
//		// 当期还款金额
//		loan.setCtdPaidAmt(loan.getCtdPaidAmt().add(txn.getPostAmt()));
//		// 上次还款日期
//		loan.setLastRepayDate(txn.getPostDate());
//		
//		// 还款交易分配及入账处理
//		BigDecimal remainAmt = paymentHier.txnHier(info, txn);
//		
//		if(loan.getRepayMethod() ==RepayMethod.AT){
//			// 溢缴款入账
//			paymentHier.depositPost(info, remainAmt);
//		}
//		
//		if(remainAmt.compareTo(BigDecimal.ZERO) > 0){
//			int startTermNo = loan.getPaidOutTermNo() + 1;
//			List<ClsTerm> terms = info.getTermList();
//			terms.clear();
//			
//			BigDecimal trialAmt = remainAmt;
//			
//			info.getTermList().clear();
//			for (int termNo = startTermNo; termNo <= loan.getLoanTerm(); termNo++) {
//				ClsTerm term = info.getTermMap().get(termNo);
//				if(term == null){
//					break;
//				}
//				// 试算 
//				trialAmt = repayManager.trialTermRepay(loan, term, trialAmt, info.getProcessDate());
//				if(trialAmt.compareTo(BigDecimal.ZERO) >= 0){
//					// 能还够清 结转 加入termsList
//					Transfer transfer = transferFactory.defineXfr(loan.getRepayMethod().getXfrIn());
//					if(transfer.cycleDayXfr(info, term)){
//						info.getTermList().add(term);
//					}
//				} 
//			}
//			// 金额还款分配
//			remainAmt = paymentHier.amtHier(info, remainAmt);
//			
//			ClsTerm nextTerm = info.getTermMap().get(info.getLoan().getPaidOutTermNo() + 1);
//			// 更新loan的状态
//			loan.setLastRepayDate(loan.getPmtDueDate());
//			loan.setPmtDueDate(nextTerm == null ? null : nextTerm.getPmtDueDate());
//		}
//		
//		// 溢缴款入账
//		paymentHier.depositPost(info, remainAmt);
//	}
}
