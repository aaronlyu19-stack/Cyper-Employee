package cn.sunline.cls.base.facility.loan.action;

import static cn.sunline.cls.param.constants.BucketConstants.CTD_PRINCIPAL;
import static cn.sunline.cls.param.constants.BucketConstants.PRINCIPAL;

import java.math.BigDecimal;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.attach.LoanDefItem;
import cn.sunline.cls.base.facility.attach.ReturnItem;
import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.term.BuildInfo;
import cn.sunline.cls.base.facility.loan.action.term.BuilderHelper;
import cn.sunline.cls.base.facility.loan.action.term.ITermBuilder;
import cn.sunline.cls.base.facility.loan.interest.IntSettleManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.posting.AgeCodeManager;
import cn.sunline.cls.base.facility.posting.PaymentHier;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;

/**
 * 固定期限退货
 * @author liruilin
 *
 */
@Service("termQActionReturn")
public class TermQActionReturn extends BaseAction {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private IntSettleManager intSettleManager;
	@Autowired
	private AcctingManager acctingManager;
	@Autowired
	private AgeCodeManager ageCodeManager;
	@Autowired
	private BuilderHelper buildHelper;
	@Autowired
	private PaymentHier paymentHier;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private TermManager termManager;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private BnpManager bnpManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Override
	protected void process(LoanInfo info, ITermBuilder builder, boolean isTrial) {
		// 记录balSheet
		Map<Integer, BalSheet> balSheetMap = acctingManager.loadBalSheet(info);
		
		ClsLoan loan = info.getLoan();
		ReturnItem attachInfo = (ReturnItem) info.getAttachInfo();
		ClsTerm origUnXfrTerm = buildHelper.refreshTerm(info, isTrial);
		
		//生成退货交易
		ClsTxn txn = txnManager.newTxn(loan, info.getOrder(), TxnCode.T102, attachInfo.getReturnAmt(), info.getProcessDate(), info.getProcessTime());
		
		if(!isTrial) {
			em.persist(txn);
			//先入账退货手续费（退货手续费是Memo交易， 退货手续费只走结算，也就是商户跟用户之间的事情，跟核心无关）
			txnManager.postingTxn(info, info.getOrder(), info.getCurrTerm(), TxnCode.T417, info.getLoanReg().getTxnFeeAmt());
			// 保存历史
		}
		
		BigDecimal xfrOutPrin = loan.getXfrOutPrin();
		
		//剩余金额
		BigDecimal remainAmt = attachInfo.getReturnAmt();
		BigDecimal postAmt = BigDecimal.ZERO;
		BigDecimal prinBal = BigDecimal.ZERO;
		
		// 逾期term处理
		for (ClsTerm term : info.getTermList()) {
			//逾期
			BigDecimal termPrin = term.getCtdPrin();
			
			if(remainAmt.compareTo(termPrin) > 0) {
				postAmt = termPrin;
				prinBal = BigDecimal.ZERO;
				remainAmt = remainAmt.subtract(termPrin);
			} else {
				postAmt = remainAmt;
				prinBal = termPrin.subtract(remainAmt);
				remainAmt = BigDecimal.ZERO;
			}
			
			// 更新Plan的余额成份 已还金额
			bnpManager.setDueBnpBal(info.getLoan(), term, info.getTermFeeMap(), CTD_PRINCIPAL, prinBal);
			bnpManager.addPaidBnpBal(info.getLoan(), term, info.getTermFeeMap(), CTD_PRINCIPAL, postAmt);
			
			logger.debug("还已到期本金，期数[{}]，期供本金[{}]，入账本金[{}]，本金余额[{}], 剩余未分配金额[{}]", term.getTermNo(), termPrin, postAmt, prinBal, remainAmt);
			if(!isTrial) {
				txnManager.saveTxnGl(null, loan, term, txn, PRINCIPAL, postAmt, balSheetMap.get(term.getTermNo()), info.getProcessDate());
			}
			// term状态更新
			BigDecimal dueBal = termManager.getTermBalWithAcru(term, info.getProcessDate());
			if(KcNumberUtils.gtZero(dueBal)) {
				// 存在逾期，考虑只剩本金，被退货冲销的情况
				intSettleManager.checkAndWaive(info, term, info.getProcessDate());
				if(term.getPaidOutDate() == null){
					term.setPaidOutDate(info.getProcessDate());
				}
				term.setTermStatus(TermStatus.S);
				ageCodeManager.resetAgeCode(term);
			}
			
			if(KcNumberUtils.leZero(remainAmt)) {
				break;
			}
		}
		
		if(origUnXfrTerm != null && KcNumberUtils.gtZero(remainAmt)) {
			// 未到期冲销
			BigDecimal remainXfrOutPrin = BigDecimal.ZERO; // 退货后剩余本金
			// 剩余金额 > 0
			if(remainAmt.compareTo(xfrOutPrin) > 0) {
				postAmt = xfrOutPrin;
				remainXfrOutPrin = BigDecimal.ZERO;
				remainAmt = remainAmt.subtract(xfrOutPrin);
			} else {
				postAmt = remainAmt;
				remainXfrOutPrin = xfrOutPrin.subtract(remainAmt);
				remainAmt = BigDecimal.ZERO;
			}
			
			logger.debug("重算还款计划，还款未到期本金[{}]，待重算还款计划本金[{}]，剩余未分配金额[{}]", postAmt, xfrOutPrin, remainAmt);
			
			loan.setXfrOutPrin(remainXfrOutPrin);
			
			if(!isTrial) {
				// 未xfr的出在当期
				txnManager.saveTxnGl(null, loan, info.getTermMap().get(loan.getTermNo()), txn, PRINCIPAL, postAmt, balSheetMap.get(loan.getTermNo()), info.getProcessDate());
			}
			
			// 重算还款计划
			builder.build(info, BuildInfo.buildInfo(remainXfrOutPrin, loan.getIntRate(), loan.getIntRatePeriod(), loan.getLastCycleDate(), origUnXfrTerm.getPmtDueDate(), loan.getLoanTerm() - origUnXfrTerm.getTermNo() + 1, origUnXfrTerm.getTermNo(), KC.json.reSerializerNoNull(info.getLoanDef().getAttachInfo(), LoanDefItem.class)), isTrial);
			
			// 处理已计利息
			ClsTerm beginXfrOutTerm = info.getTermMap().get(origUnXfrTerm.getTermNo());
			beginXfrOutTerm.setAcctingInt(beginXfrOutTerm.getAcctingInt().add(origUnXfrTerm.getAcctingInt()));
			beginXfrOutTerm.setSchdInt(origUnXfrTerm.getAcctingInt());
		}
		
		
		//如果还有剩余，则对剩余入账金额进行分配
		if(remainAmt.compareTo(BigDecimal.ZERO)>0){
			logger.debug("剩余本金[{}]，对其他成分进行还款分配",remainAmt);
			
			//TODO
			//考虑未来的期数不参与还款分配；解决方案是将info的termList中的值暂时移除；
			//目前不考虑该问题是因为，当未来期的本金为0时，该期不会有息费；但是不排除未来会有
			paymentHier.returnHier(info, txn, null, remainAmt);
			//统计贷款信息
			info.getLoan().setLastRepayDate(info.getProcessDate());
		}
		
		
		// 统计
		buildHelper.statFee(info, loan);
		//统计退货信息
		//目前这个退货累计金额可能会大于本金
		loan.setReturnAmt(info.getLoan().getReturnAmt().add(attachInfo.getReturnAmt()));
		loan.setReturnCnt(info.getLoan().getReturnCnt()+1);
		
		//统计Loan信息
		loanManager.statLoan(info);
		
		// 退货事件记录
		if(!isTrial) {
			loanManager.saveLoanEvent(info.getLoan(), LoanEventConstants.RETURNS, info.getProcessTime(), "退货成功, 退货金额["+attachInfo.getReturnAmt()+"]");
		}
	}

}
