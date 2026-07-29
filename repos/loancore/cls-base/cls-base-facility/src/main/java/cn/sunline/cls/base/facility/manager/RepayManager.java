package cn.sunline.cls.base.facility.manager;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayReg;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.RepayRegStatus;
import cn.sunline.cls.param.enums.RepayType;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.enums.Indicator;

@Component
public class RepayManager {
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private TermManager termManager;
	
//	@Autowired
//	private RClsRepayReg rRepayReg;
	
	public ClsRepayReg newRepayReg(ClsLoan loan, BigDecimal txnAmt, String custName,
			RepayType repayType, Date promiseDate, Indicator isNeedAudit ,
			String applyUserId, String applyUserName, Date applyTime, String applyMemo, 
			String exSystem, String exTxnSeq, String attachInfo){
		ClsRepayReg repayReg = new ClsRepayReg();

		repayReg.setOrg(loan.getOrg());
		repayReg.setApplyMemo(applyMemo);
		repayReg.setApplyTime(applyTime);
		repayReg.setApplyUserId(applyUserId);
		repayReg.setApplyUserName(applyUserName);
		
		repayReg.setIsNeedAudit(isNeedAudit);
//		repayReg.setAuditMemo(auditMemo);
//		repayReg.setAuditResult(auditResult);
//		repayReg.setAuditTime(auditTime);
//		repayReg.setAuditUserId(auditUserId);
//		repayReg.setAuditUserName(auditUserName);
		
		repayReg.setTxnAmt(BigDecimal.ZERO);
		
		repayReg.setBillNo(loan.getBillNo());
		repayReg.setLoanAcctNo(loan.getLoanAcctNo());
		repayReg.setCustId(loan.getCustId());
		repayReg.setProductCd(loan.getProductCd());
		repayReg.setPromiseAmt(txnAmt);
		repayReg.setPromiseDate(promiseDate);
		repayReg.setRepayRegStatus(RepayRegStatus.U);
		repayReg.setRepayType(repayType);
		
		repayReg.setXfrAcctName(custName);
		
		repayReg.setExSystem(exSystem);
		repayReg.setExTxnSeq(exTxnSeq);
		
		repayReg.setAttachInfo(attachInfo);
		repayReg.setUid(loan.getUid());
		
		return repayReg;
	}
	
	public ClsRepayReg saveRepayReg(ClsLoan loan, BigDecimal txnAmt, String custName,
			RepayType repayType, Date promiseDate, Indicator isNeedAudit ,
			String applyUserId, String applyUserName, Date applyTime, String applyMemo, 
			String exSystem, String exTxnSeq, String attachInfo){
		ClsRepayReg repayReg = this.newRepayReg(loan, txnAmt, custName, 
				repayType, promiseDate, isNeedAudit, 
				applyUserId, applyUserName, applyTime, applyMemo, 
				exSystem, exTxnSeq, attachInfo);
		em.persist(repayReg);
		return repayReg;
	}

	public ClsRepayReg updateRepayReg(ClsRepayReg repayReg, String orderId){
		repayReg.setOrderId(orderId);
		em.persist(repayReg);
		return repayReg;
	}
	
	/**
	 * 计算repayAmt能否还清term
	 * TODO 目前用于term未到期试算
	 * @param loan
	 * @param term
	 * @param trialAmt 试算金额，根据需要，累计溢缴款
	 * @param bizDate
	 * @return 还完该term后剩余金额
	 */
	public BigDecimal trialTermRepay(ClsLoan loan, ClsTerm term, BigDecimal trialAmt, Date bizDate){
		BigDecimal needRepayAmt = BigDecimal.ZERO;
		if(term.getTermStatus() == TermStatus.U){
			// term 未到期
			needRepayAmt = term.getSchdAmt();
		} else if(term.getTermStatus().isEnd()){
			// term 已还清 需还金额为0
		} else {
			// 到期 未还清
			needRepayAmt = termManager.getTermBalWithAcru(term, bizDate);
		}
		return trialAmt.subtract(needRepayAmt);
	}
	
}
