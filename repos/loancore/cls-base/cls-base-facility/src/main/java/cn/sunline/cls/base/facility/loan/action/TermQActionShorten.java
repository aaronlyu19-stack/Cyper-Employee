package cn.sunline.cls.base.facility.loan.action;

import static cn.sunline.cls.param.constants.BucketConstants.PRINCIPAL;

import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.cls.base.facility.loan.action.BaseAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.term.BuildInfo;
import cn.sunline.cls.base.facility.loan.action.term.BuildInfo4Calc;
import cn.sunline.cls.base.facility.loan.action.term.BuilderHelper;
import cn.sunline.cls.base.facility.loan.action.term.ITermBuilder;
import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.cls.base.facility.attach.ShortenItem;

/** 
 * 提前还款缩期
 * 
 * </br>业务流程：
 * </br>1.手续费入账
 * </br>2.还款分配，还手续费
 * </br>3.期供转移历史表
 * </br>4.冲减剩余本金，重算还款计划
 * </br>6.一些借据信息维护
 * 
 * @author Lisy
 */
@Service("termQActionShorten")
public class TermQActionShorten extends BaseAction {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private BuilderHelper buildHelper;
	
	@Override
	protected void process(LoanInfo info, ITermBuilder builder, boolean isTrial) {
		ClsLoanReg loanReg = info.getLoanReg();
		Integer newLoanTerm = ((ShortenItem) info.getAttachInfo()).getLoanTerm();
		ClsLoan loan = info.getLoan();
		
		//创建还款交易
		ClsTxn txn = txnManager.newTxn(info.getOrder(), info);
		
		//缩额手续费
		BigDecimal txnFee = loanReg.getTxnFeeAmt();
		//截止到当天的利息，按交易发起日计算
//		BigDecimal currTermInt = attachInfo.getCurrTermInt();
		//从下期开始缩额   没有计提利息
		BigDecimal currTermInt = BigDecimal.ZERO;
		logger.debug("入账金额[{}]，手续费金额[{}]，结息金额[{}]",txn.getPostAmt(),txnFee,currTermInt);
		
		//金额入到当期期供上
		ClsTerm currTerm = info.getCurrTerm();
		
		//手续费入账
//		txnManager.postingTxn(info, info.getOrder(), currTerm, TxnCode.T415, txnFee);
		//利息结息入账
//		txnManager.postingTxn(info, info.getOrder(), currTerm, TxnCode.G201, currTermInt);
		
		//还款分配（需要修改状态为逾期，才可分配）
		currTerm.setTermStatus(TermStatus.O);
		txnManager.postingTxn(info, info.getOrder(), null, TxnCode.T811, currTermInt.add(txnFee));
		
		//在转移历史表前记录应计提利息
//		BigDecimal acctingInt = currTerm.getAcctingInt().subtract(currTermInt);
//		logger.debug("利息计提补差记录，已结息利息[{}]，应补差利息[{}]",currTermInt,acctingInt);
		
		//期供转移历史表、loanRegId；未到期的期供从Map从移除
//		buildHelper.refreshTerm(info, isTrial);
		
		
		//保留当期期供
		buildHelper.refreshTermReserveCurr(info, isTrial);
		
		//被冲减本金
		BigDecimal reducePrin = txn.getPostAmt().subtract(currTermInt).subtract(txnFee);
		//借据剩余本金
		BigDecimal remainPrin = loan.getXfrOutPrin().subtract(reducePrin);
		logger.debug("原贷款剩余本金[{}]，冲减本金[{}]，剩余本金[{}]",loan.getXfrOutPrin(),reducePrin,remainPrin);
		//冲减本金记录txnGL，BalSheet直接用N
		txnManager.saveTxnGl(loan, currTerm, PRINCIPAL, reducePrin, TxnCode.T812, BalSheet.N, info.getProcessDate());
		loan.setXfrOutPrin(remainPrin);
		
		//重算还款计划
		//起始日期使用订单交易日，因为计息应从交易发起日起计
//		Date beginDate = info.getOrder().getSetupDate();
		//第一个结息日，即当期的到期还款日，即借据的下一结息日
//		Date firstCycleDate = loan.getNextCycleDate();
		//总期数，即剩余期数
//		int addTerms = loan.getLoanTerm().intValue() - loan.getTermNo().intValue();
//		BuildInfo buildInfo = BuildInfo.buildInfo(remainPrin, loan.getIntRate(), loan.getIntRatePeriod(), beginDate, firstCycleDate, addTerms, loan.getTermNo().intValue());
		
		ClsTerm origUnXfrTerm = buildHelper.refreshTermReserveCurr(info, isTrial);
		int unXfrTermNo = origUnXfrTerm.getTermNo();
		
		BuildInfo4Calc buildInfo = null;
		if(loan.getTermNo() == unXfrTermNo) {
			// 没有提前还款 从origUnXfrTerm下一期开始重算
			buildInfo = BuildInfo.buildInfo(info.getLoan().getXfrOutPrin().subtract(origUnXfrTerm.getSchdPrin()), 
					loan.getIntRate(), loan.getIntRatePeriod(), 
					origUnXfrTerm.getPmtDueDate(), 
					DateUtils.getNextCycleDate(origUnXfrTerm.getPmtDueDate(), info.getProduct(), loan.getRepayMethod(), loan.getCycleInterval()),
					newLoanTerm - origUnXfrTerm.getTermNo(), origUnXfrTerm.getTermNo() + 1);
		} else {
			// 有提前还款 从origUnXfrTerm开始算
			//获取上一个term的pmtDueDate作为重算开始日期 origUnXfrTermNo不可能 <= 1
			Date buildBeginDate  = info.getTermMap().get(unXfrTermNo - 1).getPmtDueDate();
			
			buildInfo = BuildInfo.buildInfo(info.getLoan().getXfrOutPrin(), 
					loan.getIntRate(), loan.getIntRatePeriod(),  
					buildBeginDate,
					origUnXfrTerm.getPmtDueDate(),
					newLoanTerm - origUnXfrTerm.getTermNo() + 1, origUnXfrTerm.getTermNo());
		}
		
		builder.build(info, buildInfo, isTrial);
		
//		ClsTerm newCurrTerm = info.getTermMap().get(loan.getTermNo());
		//利息计提补差
		// TODO 此处有坑，需要再设计
//		newCurrTerm.setAcctingInt(acctingInt);
		
		//重新统计借据的余额信息
		buildHelper.statFee(info, loan);
		
		//统计借据一些其他信息
		loan.setAdvRepayPrin(loan.getAdvRepayPrin().add(reducePrin));
		
		//已还金额（上面还款分配时，已经计算过利息及手续费）
		loan.setPaidAmt(loan.getPaidAmt().add(reducePrin));
		loan.setPaidPrin(loan.getPaidPrin().add(reducePrin));
		
		//记录贷款事件
		loanManager.saveLoanEvent(loan, LoanEventConstants.SHORTEN, info.getProcessTime(), "提前还款金额[" + reducePrin + "],缩期期数[" + newLoanTerm + "]");
	}

}
