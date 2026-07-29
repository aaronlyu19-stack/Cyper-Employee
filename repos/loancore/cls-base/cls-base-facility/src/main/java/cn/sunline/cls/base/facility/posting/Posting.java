package cn.sunline.cls.base.facility.posting;

import static cn.sunline.cls.param.constants.BucketConstants.GUARANTEE_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.LOAN_SERV_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.PRINCIPAL;
import static cn.sunline.cls.param.constants.BucketConstants.TERM_SERV_FEE;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.param.enums.AgingChgMode;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.DbCrInd;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.cls.param.enums.TxnGroup;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;

/**
 * 交易入账处理
 * 
 * @author yuyang
 */
@Component
public class Posting {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Value("#{env['productionEnv']?:true}")
	private boolean productionEnv;
	
	@Autowired
	private LogicModuleExecutor logicModuleExecutor;
	@Autowired
	private AcctingManager acctingManager;
	@Autowired
	private AgeCodeManager ageCodeManager;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private TxnManager txnManager;	
	
	/**
	 * 交易入账处理
	 *
	 * @param info
	 * @param txn 交易流水
	 * @param processTerm
	 */
	public void txnPosting(LoanInfo info, ClsTxn txn, ClsTerm processTerm, ClsTermFee processTermFee){
		KC.threadLocal.setCurrentOrg(info.getLoan().getOrg());

		logger.debug("交易入账处理");
		logger.debug("billNo --------------- " + info.getLoan().getBillNo());
		logger.debug("txnCode -------------- " + txn.getTxnCode() + "-" + txn.getTxnCode().getDesc());
		logger.debug("txnAmt --------------- " + txn.getTxnAmt());
		logger.debug("txnDate -------------- " + KC.date.format(txn.getTxnDate(),KC.datetimePattern.DATE));

		ClsLoanAcct contr = info.getContr();
		ClsOrder order = info.getOrder();

//		Map<Integer, BalSheet> balSheetMap = acctingManager.loadBalSheet(info);
		//获取表内外标识
		BalSheet balSheet = acctingManager.getBalSheet(processTerm, info.getProcessDate(), false);
		// MEMO交易不入账
		if(txn.getDbCrInd() == DbCrInd.M){
			switch (txn.getTxnCode()) {
//			case G103:
			case G104:
				txnManager.saveTxnGl(order, info.getLoan(), processTerm, txn, PRINCIPAL, txn.getPostAmt(), balSheet, info.getProcessDate());
				break;
			case G105:
				txnManager.saveTxnGl(null, info.getLoan(), processTerm, txn, PRINCIPAL, txn.getPostAmt(), balSheet, info.getProcessDate());
				break;
			case G891:
				break;
			case G901:
			case G902:
			case G903:
			case G904:
			case G905:
			case G911:
				txnManager.saveTxnGl(order, info.getLoan(), processTerm, txn, processTermFee.getLoanFeeCd(), txn.getPostAmt(), balSheet, info.getProcessDate());
				break;
			case G912:
				txnManager.saveTxnGl(order, info.getLoan(), processTerm, txn, LOAN_SERV_FEE, txn.getPostAmt(), balSheet, info.getProcessDate());
				break;
			case G913:
				txnManager.saveTxnGl(order, info.getLoan(), processTerm, txn, TERM_SERV_FEE, txn.getPostAmt(), balSheet, info.getProcessDate());
				break;
			case G914:
				txnManager.saveTxnGl(order, info.getLoan(), processTerm, txn, GUARANTEE_FEE, txn.getPostAmt(), balSheet, info.getProcessDate());
				break;
			case G991:
			case T417:
				break;
			default:
				throw new ProcessException("MEMO总账流水异常: " +txn.getTxnCode());
			}

			return;
		}

		// 入账交易检查
		PostingFlag postingFlag = checkTxn(contr, txn);
		setPostingFlag(info, postingFlag);

		// 执行入账逻辑模块
		postingFlag = logicModuleExecutor.executeLogicModule(info, txn, processTerm, processTermFee);
		setPostingFlag(info, postingFlag);

		if(txn.getDbCrInd()==DbCrInd.C){
			// 计算账龄
			loanManager.statLoan(info);
			if(txn.getTxnGroup().equals(TxnGroup.ADJ)) {
				ageCodeManager.updateAgeCode(info, AgingChgMode.A);
			} else if(txn.getTxnGroup() == TxnGroup.COMPEN) {
				ageCodeManager.updateAgeCode(info, AgingChgMode.P);
			} else if(txn.getTxnCode() != TxnCode.G302 && txn.getTxnCode() != TxnCode.G312){
				// 除了回溯 需要重算ageCode
				ageCodeManager.updateAgeCode(info, AgingChgMode.R);
			}
		}
	}

	/**
	 * 	数禾交易入账处理
	 *
	 * @param info
	 * @param txn 交易流水
	 * @param processTerm
	 */
	public void txnSPosting(LoanInfo info, ClsTxn txn, ClsTerm processTerm, String repayInfo){
		KC.threadLocal.setCurrentOrg(info.getLoan().getOrg());

		logger.debug("交易入账处理");
		logger.debug("billNo --------------- " + info.getLoan().getBillNo());
		logger.debug("txnCode -------------- " + txn.getTxnCode() + "-" + txn.getTxnCode().getDesc());
		logger.debug("txnAmt --------------- " + txn.getTxnAmt());
		logger.debug("txnDate -------------- " + KC.date.format(txn.getTxnDate(),KC.datetimePattern.DATE));

		ClsLoanAcct contr = info.getContr();

		// 入账交易检查
//		PostingFlag postingFlag = PostingFlag.F00;
		PostingFlag postingFlag = checkTxn(contr, txn);
		setPostingFlag(info, postingFlag);

		// 执行入账逻辑模块
		postingFlag = logicModuleExecutor.execRepay(info, txn, processTerm,repayInfo);

		setPostingFlag(info, postingFlag);

		if(txn.getDbCrInd()==DbCrInd.C){
			// 计算账龄
//			loanManager.statLoan(info);
			if(txn.getTxnGroup().equals(TxnGroup.ADJ)) {
				ageCodeManager.updateAgeCode(info, AgingChgMode.A);
			} else if(txn.getTxnGroup() == TxnGroup.COMPEN) {
				ageCodeManager.updateAgeCode(info, AgingChgMode.P);
			} else if(txn.getTxnCode() != TxnCode.G302 && txn.getTxnCode() != TxnCode.G312){
				// 除了回溯 需要重算ageCode
				ageCodeManager.updateAgeCode(info, AgingChgMode.R);
			}
		}
	}
	/**
	 * 	数禾交易入账处理还款撤销
	 *
	 * @param info
	 * @param txn 交易流水
	 * @param processTerm
	 */
	public void txnSPostingRevoke(LoanInfo info, ClsTxn txn, ClsTerm processTerm, String repayInfo){
		KC.threadLocal.setCurrentOrg(info.getLoan().getOrg());
		
		logger.debug("交易入账处理");
		logger.debug("billNo --------------- " + info.getLoan().getBillNo());
		logger.debug("txnCode -------------- " + txn.getTxnCode() + "-" + txn.getTxnCode().getDesc());
		logger.debug("txnAmt --------------- " + txn.getTxnAmt());
		logger.debug("txnDate -------------- " + KC.date.format(txn.getTxnDate(),KC.datetimePattern.DATE));
		
		ClsLoanAcct contr = info.getContr();
		
		// 入账交易检查
//		PostingFlag postingFlag = PostingFlag.F00;
		PostingFlag postingFlag = checkTxn(contr, txn);
		setPostingFlag(info, postingFlag);
		
		// 执行入账逻辑模块
		postingFlag = logicModuleExecutor.execRepayRevoke(info, txn, processTerm,repayInfo);
		
		setPostingFlag(info, postingFlag);
		
		if(txn.getDbCrInd()==DbCrInd.C){
			// 计算账龄
//			loanManager.statLoan(info);
			if(txn.getTxnGroup().equals(TxnGroup.ADJ)) {
				ageCodeManager.updateAgeCode(info, AgingChgMode.A);
			} else if(txn.getTxnGroup() == TxnGroup.COMPEN) {
				ageCodeManager.updateAgeCode(info, AgingChgMode.P);
			} else if(txn.getTxnCode() != TxnCode.G302 && txn.getTxnCode() != TxnCode.G312){
				// 除了回溯 需要重算ageCode
				ageCodeManager.updateAgeCode(info, AgingChgMode.R);
			}
		}
	}

	/**
	 * 更新入账交易码
	 * 
	 * @param info
	 * @param postingFlag
	 */
	private void setPostingFlag(LoanInfo info, PostingFlag postingFlag) {
		orderManager.updatePostingFlag(info, postingFlag);
		if (postingFlag != PostingFlag.F00) {
			throw new ProcessException("交易入账异常: "+postingFlag.getDesc());
		}
	}
	
	/**
	 * 交易检查
	 * 
	 * @param contr
	 * @param txn
	 * @return
	 */
	private PostingFlag checkTxn(ClsLoanAcct contr, ClsTxn txn) {
		// 开户前的交易 + 未来交易 = 不合法, 测试环境不管
		/*if (productionEnv && !KcDateUtils.containsDateBetween(txn.getTxnDate(), contr.getSetupDate(), KC.date.addDays(txn.getPostDate(), 1))) {
			return PostingFlag.F05;
		}*/
		
		// 借贷方向不匹配
		if (txn.getTxnCode().getDbCrInd() != txn.getTxnCode().getLogicModule().getDbCrInd()) {
			return PostingFlag.F08;
		}
		
		return PostingFlag.F00;
	}
}
