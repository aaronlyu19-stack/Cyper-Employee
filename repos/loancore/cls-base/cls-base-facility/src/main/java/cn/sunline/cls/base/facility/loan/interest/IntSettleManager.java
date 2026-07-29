package cn.sunline.cls.base.facility.loan.interest;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.param.constants.BucketConstants.ACRU_COMP;
import static cn.sunline.cls.param.constants.BucketConstants.ACRU_INT_DELAY;
import static cn.sunline.cls.param.constants.BucketConstants.ACRU_PEN;
import static cn.sunline.cls.param.constants.BucketConstants.ACRU_PEN_PURPOSE;
import static cn.sunline.cls.param.constants.BucketConstants.CTD_COMPOUND;
import static cn.sunline.cls.param.constants.BucketConstants.CTD_INTEREST;
import static cn.sunline.cls.param.constants.BucketConstants.CTD_INTEREST_DELAY;
import static cn.sunline.cls.param.constants.BucketConstants.CTD_PENALTY;
import static cn.sunline.cls.param.constants.BucketConstants.CTD_PENALTY_PURPOSE;
import static cn.sunline.cls.param.constants.BucketConstants.acruBnps;
import static cn.sunline.cls.param.constants.BucketConstants.transitMap;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import cn.sunline.cls.base.facility.constants.ReadMe;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.posting.BlockCodeManager;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;

/**
 * 结息、免息管理
 * @see {@link ReadMe}
 * @author liruilin
 */
@Component
public class IntSettleManager {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BlockCodeManager blockCodeManager;
	@Autowired
	private AcctingManager acctingManager;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private BnpManager bnpManager;
	@Autowired
	private TxnManager txnManager;
	
	/**
	 * 结息日日结息
	 * 现有方案设计为了回溯，取消按期结息
	 * @param info
	 */
	@Deprecated
	public void settleTermCycleDate(LoanInfo info){
		logger.warn("结息日结息@Deprecated，无实现");
//		for (ClsTerm term : info.getTermList()) {
//			for (String bnp : settleBnps) {
//				this.settleTermInt(info, term, BigDecimal.ZERO, bnp);
//			}
//		}
	}
	
	/**
	 * 结息，如果锁定码需要免息，则直接免息
	 * @param info 
	 * @param term 需要结息的term
	 * @param txnAmt 还款时放剩余为还款分配金额
	 * @param targetBnp 结息目标bnp
	 */
	public void settleTermInt(LoanInfo info, ClsTerm term, BigDecimal txnAmt, String targetBnp) {
		// 转出计划不结息
		if (term.getTermType().isXfrOut()) return;
		
		switch (targetBnp) {
		case CTD_INTEREST: // 当期利息 结转时直接new了交易
			return;
		case CTD_INTEREST_DELAY: 
			this.settleTermInt(info, term, txnAmt, targetBnp, ACRU_INT_DELAY, TxnCode.G211, blockCodeManager.getInterestWaiveInd(info.getLoan().getBlockCode()).getBooleanValue()); 
			return;
		case CTD_PENALTY: 
			this.settleTermInt(info, term, txnAmt, targetBnp, ACRU_PEN, TxnCode.G221, blockCodeManager.getPenaltyWaiveInd(info.getLoan().getBlockCode()).getBooleanValue()); 
			return;
		case CTD_PENALTY_PURPOSE: 
			this.settleTermInt(info, term, txnAmt, targetBnp, ACRU_PEN_PURPOSE, TxnCode.G231, blockCodeManager.getPenaltyPurposeWaiveInd(info.getLoan().getBlockCode()).getBooleanValue()); 
			return;
		case CTD_COMPOUND: 
			this.settleTermInt(info, term, txnAmt, targetBnp, ACRU_COMP, TxnCode.G241, blockCodeManager.getCompoundWaiveInd(info.getLoan().getBlockCode()).getBooleanValue()); 
			return;
		default: 
			logger.debug("目标bnp[{}]不需要结息", targetBnp);
			return ;
		}
	}
	
	/**
	 * 全额结息，如果锁定码需要免息，则直接免息
	 * @param info 
	 * @param term 需要结息的term
	 * @param targetBnp 结息目标bnp
	 */
	public void settleTermInt(LoanInfo info, ClsTerm term, String targetBnp) {
		// 转出计划不结息
		if (term.getTermType().isXfrOut()) return;
		
		switch (targetBnp) {
		case CTD_INTEREST: // 当期利息 结转时直接new了交易
			return;
		case CTD_INTEREST_DELAY: 
			this.settleTermInt(info, term, null, targetBnp, ACRU_INT_DELAY, TxnCode.G211, blockCodeManager.getInterestWaiveInd(info.getLoan().getBlockCode()).getBooleanValue()); 
			return;
		case CTD_PENALTY: 
			this.settleTermInt(info, term, null, targetBnp, ACRU_PEN, TxnCode.G221, blockCodeManager.getPenaltyWaiveInd(info.getLoan().getBlockCode()).getBooleanValue()); 
			return;
		case CTD_PENALTY_PURPOSE: 
			this.settleTermInt(info, term, null, targetBnp, ACRU_PEN_PURPOSE, TxnCode.G231, blockCodeManager.getPenaltyPurposeWaiveInd(info.getLoan().getBlockCode()).getBooleanValue()); 
			return;
		case CTD_COMPOUND: 
			this.settleTermInt(info, term, null, targetBnp, ACRU_COMP, TxnCode.G241, blockCodeManager.getCompoundWaiveInd(info.getLoan().getBlockCode()).getBooleanValue()); 
			return;
		default: 
			logger.debug("目标bnp[{}]不需要结息", targetBnp);
			return ;
		}
	}

	/**
	 * 根据还款金额结息处理, 若还款金额null则全额结息
	 * @param info
	 * @param term
	 * @param txnAmt
	 * @param targetBnp
	 * @param acruIntBnp
	 * @param txnCode
	 * @param isInterestWaive
	 */
	private void settleTermInt(LoanInfo info, ClsTerm term, BigDecimal txnAmt, String targetBnp, String acruIntBnp,
			TxnCode txnCode, boolean isInterestWaive) {
		if(isInterestWaive) {
			// 锁定码免息
			waive(info, term, acruIntBnp, info.getLoan().getBlockCode());
			return;
		}
		
		BigDecimal acruAmt = bnpManager.getAcruBnpBal(term, acruIntBnp).setScale(RESULT_SCALE, ROUNDING_MODE);
		if(acruAmt.compareTo(BigDecimal.ZERO) <= 0) return;
		if(txnAmt!=null && txnAmt.compareTo(BigDecimal.ZERO) <= 0) return;
		
		BigDecimal settleAmt = BigDecimal.ZERO;
		
		if(txnAmt == null){
			settleAmt = acruAmt;
			bnpManager.setAcruBnpBal(term, acruIntBnp, BigDecimal.ZERO);
		}else{
			if(txnAmt.compareTo(acruAmt) >= 0){
				//还款金额 >= 累计利息金额 
				settleAmt = acruAmt;
				bnpManager.setAcruBnpBal(term, acruIntBnp, BigDecimal.ZERO);
			} else {
				//还款金额 < 累计利息金额 
				settleAmt = txnAmt;
				bnpManager.setAcruBnpBal(term, acruIntBnp, bnpManager.getAcruBnpBal(term, acruIntBnp).subtract(txnAmt));
			}
		}
		
		// 结息金额>0，生成结息交易并入账
		if(settleAmt.compareTo(BigDecimal.ZERO) > 0) {
			logger.debug("结息处理，[{}]结息金额[{}]", targetBnp, settleAmt);
			txnManager.postingTxn(info, info.getOrder(), term, txnCode, settleAmt);
		}
	}
	
	/**
	 * 检查宽限日则免息
	 * @param term
	 */
	public void checkAndWaive(LoanInfo info, ClsTerm term, Date checkDate) {
		if(KC.date.truncatedDateCompareTo(checkDate, term.getGraceDate()) <= 0){
			for(String bnp : acruBnps){
				this.waive(info, term, bnp);
			}
		}
	}

	/**
	 * 执行免息 锁定码免息
	 * @param term
	 * @param acruIntBnp
	 * @param blockCode loan上的锁定码
	 */
	public void waive(LoanInfo info, ClsTerm term, String acruIntBnp, String blockCode) {
		BigDecimal bnpBal = bnpManager.getAcruBnpBal(term, acruIntBnp);
		if(KcNumberUtils.gtZero(bnpBal)){
			logger.debug("锁定码［{}］免息,［{}］免息金额［{}］", blockCode, acruIntBnp, bnpManager.getAcruBnpBal(term, acruIntBnp));
			bnpManager.setAcruBnpBal(term, acruIntBnp, BigDecimal.ZERO);
			
			if(Constants.isDailyAccting.getBooleanValue()){
				txnManager.saveTxnGl(info.getLoan(), term, acruIntBnp, bnpBal.setScale(Constants.RESULT_SCALE, Constants.ROUNDING_MODE), acctingManager.getAcctingBackdateTxnCode(acruIntBnp), info.getBalSheetMap().get(term.getTermNo()), info.getProcessDate());
			}
		}
	}
	
	/**
	 * 执行免息 宽限日免息 
	 * @param info
	 * @param term
	 * @param acruIntBnp
	 */
	public void waive(LoanInfo info, ClsTerm term, String acruIntBnp) {
		BigDecimal bnpBal = bnpManager.getAcruBnpBal(term, acruIntBnp);
		if(KcNumberUtils.gtZero(bnpBal)){
			logger.debug("宽限日前还款［{}］免息,［{}］免息金额［{}］", KC.date.format(term.getGraceDate(), KC.datetimePattern.DATE), acruIntBnp, bnpManager.getAcruBnpBal(term, acruIntBnp));
			bnpManager.setAcruBnpBal(term, acruIntBnp, BigDecimal.ZERO);
			
			if(Constants.isDailyAccting.getBooleanValue()){
				txnManager.saveTxnGl(info.getLoan(), term, acruIntBnp, bnpBal.setScale(Constants.RESULT_SCALE, Constants.ROUNDING_MODE), acctingManager.getAcctingBackdateTxnCode(acruIntBnp), info.getBalSheetMap().get(term.getTermNo()), info.getProcessDate());
			}
		}
	}

	/**
	 * 清除在途金额
	 * @param loan
	 */
	public void cleanTransitBnp(ClsLoan loan) {
		this.cleanTransitBnp(loanInquirer.findDueTerm(loan.getBillNo()));
	}
	
	/**
	 * 清除在途金额
	 * @param terms
	 */
	public void cleanTransitBnp(List<ClsTerm> terms) {
		for (ClsTerm term : terms) {
			for (String bnpType : transitMap.values()) {
				bnpManager.setTransitBnpBal(term, bnpType, BigDecimal.ZERO);
			}
		}
	}

}
