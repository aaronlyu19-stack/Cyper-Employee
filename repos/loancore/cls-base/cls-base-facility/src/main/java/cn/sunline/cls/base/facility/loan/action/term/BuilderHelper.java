package cn.sunline.cls.base.facility.loan.action.term;

import static cn.sunline.cls.param.constants.BucketConstants.servFeeList;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.util.KcNumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.Maps;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.attach.WithdrawItem;
import cn.sunline.cls.base.facility.loan.fee.ServiceFeeManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.TermType;

@Service
public class BuilderHelper {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	public static final int SINGLE_TERM_NO = 0;
	public static final int CURR_TERM_NO = 1;
	
	@Autowired
	private ServiceFeeManager serviceFeeManager;
	@Autowired
	private TermManager termManager;
	@Autowired
	private BnpManager bnpManager;
	@Autowired
	private TxnManager txnManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	/**
	 * 创建趸交期
	 * @param info
	 */
	public void buildSingleTerm(LoanInfo info, TermType termType, boolean isTrial) {
		ClsLoan loan = info.getLoan();
		
		
		// 趸交费
		WithdrawItem loanRegAttach = (WithdrawItem)info.getAttachInfo();
		Map<String, BigDecimal> feeMap = loanRegAttach.getSingleFeeMap();
		
		// 有趸交费就放在第0期
		BigDecimal loanPrin = loanRegAttach.getLoanPrin();
		if(loanRegAttach.getLendingAmt().equals(loanPrin) && loanRegAttach.getWithdrawAmt().equals(loanPrin)){
			return;
		}
		
		// 趸交处理, 期数回滚
		loan.setTermNo(SINGLE_TERM_NO);
		
		// 趸交期供
		ClsTerm singleTerm = termManager.newTerm(loan, termType, info.getProcessDate(), SINGLE_TERM_NO, BigDecimal.ZERO, loanPrin, BigDecimal.ZERO, info.getProcessDate(), info.getProduct());
		info.getTermMap().put(SINGLE_TERM_NO, singleTerm);
		
		if(!isTrial){
			em.persist(singleTerm);
			
			
		}
		
		// 固定服务费
		for (String bnpType : servFeeList) {
			if(feeMap.containsKey(bnpType)){
				BigDecimal servFeeAmt = feeMap.get(bnpType);
				// 固定服务费
				if(KcNumberUtils.gtZero(servFeeAmt)){
					// 更新应还
					bnpManager.setSchdServFeeBal(info.getLoan(), singleTerm, null, bnpType, servFeeAmt);
				}
				// 交易
				if(!isTrial){
					ClsTxn txn = txnManager.saveTxn(info.getLoan(), info.getOrder(), serviceFeeManager.getSingleServFeeTxnCode(bnpType), servFeeAmt, info.getProcessDate(), info.getProcessTime());
					txnManager.saveTxnGl(null, info.getLoan(), singleTerm, txn, bnpType, servFeeAmt, BalSheet.N, info.getProcessDate());
				}
			}
		}
		
		// 自定义费
		for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
			BigDecimal servFeeAmt = feeMap.get(loanFeeDef.getLoanFeeCd());
			servFeeAmt = servFeeAmt == null ? BigDecimal.ZERO : servFeeAmt;
			// 自定义服务费
			ClsTermFee termFee= termManager.newTermFee(singleTerm, loanFeeDef.getLoanFeeCd(), loanFeeDef.getLoanFeeName(), servFeeAmt);
			info.getTermFeeMap().put(termManager.getTermFeeKey(singleTerm.getTermNo(), loanFeeDef.getLoanFeeCd()), termFee);
			if(KcNumberUtils.gtZero(servFeeAmt)){
				// 更新应还
				bnpManager.setSchdServFeeBal(info.getLoan(), singleTerm, termFee, loanFeeDef.getLoanFeeCd(), servFeeAmt);
			}
			// 交易
			if(!isTrial){
				em.persist(termFee);
				
				//趸交费入账
				ClsTxn txn = txnManager.saveTxn(info.getLoan(), info.getOrder(), serviceFeeManager.getSingleServFeeTxnCode(loanFeeDef.getLoanFeeCd()), servFeeAmt, info.getProcessDate(), info.getProcessTime(), termFee);
				txnManager.saveTxnGl(null, info.getLoan(), singleTerm, txn, loanFeeDef.getLoanFeeCd(), servFeeAmt, BalSheet.N, info.getProcessDate());
			}
		}
		
		// 恢复termNo
		loan.setTermNo(CURR_TERM_NO);
	}
	
	/**
	 * 1.刷新term<br>
	 * 2.保存期供及费到历史表<br>
	 * 3.更新loan和已到期term的regId<br>
	 * 4.删除未到期
	 * @param info
	 * @param isTrial
	 * @return 返回第一个未到期的term
	 */
	public ClsTerm refreshTerm(LoanInfo info, boolean isTrial) {
		return this.refreshTerm(info, isTrial, true, true);
	}
	
	/**
	 * 1.刷新term<br>
	 * 2.保存期供及费到历史表<br>
	 * 3.更新loan和term的regId<br>
	 * 4.不删除未到期
	 * @param info
	 * @param isTrial
	 * @return
	 */
	public ClsTerm refreshTermReserveUnXfr(LoanInfo info, boolean isTrial) {
		return this.refreshTerm(info, isTrial, false, false);
	}
	
	/**
	 * 1.刷新term<br>
	 * 2.保存期供及费到历史表<br>
	 * 3.更新loan和term的regId<br>
	 * 4.删除未到期，但保留当前期
	 * @param info
	 * @param isTrial
	 * @return
	 */
	public ClsTerm refreshTermReserveCurr(LoanInfo info, boolean isTrial) {
		return this.refreshTerm(info, isTrial, true, false);
	}
	
	/**
	 * 1.刷新term<br>
	 * 2.保存期供及费到历史表<br>
	 * 3.更新loan和所有term的regId<br>
	 * 4. 根据条件 删除未到期
	 * @param info
	 * @param isTrial
	 * @param needRemove 是否删除未结转期
	 * @return 返回第一个未到期的term
	 */
	private ClsTerm refreshTerm(LoanInfo info, boolean isTrial, boolean needRemove, boolean removeCurrTerm) {
		String regId = info.getLoanReg().getLoanRegId();
		ClsTerm  origUnXfrTerm = null;
		
		info.getLoan().setLoanRegId(regId);

		Iterator<Integer> it = info.getTermMap().keySet().iterator();
		while(it.hasNext()){
			Integer termNo = it.next();
			ClsTerm term = info.getTermMap().get(termNo);
			if(!isTrial) {
				termManager.saveTermHst(term);
			}
			
			term.setLoanRegId(regId);
			if(!term.getTermStatus().isXfr()){
				if(origUnXfrTerm == null) {
					origUnXfrTerm = term;
				}
				if(needRemove && (removeCurrTerm || term.getTermNo() != info.getLoan().getTermNo())) {
					it.remove();
					if(!isTrial) {
						em.remove(term);
					}
				}
			}
			
			for(ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
				String key = termManager.getTermFeeKey(term.getTermNo(), loanFeeDef.getLoanFeeCd());
				ClsTermFee termFee = info.getTermFeeMap().get(key);
				// 当前所有期供费用移历史
				termManager.saveTermFeeHst(termFee);
				
				termFee.setLoanRegId(regId);
				if(!term.getTermStatus().isXfr()) {
					if(needRemove && (removeCurrTerm || term.getTermNo() != info.getLoan().getTermNo())) {
						info.getTermFeeMap().remove(key);
						if(!isTrial) {
							em.remove(termFee);
						}
					}
				}
			}
		}
		return origUnXfrTerm;
	}

	/**
	 * 删除传入的term，以及termFee
	 * 返回被删除的termFeeMap
	 *
	 * @param info
	 * @param term
	 * @param isTrial
	 * @return
	 */
	public Map<String, ClsTermFee> removeTermInfo(LoanInfo info, ClsTerm term, boolean isTrial) {
		int termNo = term.getTermNo();
		info.getTermMap().remove(termNo);
		if (!isTrial) {
			em.remove(term);
		}

		Map<String, ClsTermFee> feeMap = Maps.newHashMap();
		for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()) {
			String key = termManager.getTermFeeKey(term.getTermNo(), loanFeeDef.getLoanFeeCd());
			ClsTermFee termFee = info.getTermFeeMap().get(key);
			feeMap.put(key, termFee);
			info.getTermFeeMap().remove(key);
			if (!isTrial) {
				em.remove(termFee);
			}
		}
		return feeMap;
	}


	/**
	 * 根据期供的费用汇总到借据上
	 * 
	 * @param info
	 * @param loan
	 */
	public void statFee(LoanInfo info, ClsLoan loan) {
		if(loan.getLoanServFee().add(loan.getTermServFee()).add(loan.getGuaranteeFee()).add(loan.getTermFee()).compareTo(BigDecimal.ZERO) <=0){
			logger.debug("重新统计费用, 未收费");
			return;
		}
		
		BigDecimal loanServFee = BigDecimal.ZERO;
		BigDecimal termServFee = BigDecimal.ZERO;
		BigDecimal GuaranteeFee = BigDecimal.ZERO;
		BigDecimal servFee = BigDecimal.ZERO;
		
		for (ClsTerm term : info.getTermMap().values()) {
			loanServFee = loanServFee.add(term.getSchdLoanServFee());
			termServFee = termServFee.add(term.getSchdTermServFee());
			GuaranteeFee = GuaranteeFee.add(term.getSchdGuaranteeFee());
			
			for(ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
				String key = termManager.getTermFeeKey(term.getTermNo(), loanFeeDef.getLoanFeeCd());
				ClsTermFee termFee = info.getTermFeeMap().get(key);
				
				servFee = servFee.add(termFee.getSchdFeeAmt());
			}
			
		}
		loan.setLoanServFee(loanServFee);
		loan.setTermServFee(termServFee);
		loan.setGuaranteeFee(GuaranteeFee);
		loan.setTermFee(servFee);
		
		logger.debug("重新统计费用, 贷款服务费[{}], 分期服务费[{}], 担保费[{}], 其他费用[{}]", loanServFee, termServFee, GuaranteeFee, servFee);
	}
	
	/**
     * 处理 借据期供信息term
     * 1.保存期供及费项到历史表<br>
     * 2.过了账期日时，将已出账单的本金、利息、担保费做贷调处理<br>
     * <p>Title:refreshTerm </p>
     * <p>Description:  </p>
     * @author yxj
     * @date   2020年4月21日 
     * @param info
     * @return
     */
    public ClsTerm refreshTerm(LoanInfo info) {
        String regId = info.getLoanReg().getLoanRegId();//贷款登记编号
        
        ClsTerm  origUnXfrTerm = null;
        
        info.getLoan().setLoanRegId(regId);
        
        List<ClsTerm> terms = info.getTermList();
        for (ClsTerm clsTerm : terms) {
            Integer termNo = clsTerm.getTermNo();
            //将所有期供信息历史保存
            termManager.saveTermHst(clsTerm);
            
            clsTerm.setLoanRegId(regId);
            //借据服务费定义
            for(ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
                String key = termManager.getTermFeeKey(clsTerm.getTermNo(), loanFeeDef.getLoanFeeCd());
                //借据期供费用
                ClsTermFee termFee = info.getTermFeeMap().get(key);
                // 当前所有期供费用移历史
                termManager.saveTermFeeHst(termFee);
                termFee.setLoanRegId(regId);
            }
        }
        return origUnXfrTerm;
    }

}
