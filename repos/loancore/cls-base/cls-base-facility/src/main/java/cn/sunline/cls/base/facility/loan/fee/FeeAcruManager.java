package cn.sunline.cls.base.facility.loan.fee;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.param.constants.BucketConstants.*;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;

import cn.sunline.cls.base.facility.util.KcDateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.loan.backdate.BackdateManager;
import cn.sunline.cls.base.facility.posting.BlockCodeManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.loan.fee.LateFeeDef;
import cn.sunline.cls.param.def.loan.fee.MulctFeeDef;
import cn.sunline.cls.param.def.loan.fee.MulctTable;
import cn.sunline.cls.param.enums.BackdateDirection;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;

/**
 * 费用累计管理员
 * @author liruilin
 *
 */
@Service
public class FeeAcruManager {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private UnifiedParameterFacility parameterFacility;
	@Autowired
	private BlockCodeManager blockCodeManager;
	@Autowired
	private BackdateManager backdateManager;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private TermManager termManager;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private BnpManager bnpManager;
	
	
	/**
	 * 罚金补记
	 * FIXME 如果回溯日期（postDate-txnDate）跨多个账单日存在问题，暂不处理
	 * @param info
	 * @return
	 */
	public void acruMulctFeeFillUp(LoanInfo info, Date beginDate, Date endDate){
		ClsLoan loan = info.getLoan();
		
		int jumpDays = KC.date.daysBetween(beginDate, endDate);
		if(jumpDays < 1){// 日期没有差值，不需补记。
			return;
		}
		
		ClsTerm lastTermO = termManager.findLastTermO(info);
		if(lastTermO == null){
			logger.warn("罚金累计，未发现逾期的term，不累计");
			return;
		}
		info.setPostingTerm(lastTermO);
		
		MulctTable mulctTable = parameterFacility.retrieveParameterObject(info.getProductSub().mulctTableCd, MulctTable.class);
		// 计算开始日期到借据逾期日期相差天数
		
		int beginDays = getOverDueDays(loan, beginDate, mulctTable);
		Date lastCycleDate = loan.getLastCycleDate() == null ? loan.getSetupDate() : loan.getLastCycleDate();
		if(KcDateUtils.containsDateRightOpen(lastCycleDate, beginDate, endDate)){
			// 跨越账单日 分账单日前后结罚金
			// TODO 逻辑需要检查 逻辑需要检查 逻辑需要检查
			int beginToCycleDays = KC.date.daysBetween(beginDate, lastCycleDate);
			
			// 倒数第2个termO
			ClsTerm lastSecondTerm = termManager.findTermByTermNo(info, lastTermO.getTermNo() -1 );
			if(lastSecondTerm == null || !lastSecondTerm.getTermStatus().isOverDue()){
				// 如果没倒数第2个term或者未逾期，直接入到最后一个term
				lastSecondTerm = lastTermO;
			}
			
			for (int mulctFeeKey : mulctTable.mulctFeeDefMap.keySet()) {
				// 遍历需要收费金额
				if(rangeIn(mulctFeeKey, beginDays, beginDays + beginToCycleDays)){
					info.setPostingTerm(lastSecondTerm);
					mulctFeePosting(info, lastSecondTerm, mulctTable, mulctFeeKey);
				} else if(rangeIn(mulctFeeKey, beginDays + beginToCycleDays, beginDays + jumpDays)){
					mulctFeePosting(info, lastTermO, mulctTable, mulctFeeKey);
				}
			}
		} else {
			for (int mulctFeeKey : mulctTable.mulctFeeDefMap.keySet()) {
				// 遍历需要收费金额
				if(rangeIn(mulctFeeKey, beginDays, beginDays + jumpDays)){
					mulctFeePosting(info, lastTermO, mulctTable, mulctFeeKey);
				}
			}
		}
		
	}
	
	/**
	 * 记录罚金
	 * @param info
	 */
	public void acruMulctFee(LoanInfo info) {
		ClsLoan loan = info.getLoan();
		ClsTerm term = termManager.findLastTermO(info);
		if(term == null){
			logger.warn("借据[{}]找不到罚金入账对应期[{}]，无法罚金入账", loan.getBillNo(), KC.date.truncatedCompareTo(info.getProcessDate(), info.getLoan().getExpireDate(), Calendar.DATE) > 0  ? info.getLoan().getTermNo() : info.getLoan().getTermNo() - 1);
			return;
		}
		info.setPostingTerm(term);
		MulctTable mulctTable = parameterFacility.retrieveParameterObject(info.getProductSub().mulctTableCd, MulctTable.class);
		int days = this.getOverDueDays(loan, info.getProcessDate(), mulctTable);
		if(mulctTable.mulctFeeDefMap.containsKey(days)) {
			mulctFeePosting(info, term, mulctTable, days);
		}
	}
	
	/**
	 * 记录滞纳金 需要指定入账的term
	 * @param info
	 * @param lateFeeDef
	 * @param term
	 */
	public void acruLateFee(LoanInfo info, LateFeeDef lateFeeDef, ClsTerm term) {
		ClsLoan loan = info.getLoan();
		info.setPostingTerm(term);
		
		BigDecimal radixAmt = RadixUtils.getRadixAmt(lateFeeDef.lateFeeRadix, loan, term);
		BigDecimal lateFeeAmt = radixAmt.multiply(lateFeeDef.lateFeeRate).add(lateFeeDef.lateFeeVal).setScale(RESULT_SCALE, ROUNDING_MODE);
		logger.debug("滞纳金金额: " +lateFeeAmt);
		
		// 滞纳金修正
		if(lateFeeAmt.compareTo(lateFeeDef.maxAmt) >0){
			lateFeeAmt = lateFeeDef.maxAmt;
			logger.debug("修正滞纳金最大金额: " +lateFeeAmt);
		}else if(lateFeeAmt.compareTo(lateFeeDef.minAmt) <0){
			lateFeeAmt = lateFeeDef.minAmt;
			logger.debug("修正滞纳金最小金额: " +lateFeeAmt);
		}

		if(orderManager.hasJourneyOrder(info.getLoan().getBillNo())){
			// 记录在途滞纳金 
			bnpManager.setTransitBnpBal(term, TRANSIT_LATE_FEE, bnpManager.getTransitBnpBal(term, TRANSIT_LATE_FEE).add(lateFeeAmt));
		}
		
		if(info.isBackdateAcru()){
			// 记录回溯补偿日志
			backdateManager.saveBackdateLog(info, info.getBackdateTxn(), term, BackdateDirection.A, CTD_LATE_FEE, lateFeeAmt);
		}
		
		// 滞纳金入账
		txnManager.postingTxn(info, info.getOrder(), term, TxnCode.G311, lateFeeAmt);
		
	}

	/**
	 * 计算罚金金额并入账
	 * 
	 * @param info
	 * @param term
	 * @param mulctTable
	 * @param days
	 */
	private void mulctFeePosting(LoanInfo info, ClsTerm term, MulctTable mulctTable, int days) {
		logger.debug("达到收取罚金线: " +days);
		
		// 计算罚金
		MulctFeeDef mulctFee = mulctTable.mulctFeeDefMap.get(days);
		BigDecimal radixAmt = RadixUtils.getRadixAmt(mulctTable.mulctFeeRadix, info.getLoan(), term);
		BigDecimal mulctFeeAmt = radixAmt.multiply(mulctFee.mulctFeeRate).add(mulctFee.mulctFeeVal).setScale(RESULT_SCALE, ROUNDING_MODE);
		logger.debug("罚金金额: " +mulctFeeAmt);
		
		if(orderManager.hasJourneyOrder(info.getLoan().getBillNo())){
			// 记录在途罚金 
			bnpManager.setTransitBnpBal(term, TRANSIT_MULCT_FEE, bnpManager.getTransitBnpBal(term, TRANSIT_MULCT_FEE).add(mulctFeeAmt));
		}
		
		if(info.isBackdateAcru()){
			// 记录回溯补偿日志
			backdateManager.saveBackdateLog(info, info.getBackdateTxn(), term, BackdateDirection.A, CTD_MULCT_FEE, mulctFeeAmt);
		}
		
		// 滞纳金入账
		txnManager.postingTxn(info, info.getOrder(), term, TxnCode.G301, mulctFeeAmt);
	}
	
	/**
	 * 计算从指定日期到逾期日期的天数
	 * 逾期日期为空返回0
	 * @param loan
	 * @param date
	 * @param mulctTable
	 * @return
	 */
	public int getOverDueDays(ClsLoan loan, Date date, MulctTable mulctTable) {
		int days = 0;
		switch (mulctTable.mulctFeeMethod) {
		case CPD:
//			if(loan.getCpdDate()==null){
//				days = 0;
//			}else{
//				days = KC.date.daysBetween(loan.getCpdDate(), date);
//				logger.debug("按CPD规则, 逾期天数: " +days);
//			}
			break;
		case DPD:
//			if(loan.getDpdDate()==null){
//				days = 0;
//			}else{
//				days = KC.date.daysBetween(loan.getDpdDate(), date);
//				logger.debug("按DPD规则, 逾期天数: " +days);
//			}
			break;
		default:
			throw new ProcessException("罚金收取方式异常: " +mulctTable.mulctFeeMethod);
		}
		return days;
	}
	
	/**
	 * 判断x是否在区间[min, max)
	 * @param x
	 * @param min
	 * @param max
	 * @return
	 */
	private boolean rangeIn(int x, int min, int max) {
		return Math.max(min, x) == Math.min(x, max-1);
	}

	/**
	 * 产品是收取罚金、且借据逾期、且锁定码没有免除罚金，则收取罚金返回true
	 * @param loan
	 * @param product
	 * @return
	 */
	public boolean isMulctFee(ClsLoan loan, Product product) {
		if(null == product.isMulctFee || !product.isMulctFee.getBooleanValue()){
			logger.debug("借据[{}]产品[{}]不收取罚金", loan.getBillNo(), product.productCd);
			return false;
		} else if(!loanManager.isLoanOverDue(loan)){
			logger.debug("借据[{}]逾期日期为空，不收取罚金", loan.getBillNo());
			return false;
		} else if (loan.getLoanStatus() == LoanStatus.W) {
			logger.debug("借据[{}]已核销，不收取罚金", loan.getBillNo());
			return false;
		} else if(blockCodeManager.getMulctFeeWaiveInd(loan.getBlockCode()).getBooleanValue()){
			logger.debug("借据[{}]锁定码[{}]不收取罚金", loan.getBillNo(), loan.getBlockCode());
			return false;
		}
		return true;
	}
	
	public boolean isLateFee(ClsLoan loan, Product product, LateFeeDef lateFeeDef){
		if(null == product.isLateFee || !product.isLateFee.getBooleanValue()){
			logger.debug("借据[{}]产品[{}]不收取滞纳金", loan.getBillNo(), product.productCd);
			return false;
		} else if(loan.getOverDueAmt().compareTo(BigDecimal.ZERO) <=0){
			logger.debug("借据[{}]未滞纳，不收取滞纳金", loan.getBillNo());
			return false;
		} else if(loan.getOverDueAmt().compareTo(lateFeeDef.tolerAmt) <=0){
			logger.debug("借据[{}]逾期金额[{}]低于滞纳容忍金额[{}]，不收取滞纳金", loan.getBillNo(), loan.getOverDueAmt(), lateFeeDef.tolerAmt);
			return false;
		} else if(blockCodeManager.getLateFeeWaiveInd(loan.getBlockCode()).getBooleanValue()){
			logger.debug("借据[{}]锁定码[{}]不收取滞纳金", loan.getBillNo(), loan.getBlockCode());
			return false;
		}
		return true;
		
	}

}
