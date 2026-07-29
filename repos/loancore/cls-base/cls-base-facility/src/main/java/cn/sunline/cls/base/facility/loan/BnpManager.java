package cn.sunline.cls.base.facility.loan;

import static cn.sunline.cls.base.facility.constants.Constants.TERM_FEE_SPLIT;

import static cn.sunline.cls.param.constants.BucketConstants.*;
import static cn.sunline.cls.param.constants.ShuHeBucketConstants.*;
import static cn.sunline.cls.param.constants.ShuHeBucketConstants.AMC_FEE;
import static cn.sunline.cls.param.constants.ShuHeBucketConstants.INTEREST;
import static cn.sunline.cls.param.constants.ShuHeBucketConstants.LATE_FEE;
import static cn.sunline.cls.param.constants.ShuHeBucketConstants.PRINCIPAL;

import java.math.BigDecimal;
import java.util.*;

import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanBnpNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanSubBnpNewItem;
import cn.sunline.cls.infrastructure.shared.model.*;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.constants.ReadMe;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.trial.AdjustAmountInfoBo;
import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.DbCrInd;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 余额成分管理员
 * 
 * @see {@link ReadMe}
 * @author yuyang
 */
@Component
public class BnpManager {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	private static final String BNP_ERROR = "余额成份异常: ";

	@Autowired
	private ParamManager paramManager;
	@Autowired
	private TermManager termManager;

	@Autowired
	private TxnManager txnManager;

	@Autowired
	private AcctingManager acctingManager;

	
	/**
	 * 根据入账金额、借贷标识，计算bnp金额，同时更新余额
	 * @param loan
	 * @param term
	 * @param termFeeMap
	 * @param bnp
	 * @param postAmt 发生额 全正数
	 * @param dbCrInd
	 */
	public void updateDueBnpBal(ClsLoan loan, ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnp, BigDecimal postAmt, DbCrInd dbCrInd){
		BigDecimal origBnpAmt = this.getDueBnpBal(term, termFeeMap, bnp);
		if(dbCrInd == DbCrInd.M){
			return;
		} else if(dbCrInd == DbCrInd.C){
			postAmt = postAmt.negate();
		}
		this.doSetDueBnpBal(loan, term, termFeeMap, bnp, postAmt, origBnpAmt.add(postAmt));
	}
	
	/**
	 * 赋值期供各余额成份, 并更新余额
	 * @param loan
	 * @param term
	 * @param termFeeMap
	 * @param bnp
	 * @param bnpBal
	 */
	public void setDueBnpBal(ClsLoan loan, ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnp, BigDecimal bnpBal) {
		BigDecimal origBnpAmt = this.getDueBnpBal(term, termFeeMap, bnp);
		BigDecimal postAmt = bnpBal.subtract(origBnpAmt);
		this.doSetDueBnpBal(loan, term, termFeeMap, bnp, postAmt, bnpBal);
	}

	/**
	 * 数禾赋值期供各余额成份, 并更新余额
	 * @param term
	 * @param bnp
	 */
	public void setDueBnpBal(LoanInfo info, ClsTxn txn, ClsOrder order, ClsTerm term, String bnp, AdjustAmountInfoBo adjustAmountInfoBo, ClsTermExt clsTermExt) {

		//成分调减金额(负数表示调增)
		BigDecimal reduceValue = adjustAmountInfoBo.getReduceValue();
		//优惠券调减金额
		BigDecimal repayCouponDownValue = adjustAmountInfoBo.getRepayCouponDownValue();
		//成分实际还款入账金额
		BigDecimal repayValue = adjustAmountInfoBo.getRepayValue();
		//成分返现调整金额
		Integer changeRebateValue = adjustAmountInfoBo.getChangeRebateValue();

		// 返现调整
		if (MathUtil.notEqualsZero(changeRebateValue)) {
			if (clsTermExt == null) {
				throw new ProcessException(RespCode.E_001.name(), "termId {} termExt not find", term.getTermId());
			}
			this.updateRebateValue(clsTermExt, bnp, adjustAmountInfoBo);
		}
		//调减金额
		if(reduceValue.compareTo(BigDecimal.ZERO) != 0 ){
			this.updateReduceValue(info,txn,order,term,bnp,reduceValue);
		}
		//优惠金额
		if(repayCouponDownValue.compareTo(BigDecimal.ZERO) != 0){
			this.updateRepayCoupon(info,txn,order,term,bnp,repayCouponDownValue);
		}
	    //还款入账
		if(repayValue.compareTo(BigDecimal.ZERO) > 0){
			this.updateRepayValueBal(info,txn,order,term,bnp,repayValue);
		}
	}

	/**
	 * 数禾赋值期供各余额成份, 并更新余额(子成分)
	 *
	 * @param clsTermExt
	 * @param bnp
	 */
	public void setSubDueBnpBal(ClsTermExt clsTermExt, String bnp, AdjustAmountInfoBo subAdjustAmountInfoBo) {
		//成分调减金额(负数表示调增)
		BigDecimal reduceValue = subAdjustAmountInfoBo.getReduceValue();
		//优惠券调减金额
		BigDecimal repayCouponDownValue = subAdjustAmountInfoBo.getRepayCouponDownValue();
		//成分实际还款入账金额
		BigDecimal repayValue = subAdjustAmountInfoBo.getRepayValue();

		//调减金额
		if (reduceValue.compareTo(BigDecimal.ZERO) != 0) {
			this.updateReduceValue(clsTermExt, bnp, reduceValue);
		}
		//优惠金额
		if (repayCouponDownValue.compareTo(BigDecimal.ZERO) != 0) {
			this.updateRepayCoupon(clsTermExt, bnp, repayCouponDownValue);
		}
		//还款入账
		if (repayValue.compareTo(BigDecimal.ZERO) > 0) {
			this.updateRepayValueBal(clsTermExt, bnp, repayValue);
		}
	}

	/**
	 * 数禾赋值期供各余额成份, 并更新余额还款撤销
	 * @param term
	 * @param bnp
	 */
	public void setDueBnpBalRevoke(LoanInfo info, ClsTxn txn, ClsOrder order, ClsTerm term, String bnp, AdjustAmountInfoBo adjustAmountInfoBo) {
		
		//成分调减金额(负数表示调增)
		BigDecimal reduceValue = adjustAmountInfoBo.getReduceValue();
		//优惠券调减金额
		BigDecimal repayCouponDownValue = adjustAmountInfoBo.getRepayCouponDownValue();
		//成分实际还款入账金额
		BigDecimal repayValue = adjustAmountInfoBo.getRepayValue();
		
		//调减金额
		if(reduceValue.compareTo(BigDecimal.ZERO) != 0){
			this.updateReduceValue(info,txn,order,term,bnp,reduceValue.negate());
		}
		//优惠金额
		if(repayCouponDownValue.compareTo(BigDecimal.ZERO) != 0){
			this.updateRepayCoupon(info,txn,order,term,bnp,repayCouponDownValue.negate());
		}
		//还款入账
		if(repayValue.compareTo(BigDecimal.ZERO) > 0){
			this.updateRepayValueBal(info,txn,order,term,bnp,repayValue.negate());
		}
	}

	/**
	 * 数禾赋值期供各余额成份, 并更新余额还款撤销
	 * @param term
	 * @param bnp
	 */
	public void setDueBnpBalRevoke(ClsTermExt term, String bnp, AdjustAmountInfoBo subAdjustAmountInfoBo) {

		//成分调减金额(负数表示调增)
		BigDecimal reduceValue = subAdjustAmountInfoBo.getReduceValue();
		//优惠券调减金额
		BigDecimal repayCouponDownValue = subAdjustAmountInfoBo.getRepayCouponDownValue();
		//成分实际还款入账金额
		BigDecimal repayValue = subAdjustAmountInfoBo.getRepayValue();

		//调减金额
		if(reduceValue.compareTo(BigDecimal.ZERO) != 0){
			this.updateReduceValue(term,bnp,reduceValue.negate());
		}
		//优惠金额
		if(repayCouponDownValue.compareTo(BigDecimal.ZERO) != 0){
			this.updateRepayCoupon(term,bnp,repayCouponDownValue.negate());
		}
		//还款入账
		if(repayValue.compareTo(BigDecimal.ZERO) > 0){
			this.updateRepayValueBal(term,bnp,repayValue.negate());
		}
	}

	/**
	 * 更新各余额成份返现券金额
	 *
	 * @param clsTermExt
	 * @param bnp
	 * @param adjustAmountInfo
	 */
	private void updateRebateValue(ClsTermExt clsTermExt, String bnp, AdjustAmountInfoBo adjustAmountInfo) {
		switch (bnp) {
			case AMOUNT:
				clsTermExt.setSchdTotalRebateAmt(adjustAmountInfo.getPostRebateValue());
				break;
			case PRINCIPAL:
				clsTermExt.setSchdTotalRebatePrin(adjustAmountInfo.getPostRebateValue());
				break;
			case FEE:
				clsTermExt.setSchdTotalRebateInt(adjustAmountInfo.getPostRebateValue());
				break;
			case WARRANTY_FEE:
				clsTermExt.setSchdTotalRebateGuarFee(adjustAmountInfo.getPostRebateValue());
				break;
			case EARLY_SETTLE_FEE:
				clsTermExt.setSchdTotalRebatePreFee(adjustAmountInfo.getPostRebateValue());
				break;
			case AMC_FEE:
				clsTermExt.setSchdTotalRebateAmcFee(adjustAmountInfo.getPostRebateValue());
				break;
			default:
				throw new ProcessException("更新各余额成份返现券金额:" + RespCode.E_001.name(), BNP_ERROR + bnp);
		}
	}

	/**
	 * 更新各余额成份优惠券金额,并保存总账交易流水
	 * @param info
	 * @param txn
	 * @param order
	 * @param term
	 * @param bnp
	 * @param couponDownValue
	 */
	private void updateRepayCoupon(LoanInfo info, ClsTxn txn, ClsOrder order,ClsTerm term, String bnp, BigDecimal couponDownValue) {
		ClsLoan loan = info.getLoan();
		if(PRINCIPAL.equals(bnp)
				|| WARRANTY_FEE.equals(bnp)
				|| INTEREST.equals(bnp)
				|| EARLY_SETTLE_FEE.equals(bnp)
				|| FEE.equals(bnp)
				|| LATE_FEE.equals(bnp)
				|| COMPOUND_INTEREST.equals(bnp)
				|| AMC_FEE.equals(bnp)){
			// 更新当前余额
			term.setDueBal(term.getDueBal().subtract(couponDownValue));
			// 更新应还金额
			if(PRINCIPAL.equals(bnp) || WARRANTY_FEE.equals(bnp) || FEE.equals(bnp) || AMC_FEE.equals(bnp)){
				term.setSchdAmt(term.getSchdAmt().subtract(couponDownValue));
			}
			//更新优惠金额
			term.setCoupAmt(term.getCoupAmt().add(couponDownValue));
			// 更新应还金额
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(couponDownValue));
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(couponDownValue));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(couponDownValue));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(couponDownValue));
		}

		switch (bnp) {
		case PRINCIPAL:
			//更新当期本金
			term.setCtdPrin(term.getCtdPrin().subtract(couponDownValue));
			//更新优惠本金
			term.setCoupPrin(term.getCoupPrin().add(couponDownValue));
			//更新应还本金
			term.setSchdPrin(term.getSchdPrin().subtract(couponDownValue));
			term.setSchdTotalPrin(term.getSchdTotalPrin().subtract(couponDownValue));
			// 更新未还本金
			term.setUnpaidPrin(term.getUnpaidPrin().subtract(couponDownValue));
			break;
		case  FEE:
			//更新应还利息
			term.setSchdInt(term.getSchdInt().subtract(couponDownValue));
			term.setSchdTotalInt(term.getSchdTotalInt().subtract(couponDownValue));
			//未还利息
			term.setUnpaidInt(term.getUnpaidInt().subtract(couponDownValue));
			//更新优惠利息
			term.setCoupInt(term.getCoupInt().add(couponDownValue));
			//当期利息
			term.setCtdInt(term.getCtdInt().subtract(couponDownValue));
			break;
		case WARRANTY_FEE:
			//更新当期担保费
			term.setCtdGuaranteeFee(term.getCtdGuaranteeFee().subtract(couponDownValue));
			//更新优惠担保费
			term.setCoupGuarFee(term.getCoupGuarFee().add(couponDownValue));
			//更新应还担保费
			term.setSchdGuaranteeFee(term.getSchdGuaranteeFee().subtract(couponDownValue));
			term.setSchdTotalGuarFee(term.getSchdTotalGuarFee().subtract(couponDownValue));
			// 更新未还担保费
			term.setUnpaidGuarFee(term.getUnpaidGuarFee().subtract(couponDownValue));
			break;
		case AMC_FEE:
			//更新当期资产管理咨询费
			term.setCtdAmcFee(term.getCtdAmcFee().subtract(couponDownValue));
			//更新优惠资产管理咨询费
			term.setCoupAmcFee(term.getCoupAmcFee().add(couponDownValue));
			//更新应还资产管理咨询费
			term.setSchdAmcFee(term.getSchdAmcFee().subtract(couponDownValue));
			term.setSchdTotalAmcFee(term.getSchdTotalAmcFee().subtract(couponDownValue));
			// 更新未还资产管理咨询费
			term.setUnpaidAmcFee(term.getUnpaidAmcFee().subtract(couponDownValue));
			break;
		case INTEREST:
			//应还罚息
			term.setSchdTotalPen(term.getSchdTotalPen().subtract(couponDownValue));
			//当期罚息
			term.setCtdPen(term.getCtdPen().subtract(couponDownValue));
			/*BigDecimal penaltyAmt = term.getPenaltyAmt();
			if(Objects.isNull(penaltyAmt)){
				term.setPenaltyAmt(couponDownValue);
			}else {
				term.setPenaltyAmt(term.getCtdInt().subtract(couponDownValue));
			}*/
			//未还罚息
			term.setUnpaidPen(term.getUnpaidPen().subtract(couponDownValue));
			break;
		case LATE_FEE:
				term.setSchdTotalLateFee(term.getSchdTotalLateFee().subtract(couponDownValue));
				//当期滞纳金
				term.setCtdLateFee(term.getCtdLateFee().subtract(couponDownValue));
				//未还还滞纳金
				term.setUnpaidLateFee(term.getPaidLateFee().subtract(couponDownValue));
				break;
		case EARLY_SETTLE_FEE:
			//应还提前结清手续费
			term.setSchdTotalPreFee(term.getSchdTotalPreFee().subtract(couponDownValue));
			//未还提前结清手续费
			term.setUnpaidPreFee(term.getUnpaidPreFee().subtract(couponDownValue));
			
			break;
		case COMPOUND_INTEREST:
			//应还复利
			term.setSchdTotalComp(term.getSchdTotalComp().subtract(couponDownValue));
			//当期复利
			BigDecimal compAmt = term.getCompAmt();
			if(Objects.isNull(compAmt)){
				term.setCompAmt(couponDownValue.negate());
			}else {
				term.setCompAmt(term.getCompAmt().subtract(couponDownValue));
			}
			//未还复利
			term.setUnpaidComp(term.getUnpaidComp().subtract(couponDownValue));
			break;
		case AMOUNT:
			break;
		default:
			throw new ProcessException("更新各余额成份优惠券金额:"+RespCode.E_001.name(), BNP_ERROR +bnp);
		}
		if(PRINCIPAL.equals(bnp)
				|| WARRANTY_FEE.equals(bnp)
				|| INTEREST.equals(bnp)
				|| EARLY_SETTLE_FEE.equals(bnp)
				|| FEE.equals(bnp)
				|| LATE_FEE.equals(bnp)
				|| COMPOUND_INTEREST.equals(bnp)
				|| AMC_FEE.equals(bnp)){
			//获取表内外标识
			BalSheet balSheet = acctingManager.getBalSheet(term, info.getProcessDate(), false);
			// 生成会计
			txnManager.saveTxnGl(order, info.getLoan(), term, txn,bnp, couponDownValue, balSheet, info.getProcessDate());
		}
	}


	/**
	 * 更新各余额成份优惠券金额,并保存总账交易流水
	 * 1. 优惠金额调增
	 * 2. 应还金额调减
	 * 3. 未还金额调减
	 *
	 * @param term
	 * @param bnp
	 * @param couponDownValue
	 */
	private void updateRepayCoupon(ClsTermExt term, String bnp, BigDecimal couponDownValue) {
		Integer value = MathUtil.intValue(couponDownValue);
		switch (bnp) {
			case WARRANTY_FEE_IN:
				//更新优惠担保费
				term.setCoupGuarFeeIn(MathUtil.add(term.getCoupGuarFeeIn(), value));
				//更新应还担保费
				term.setSchdGuaranteeFeeIn(MathUtil.subtract(term.getSchdGuaranteeFeeIn(), value));
				term.setSchdTotalGuarFeeIn(MathUtil.subtract(term.getSchdTotalGuarFeeIn(), value));
				// 更新未还担保费
				term.setUnpaidGuarFeeIn(MathUtil.subtract(term.getUnpaidGuarFeeIn(), value));
				break;
			case WARRANTY_FEE_OUT:
				//更新优惠担保费
				term.setCoupGuarFeeOut(MathUtil.add(term.getCoupGuarFeeOut(), value));
				//更新应还担保费
				term.setSchdGuaranteeFeeOut(MathUtil.subtract(term.getSchdGuaranteeFeeOut(), value));
				term.setSchdTotalGuarFeeOut(MathUtil.subtract(term.getSchdTotalGuarFeeOut(), value));
				// 更新未还担保费
				term.setUnpaidGuarFeeOut(MathUtil.subtract(term.getUnpaidGuarFeeOut(), value));
				break;
			default:
				throw new ProcessException("更新各余额成份优惠券金额:" + RespCode.E_001.name(), BNP_ERROR + bnp);
		}
	}

	/**
	 *	更新各余额成分实际还款入账金额，并保存总账交易流水
	 * @param term
	 * @param repayValue
	 */
	private void updateRepayValueBal(LoanInfo info, ClsTxn txn, ClsOrder order,ClsTerm term,String bnp,BigDecimal repayValue){
		ClsLoan loan = info.getLoan();
		if (PRINCIPAL.equals(bnp) || WARRANTY_FEE.equals(bnp) || INTEREST.equals(bnp) || EARLY_SETTLE_FEE.equals(bnp)
				|| FEE.equals(bnp) || LATE_FEE.equals(bnp) || COMPOUND_INTEREST.equals(bnp) || AMC_FEE.equals(bnp)) {
			// 更新当前余额
			term.setDueBal(term.getDueBal().subtract(repayValue));
			// 更新已还金额
			term.setPaidAmt(term.getPaidAmt().add(repayValue));
			
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(repayValue));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(repayValue));
		}

		switch (bnp) {
			case PRINCIPAL:
				//更新已还本金
				term.setPaidPrin(term.getPaidPrin().add(repayValue));
				//更新当期本金
				term.setCtdPrin(term.getCtdPrin().subtract(repayValue));
//				term.setSchdTotalPrin(term.getSchdTotalPrin().subtract(repayValue));
				//更新未还本金
				term.setUnpaidPrin(term.getUnpaidPrin().subtract(repayValue));
				break;
			case  FEE:
				//未还利息
				term.setUnpaidInt(term.getUnpaidInt().subtract(repayValue));
				//当前利息
				term.setCtdInt(term.getCtdInt().subtract(repayValue));
//				term.setSchdTotalInt(term.getSchdTotalInt().subtract(repayValue));
				//已还利息
				term.setPaidInt(term.getPaidInt().add(repayValue));
				break;
			case WARRANTY_FEE:
				//当期担保费
				term.setCtdGuaranteeFee(term.getCtdGuaranteeFee().subtract(repayValue));
//				term.setSchdTotalGuarFee(term.getSchdTotalGuarFee().subtract(repayValue));
				//更新已还担保费
				term.setPaidGuaranteeFee(term.getPaidGuaranteeFee().add(repayValue));
				//更新未还担保费
				term.setUnpaidGuarFee(term.getUnpaidGuarFee().subtract(repayValue));
				break;
			case AMC_FEE:
				//当期资产管理咨询费
				term.setCtdAmcFee(term.getCtdAmcFee().subtract(repayValue));
				//更新已还资产管理咨询费
				term.setPaidAmcFee(term.getPaidAmcFee().add(repayValue));
				//更新未还资产管理咨询费
				term.setUnpaidAmcFee(term.getUnpaidAmcFee().subtract(repayValue));
				break;
			case LATE_FEE:
				//当期滞纳金
				term.setCtdLateFee(term.getCtdLateFee().subtract(repayValue));
//				term.setSchdTotalLateFee(term.getSchdTotalLateFee().subtract(repayValue));
				//已还滞纳金
				term.setPaidLateFee(term.getPaidLateFee().add(repayValue));
				//未还滞纳金
				term.setUnpaidLateFee(term.getUnpaidLateFee().subtract(repayValue));
				break;
			case INTEREST:
				//当期罚息
				term.setCtdPen(term.getCtdPen().subtract(repayValue));
//				term.setSchdTotalPen(term.getSchdTotalPen().subtract(repayValue));
				//已还罚息
				term.setPaidPen(term.getPaidPen().add(repayValue));
				//未还罚息
				term.setUnpaidPen(term.getUnpaidPen().subtract(repayValue));
				break;
			case EARLY_SETTLE_FEE:
				//已还提前结清手续费
				BigDecimal paidPreFee = term.getPaidPreFee();
				if(!Objects.isNull(paidPreFee)){
					term.setPaidPreFee(term.getPaidPreFee().add(repayValue));
				}else {
					term.setPaidPreFee(repayValue);
				}
//				term.setSchdTotalPreFee(term.getSchdTotalPreFee().subtract(repayValue));
				//未还提前结清手续费
				term.setUnpaidPreFee(term.getUnpaidPreFee().subtract(repayValue));
				
				break;
			case COMPOUND_INTEREST:
				//当期复利
				BigDecimal compAmt = term.getCompAmt();
				if(!Objects.isNull(compAmt)){
					term.setCompAmt(term.getCompAmt().subtract(repayValue));
				}else{
					term.setCompAmt(repayValue.negate());
				}
//				term.setSchdTotalPen(term.getSchdTotalPen().subtract(repayValue));
				//已还复利
				term.setPaidComp(term.getPaidComp().add(repayValue));
				//未还复利
				term.setUnpaidComp(term.getUnpaidComp().subtract(repayValue));
				break;
			case AMOUNT:
				break;
			default:
				throw new ProcessException("还款入账:"+RespCode.E_001.name(), BNP_ERROR +bnp);
		}
		if(PRINCIPAL.equals(bnp)
				|| WARRANTY_FEE.equals(bnp)
				|| INTEREST.equals(bnp)
				|| EARLY_SETTLE_FEE.equals(bnp)
				|| FEE.equals(bnp)
				|| LATE_FEE.equals(bnp)
				|| COMPOUND_INTEREST.equals(bnp)
				|| AMC_FEE.equals(bnp)){
			//获取表内外标识
			BalSheet balSheet = acctingManager.getBalSheet(term, info.getProcessDate(), false);
			// 生成会计
			txnManager.saveTxnGl(order, info.getLoan(), term, txn,bnp, repayValue, balSheet, info.getProcessDate());
		}
	}


	/**
	 * 更新各余额成分实际还款入账金额，并保存总账交易流水
	 * 1. 已还金额调增
	 * 2. 未还金额调增
	 *
	 * @param term
	 * @param repayValue
	 */
	private void updateRepayValueBal(ClsTermExt term, String bnp, BigDecimal repayValue) {
		Integer value = MathUtil.intValue(repayValue);
		switch (bnp) {
			case WARRANTY_FEE_IN:
				//更新已还担保费
				term.setPaidGuaranteeFeeIn(MathUtil.add(term.getPaidGuaranteeFeeIn(), value));
				//更新未还担保费
				term.setUnpaidGuarFeeIn(MathUtil.subtract(term.getUnpaidGuarFeeIn(), value));
				break;
			case WARRANTY_FEE_OUT:
				//更新已还担保费
				term.setPaidGuaranteeFeeOut(MathUtil.add(term.getPaidGuaranteeFeeOut(), value));
				//更新未还担保费
				term.setUnpaidGuarFeeOut(MathUtil.subtract(term.getUnpaidGuarFeeOut(), value));
				break;
			default:
				throw new ProcessException("还款入账:" + RespCode.E_001.name(), BNP_ERROR + bnp);
		}
	}
/**
 * 更新余额成分调整金额
 * @param info
 * @param txn
 * @param order
 * @param term
 * @param bnp
 * @param reduceValue
 */
	private void updateReduceValue(LoanInfo info, ClsTxn txn, ClsOrder order,ClsTerm term,String bnp,BigDecimal reduceValue){
		ClsLoan loan = info.getLoan();
		if(PRINCIPAL.equals(bnp)
				|| WARRANTY_FEE.equals(bnp)
				|| INTEREST.equals(bnp)
				|| EARLY_SETTLE_FEE.equals(bnp)
				|| FEE.equals(bnp)
		        || LATE_FEE.equals(bnp)
				|| COMPOUND_INTEREST.equals(bnp)
				|| AMC_FEE.equals(bnp)){
			//更新当前余额
			term.setDueBal(term.getDueBal().subtract(reduceValue));
			//更新调整金额
			BigDecimal adjAmt = term.getAdjAmt();
			if(Objects.isNull(adjAmt)){
				term.setAdjAmt(reduceValue);
			}else {
				term.setAdjAmt(adjAmt.add(reduceValue));
			}
			if(PRINCIPAL.equals(bnp) || WARRANTY_FEE.equals(bnp) || FEE.equals(bnp) || AMC_FEE.equals(bnp)){
				term.setSchdAmt(term.getSchdAmt().subtract(reduceValue));
			}
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(reduceValue));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(reduceValue));
			
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(reduceValue));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(reduceValue));
		}
		switch (bnp) {
			case PRINCIPAL:
				//更新应还本金
				term.setSchdPrin(term.getSchdPrin().subtract(reduceValue));
				//更新数和应还本金
				term.setSchdTotalPrin(term.getSchdTotalPrin().subtract(reduceValue));
				term.setCtdPrin(term.getCtdPrin().subtract(reduceValue));
				//更新未还本金
				term.setUnpaidPrin(term.getUnpaidPrin().subtract(reduceValue));
				//更新调整本金
				BigDecimal adjPrin = term.getAdjPrin();
				if(Objects.isNull(adjPrin)){
					term.setAdjPrin(adjPrin);
				}else{
					term.setAdjPrin(adjPrin.add(reduceValue));
				}
				break;
			case WARRANTY_FEE:
				//应还担保费
				term.setSchdGuaranteeFee(term.getSchdGuaranteeFee().subtract(reduceValue));
				term.setSchdTotalGuarFee(term.getSchdTotalGuarFee().subtract(reduceValue));
				//更新当前担保费
				term.setCtdGuaranteeFee(term.getCtdGuaranteeFee().subtract(reduceValue));
				//更新未还担保费
				term.setUnpaidGuarFee(term.getUnpaidGuarFee().subtract(reduceValue));
				//更新调整担保费
				BigDecimal adjGuarFee = term.getAdjGuarFee();
				if(Objects.isNull(adjGuarFee)){
					term.setAdjGuarFee(adjGuarFee);
				}else{
					term.setAdjGuarFee(adjGuarFee.add(reduceValue));
				}
				break;
			case AMC_FEE:
				//应还资产管理咨询费
				term.setSchdAmcFee(term.getSchdAmcFee().subtract(reduceValue));
				term.setSchdTotalAmcFee(term.getSchdTotalAmcFee().subtract(reduceValue));
				//更新当前资产管理咨询费
				term.setCtdAmcFee(term.getCtdAmcFee().subtract(reduceValue));
				//更新未还资产管理咨询费
				term.setUnpaidAmcFee(term.getUnpaidAmcFee().subtract(reduceValue));
				//更新调整资产管理咨询费
				BigDecimal adjAmcFee = term.getAdjAmcFee();
				if(Objects.isNull(adjAmcFee)){
					term.setAdjAmcFee(adjAmcFee);
				}else{
					term.setAdjAmcFee(adjAmcFee.add(reduceValue));
				}
				break;
			case INTEREST:
				//应还罚息
				term.setSchdTotalPen(term.getSchdTotalPen().subtract(reduceValue));
				//当期罚息
				term.setCtdPen(term.getCtdPen().subtract(reduceValue));
			/*	//当期罚息
				BigDecimal penaltyAmt = term.getPenaltyAmt();
				if(Objects.isNull(penaltyAmt)){
					term.setPenaltyAmt(reduceValue);
				}else {
					term.setPenaltyAmt(term.getCtdInt().subtract(reduceValue));
				}*/
				//未还罚息
				term.setUnpaidPen(term.getUnpaidPen().subtract(reduceValue));
				//更新调整罚息
				BigDecimal adjPen = term.getAdjPen();
				if(Objects.isNull(adjPen)){
					term.setAdjPen(adjPen);
				}else{
					term.setAdjPen(adjPen.add(reduceValue));
				}
				break;
			case  FEE:
				//应还利息
				term.setSchdInt(term.getSchdInt().subtract(reduceValue));
				term.setSchdTotalInt(term.getSchdTotalInt().subtract(reduceValue));
				//当前利息
				term.setCtdInt(term.getCtdInt().subtract(reduceValue));
				//未还利息
				term.setUnpaidInt(term.getUnpaidInt().subtract(reduceValue));
				//更新调整利息
				BigDecimal adjInt = term.getAdjInt();
				if(Objects.isNull(adjInt)){
					term.setAdjInt(adjInt);
				}else{
					term.setAdjInt(adjInt.add(reduceValue));
				}
				break;
			case LATE_FEE:
				term.setSchdTotalLateFee(term.getSchdTotalLateFee().subtract(reduceValue));
				//当期滞纳金
				term.setCtdLateFee(term.getCtdLateFee().subtract(reduceValue));
				//未还还滞纳金
				term.setUnpaidLateFee(term.getPaidLateFee().subtract(reduceValue));
				//更新调整滞纳金
				BigDecimal adjLateFee = term.getAdjLateFee();
				if(Objects.isNull(adjLateFee)){
					term.setAdjLateFee(adjLateFee);
				}else{
					term.setAdjLateFee(adjLateFee.add(reduceValue));
				}
				break;
			case EARLY_SETTLE_FEE:
				//应还提前结清手续费
				term.setSchdTotalPreFee(term.getSchdTotalPreFee().subtract(reduceValue));
				//未还提前结清手续费
				term.setUnpaidPreFee(term.getUnpaidPreFee().subtract(reduceValue));
				//调减提前结清手续费
				BigDecimal adjPreFee = term.getAdjPreFee();
				if(Objects.isNull(adjPreFee)){
					term.setAdjPreFee(adjPreFee);
				}else{
					term.setAdjPreFee(adjPreFee.add(reduceValue));
				}
				term.setOrigSchdPreFee(term.getUnpaidPreFee().add(term.getPaidPreFee()).add(term.getAdjPreFee()));
				break;
			case COMPOUND_INTEREST:
				//应还复利
				term.setSchdTotalComp(term.getSchdTotalComp().subtract(reduceValue));
				//当期复利
				BigDecimal compAmt = term.getCompAmt();
				if(!Objects.isNull(compAmt)){
					term.setCompAmt(term.getCompAmt().subtract(reduceValue));
				}else{
					term.setCompAmt(reduceValue.negate());
				}
				//未还复利
				term.setUnpaidComp(term.getUnpaidComp().subtract(reduceValue));
				//更新调减复利
				BigDecimal adjComp = term.getAdjComp();
				if(Objects.isNull(adjComp)){
					term.setAdjComp(adjComp);
				}else{
					term.setAdjComp(adjComp.add(reduceValue));
				}
				break;
			case AMOUNT:
				break;
			default:
				throw new ProcessException(RespCode.E_001.name(), BNP_ERROR +bnp);
		}
		if(PRINCIPAL.equals(bnp)
				|| WARRANTY_FEE.equals(bnp)
				|| INTEREST.equals(bnp)
				|| EARLY_SETTLE_FEE.equals(bnp)
				|| FEE.equals(bnp)
				|| LATE_FEE.equals(bnp)
				|| COMPOUND_INTEREST.equals(bnp)
				|| AMC_FEE.equals(bnp)){
			BalSheet balSheet = acctingManager.getBalSheet(term, info.getProcessDate(), false);
			// 生成会计
			txnManager.saveTxnGl(order, info.getLoan(), term, txn,bnp, reduceValue, balSheet, info.getProcessDate());
		}
	}

	/**
	 * 更新余额子成分调整金额
	 * 1. 调增金额增加
	 * 2. 应还金额调减
	 * 3. 未还金额调减
	 *
	 * @param term
	 * @param bnp
	 * @param reduceValue
	 */
	private void updateReduceValue(ClsTermExt term, String bnp, BigDecimal reduceValue) {
		Integer value = MathUtil.intValue(reduceValue);
		switch (bnp) {
			case WARRANTY_FEE_IN:
				//应还担保费
				term.setSchdGuaranteeFeeIn(MathUtil.subtract(term.getSchdGuaranteeFeeIn(), value));
				term.setSchdTotalGuarFeeIn(MathUtil.subtract(term.getSchdTotalGuarFeeIn(), value));
				//更新未还担保费
				term.setUnpaidGuarFeeIn(MathUtil.subtract(term.getUnpaidGuarFeeIn(), value));
				//更新调整担保费
				term.setAdjGuarFeeIn(MathUtil.add(term.getAdjGuarFeeIn(), value));
				break;
			case WARRANTY_FEE_OUT:
				//应还担保费
				term.setSchdGuaranteeFeeOut(MathUtil.subtract(term.getSchdGuaranteeFeeOut(), value));
				term.setSchdTotalGuarFeeOut(MathUtil.subtract(term.getSchdTotalGuarFeeOut(), value));
				//更新未还担保费
				term.setUnpaidGuarFeeOut(MathUtil.subtract(term.getUnpaidGuarFeeOut(), value));
				//更新调整担保费
				term.setAdjGuarFeeOut(MathUtil.add(term.getAdjGuarFeeOut(), value));
				break;
			default:
				throw new ProcessException(RespCode.E_001.name(), BNP_ERROR + bnp);
		}
	}
	/**
	 * 内部方法 设定bnp值，同时记录发生额
	 * @param loan
	 * @param term
	 * @param termFeeMap
	 * @param bnp
	 * @param postAmt 发生额 带正负
	 * @param bnpBal 余额
	 */
	private void doSetDueBnpBal(ClsLoan loan, ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnp, BigDecimal postAmt, BigDecimal bnpBal){
		switch (bnp) {
		case CTD_PRINCIPAL:			term.setCtdPrin(bnpBal);		break;
		case PAST_PRINCIPAL:		term.setPastPrin(bnpBal);		break;
		case CTD_INTEREST:			term.setCtdInt(bnpBal);			break;
		case CTD_INTEREST_DELAY:	term.setCtdIntDelay(bnpBal);	break;
		case CTD_PENALTY:			term.setCtdPen(bnpBal);			break;
		case CTD_PENALTY_PURPOSE:	term.setCtdPenPurpose(bnpBal);	break;
		case CTD_COMPOUND:			term.setCtdComp(bnpBal);		break;
		case CTD_MULCT_FEE:			term.setCtdMulctFee(bnpBal);	break;
		case CTD_LATE_FEE:			term.setCtdLateFee(bnpBal);		break;
		case CTD_TXN_FEE:			term.setCtdTxnFee(bnpBal);		break;
		case CTD_LOAN_SERV_FEE:		term.setCtdLoanServFee(bnpBal);	break;
		case CTD_TERM_SERV_FEE:		term.setCtdTermServFee(bnpBal);	break;
		case CTD_GUARANTEE_FEE:		term.setCtdGuaranteeFee(bnpBal);	break;
		case CTD_AMC_FEE:		    term.setCtdAmcFee(bnpBal);	    break;
		default:
			String termFeeKey = termManager.getTermFeeKey(term.getTermNo(), bnp);
			if(termFeeMap.containsKey(termFeeKey)){
				termFeeMap.get(termFeeKey).setCtdFeeAmt(bnpBal);
				
				// 更新term上CtdFee
				term.setCtdTermFee(term.getCtdTermFee().add(postAmt));
				break;
			}else{
				throw new ProcessException(RespCode.E_001.name(), BNP_ERROR +bnp);
			}
		}
		
		// 更新termBal
		term.setDueBal(term.getDueBal().add(postAmt));
	}
	/**
	 * 内部方法 设定bnp值，同时记录未还金额
	 * @param term
	 * @param bnp
	 */
	public void doSetUnpaidBal(ClsLoan loan, ClsTerm term, String bnp){
		switch (bnp) {
		case PAST_PRINCIPAL:
			term.setUnpaidPrin(term.getUnpaidPrin().add(term.getPastPrin()));
			term.setUnpaidAmt(term.getUnpaidAmt().add(term.getPastPrin()));
			
			loan.setUnpaidAmt(loan.getUnpaidAmt().add(term.getPastPrin()));
			break;
		case CTD_PRINCIPAL:
			term.setUnpaidPrin(term.getCtdPrin());
			term.setUnpaidAmt(term.getUnpaidAmt().add(term.getCtdPrin()));
			
			loan.setUnpaidAmt(loan.getUnpaidAmt().add(term.getCtdPrin()));
			break;		
		case CTD_INTEREST:
			term.setUnpaidInt(term.getCtdInt());
			term.setUnpaidAmt(term.getUnpaidAmt().add(term.getCtdInt()));
			
			loan.setUnpaidAmt(loan.getUnpaidAmt().add(term.getCtdInt()));
			break;
		case CTD_PENALTY:
			term.setUnpaidPen(term.getCtdPen());
			term.setUnpaidAmt(term.getUnpaidAmt().add(term.getCtdPen()));
			
			loan.setUnpaidAmt(loan.getUnpaidAmt().add(term.getCtdPen()));
			break;
		case CTD_COMPOUND:
			term.setUnpaidComp(term.getCtdComp());
			term.setUnpaidAmt(term.getUnpaidAmt().add(term.getCtdComp()));
			
			loan.setUnpaidAmt(loan.getUnpaidAmt().add(term.getCtdComp()));
			break;
		case CTD_LATE_FEE:
			term.setUnpaidLateFee(term.getCtdLateFee());
			term.setUnpaidAmt(term.getUnpaidAmt().add(term.getCtdLateFee()));
			
			loan.setUnpaidAmt(loan.getUnpaidAmt().add(term.getCtdLateFee()));
			break;
		case CTD_GUARANTEE_FEE:
			term.setUnpaidGuarFee(term.getCtdGuaranteeFee());
			term.setUnpaidAmt(term.getUnpaidAmt().add(term.getCtdGuaranteeFee()));
			
			loan.setUnpaidAmt(loan.getUnpaidAmt().add(term.getCtdGuaranteeFee()));
			break;
		case CTD_AMC_FEE:
			term.setUnpaidAmcFee(term.getCtdAmcFee());
			term.setUnpaidAmt(term.getUnpaidAmt().add(term.getCtdAmcFee()));

			loan.setUnpaidAmt(loan.getUnpaidAmt().add(term.getCtdAmcFee()));
			break;
		default:
			break;
		}
	}

	/**
	 * 获取期供各余额成份金额
	 * 
	 * @param term
	 * @param termFeeMap
	 * @param bnp
	 * @return
	 */
	public BigDecimal getDueBnpBal(ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnp) {
		switch (bnp) {
		case CTD_PRINCIPAL:			return term.getCtdPrin();
		case PAST_PRINCIPAL:		return term.getPastPrin();
		case CTD_INTEREST:			return term.getCtdInt();
		case CTD_INTEREST_DELAY:	return term.getCtdIntDelay();
		case CTD_PENALTY:			return term.getCtdPen();
		case CTD_PENALTY_PURPOSE:	return term.getCtdPenPurpose();
		case CTD_COMPOUND:			return term.getCtdComp();
		case CTD_MULCT_FEE:			return term.getCtdMulctFee();
		case CTD_LATE_FEE:			return term.getCtdLateFee();
		case CTD_TXN_FEE:			return term.getCtdTxnFee();
		case CTD_LOAN_SERV_FEE:		return term.getCtdLoanServFee();
		case CTD_TERM_SERV_FEE:		return term.getCtdTermServFee();
		case CTD_GUARANTEE_FEE:		return term.getCtdGuaranteeFee();
		case ADV_SETTLE_FEE:		return term.getUnpaidPreFee();
		case CTD_AMC_FEE:		    return term.getCtdAmcFee();
		default:
			String termFeeKey = termManager.getTermFeeKey(term.getTermNo(), bnp);
			if(!Objects.isNull(termFeeMap) && termFeeMap.containsKey(termFeeKey)){
				return termFeeMap.get(termFeeKey).getCtdFeeAmt();
			}else{
				logger.warn("获取bnp[{}]的金额失败，未知的bnp类型，返回0金额", bnp);
				return BigDecimal.ZERO;
			}
		}
	}
	
	
	/**
	 * 获取期供未结转各余额成份金额
	 * 
	 * @param term
	 * @param termFeeMap
	 * @param bnp
	 * @return
	 */
	public BigDecimal getDueSchdBnpBal(ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnp) {
		switch (bnp) {
		case CTD_PRINCIPAL:			return term.getSchdPrin();
		case CTD_INTEREST:			return term.getSchdInt();
		case CTD_GUARANTEE_FEE:		return term.getSchdGuaranteeFee();
		case CTD_AMC_FEE:		    return term.getSchdAmcFee();
		default:
			String termFeeKey = termManager.getTermFeeKey(term.getTermNo(), bnp);
			if(termFeeMap.containsKey(termFeeKey)){
				return termFeeMap.get(termFeeKey).getCtdFeeAmt();
			}else{
				logger.warn("获取bnp[{}]的金额失败，未知的bnp类型，返回0金额", bnp);
				return BigDecimal.ZERO;
			}
		}
	}
	
	/**
	 * 获取bnp余额(考虑宽限日)
	 * 
	 * @param term
	 * @param termFeeMap
	 * @param bnp
	 * @param isBatch
	 * @param processDate
	 * @return
	 */
	public BigDecimal getDueBnpBalWithAcru(ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnp, boolean isBatch, Date processDate){
		switch (bnp) {
		case CTD_INTEREST:
			return Calculator.calcGraceAmt(isBatch, term.getGraceDate(), processDate, term.getCtdInt(), term.getAcruInt());
		case CTD_INTEREST_DELAY:
			return Calculator.calcGraceAmt(isBatch, term.getGraceDate(), processDate, term.getCtdIntDelay(), term.getAcruIntDelay());
		case CTD_PENALTY:
			return Calculator.calcGraceAmt(isBatch, term.getGraceDate(), processDate, term.getCtdPen(), term.getAcruPen());
		case CTD_PENALTY_PURPOSE:
			return Calculator.calcGraceAmt(isBatch, term.getGraceDate(), processDate, term.getCtdPenPurpose(), term.getAcruPenPurpose());
		case CTD_COMPOUND:
			return Calculator.calcGraceAmt(isBatch, term.getGraceDate(), processDate, term.getCtdComp(), term.getAcruComp());
		default:
			return this.getDueBnpBal(term, termFeeMap, bnp);
		}
	}
	
	/**
	 * 按余额成分组获取余额
	 * 
	 * @param term
	 * @param termFeeMap
	 * @param bnpType
	 * @return
	 */
	public BigDecimal getDueBnpTypeBalWithAcru(ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnpType, boolean isBatch, Date processDate){
		switch (bnpType) {
		case PRINCIPAL:
			return getDueBnpBalWithAcru(term, termFeeMap, CTD_PRINCIPAL, isBatch, processDate)
					.add(getDueBnpBalWithAcru(term, termFeeMap, PAST_PRINCIPAL, isBatch, processDate));
		case INTEREST:
			return getDueBnpBalWithAcru(term, termFeeMap, CTD_INTEREST, isBatch, processDate)
					.add(getDueBnpBalWithAcru(term, termFeeMap, CTD_INTEREST_DELAY, isBatch, processDate));
		case PENALTY:
			return getDueBnpBalWithAcru(term, termFeeMap, CTD_PENALTY, isBatch, processDate)
					.add(getDueBnpBalWithAcru(term, termFeeMap, CTD_PENALTY_PURPOSE, isBatch, processDate));
		case COMPOUND:
			return getDueBnpBalWithAcru(term, termFeeMap, CTD_COMPOUND, isBatch, processDate);
		case MULCT_FEE:
			return getDueBnpBalWithAcru(term, termFeeMap, CTD_MULCT_FEE, isBatch, processDate);
		case LATE_FEE:
			return getDueBnpBalWithAcru(term, termFeeMap, CTD_LATE_FEE, isBatch, processDate);
		case TXN_FEE:
			return getDueBnpBalWithAcru(term, termFeeMap, CTD_TXN_FEE, isBatch, processDate);
		case LOAN_SERV_FEE:
			return getDueBnpBalWithAcru(term, termFeeMap, CTD_LOAN_SERV_FEE, isBatch, processDate);
		case TERM_SERV_FEE:
			return getDueBnpBalWithAcru(term, termFeeMap, CTD_TERM_SERV_FEE, isBatch, processDate);
		case GUARANTEE_FEE:
			return getDueBnpBalWithAcru(term, termFeeMap, CTD_GUARANTEE_FEE, isBatch, processDate);
		case ADV_SETTLE_FEE:
			return getDueBnpBalWithAcru(term, termFeeMap, ADV_SETTLE_FEE, isBatch, processDate);
		case AMC_FEE:
			return getDueBnpBalWithAcru(term, termFeeMap, CTD_AMC_FEE, isBatch, processDate);
		default:
			return this.getDueBnpBal(term, termFeeMap, bnpType);
		}
	}
	
	/**
	 * 根据BnpGroup获取
	 * @param term
	 * @param termFeeMap
	 * @param bnpType
	 * @return
	 */
	public BigDecimal getDueBnpGroupBalWithAcru(ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnpType) {
		switch (bnpType) {
		case PRINCIPAL:
			return getDueBnpBal(term, termFeeMap, CTD_PRINCIPAL)
					.add(getDueBnpBal(term, termFeeMap, PAST_PRINCIPAL));
		case INTEREST:
			return getDueBnpBal(term, termFeeMap, CTD_INTEREST)
					.add(getDueBnpBal(term, termFeeMap, CTD_INTEREST_DELAY))
					.add(getAcruBnpBal(term, ACRU_INT))
					.add(getAcruBnpBal(term, ACRU_INT_DELAY))
					;
		case PENALTY:
			return getDueBnpBal(term, termFeeMap, CTD_PENALTY)
					.add(getDueBnpBal(term, termFeeMap, CTD_PENALTY_PURPOSE))
					.add(getAcruBnpBal(term, ACRU_PEN))
					.add(getAcruBnpBal(term, ACRU_PEN_PURPOSE))
					;
		case COMPOUND:
			return getDueBnpBal(term, termFeeMap, CTD_COMPOUND)
					.add(getAcruBnpBal(term, ACRU_COMP))
					;
		case MULCT_FEE:
			return getDueBnpBal(term, termFeeMap, CTD_MULCT_FEE);
		case LATE_FEE:
			return getDueBnpBal(term, termFeeMap, CTD_LATE_FEE);
		case TXN_FEE:
			return getDueBnpBal(term, termFeeMap, CTD_TXN_FEE);
		case LOAN_SERV_FEE:
			return getDueBnpBal(term, termFeeMap, CTD_LOAN_SERV_FEE);
		case TERM_SERV_FEE:
			return getDueBnpBal(term, termFeeMap, CTD_TERM_SERV_FEE);
		case GUARANTEE_FEE:
			return getDueBnpBal(term, termFeeMap, CTD_GUARANTEE_FEE);
		case AMC_FEE:
			return getDueBnpBal(term, termFeeMap, CTD_AMC_FEE);
		default:
			return this.getDueBnpBal(term, termFeeMap, bnpType);
		}
	}
	
	/**
	 * 根据BnpType获取
	 * @param term
	 * @param termFeeMap
	 * @param bnpType
	 * @return
	 */
	public BigDecimal getDueBnpTypeBalWithAcru(ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnpType) {
		switch (bnpType) {
		case PRINCIPAL:
			return getDueBnpBal(term, termFeeMap, CTD_PRINCIPAL)
					.add(getDueBnpBal(term, termFeeMap, PAST_PRINCIPAL));
		case INTEREST:
			return getDueBnpBal(term, termFeeMap, CTD_INTEREST)
					.add(getAcruBnpBal(term, ACRU_INT));
		case INTEREST_DELAY:
			return getDueBnpBal(term, termFeeMap, CTD_INTEREST_DELAY)
					.add(getAcruBnpBal(term, ACRU_INT_DELAY));
		case PENALTY:
			return getDueBnpBal(term, termFeeMap, CTD_PENALTY)
					.add(getAcruBnpBal(term, ACRU_PEN));
		case PENALTY_PURPOSE:
			return getDueBnpBal(term, termFeeMap, CTD_PENALTY_PURPOSE)
					.add(getAcruBnpBal(term, ACRU_PEN_PURPOSE));
		case COMPOUND:
			return getDueBnpBal(term, termFeeMap, CTD_COMPOUND)
					.add(getAcruBnpBal(term, ACRU_COMP));
		case MULCT_FEE:
			return getDueBnpBal(term, termFeeMap, CTD_MULCT_FEE);
		case LATE_FEE:
			return getDueBnpBal(term, termFeeMap, CTD_LATE_FEE);
		case TXN_FEE:
			return getDueBnpBal(term, termFeeMap, CTD_TXN_FEE);
		case LOAN_SERV_FEE:
			return getDueBnpBal(term, termFeeMap, CTD_LOAN_SERV_FEE);
		case TERM_SERV_FEE:
			return getDueBnpBal(term, termFeeMap, CTD_TERM_SERV_FEE);
		case GUARANTEE_FEE:
			return getDueBnpBal(term, termFeeMap, CTD_GUARANTEE_FEE);
		case AMC_FEE:
			return getDueBnpBal(term, termFeeMap, CTD_AMC_FEE);
		default:
			return this.getDueBnpBal(term, termFeeMap, bnpType);
		}
	}
	
	
	/**
	 * 赋值期供各累计余额成份
	 * @param term
	 * @param bnp
	 * @param bnpBal
	 */
	public void setAcruBnpBal(ClsTerm term, String bnp, BigDecimal bnpBal) {
		switch (bnp){
		case ACRU_INT:				term.setAcruInt(bnpBal);			return;
		case ACRU_INT_DELAY: 		term.setAcruIntDelay(bnpBal);		return;
		case ACRU_PEN: 				term.setAcruPen(bnpBal);			return;
		case ACRU_PEN_PURPOSE:		term.setAcruPenPurpose(bnpBal);		return;
		case ACRU_COMP:				term.setAcruComp(bnpBal);			return;
		default: 
			throw new ProcessException(RespCode.E_001.name(), BNP_ERROR +bnp);
		}
	}
	
	/**
	 * 获取期供各累计余额成份金额
	 * @param term
	 * @param bnp
	 * @return
	 */
	public BigDecimal getAcruBnpBal(ClsTerm term, String bnp) {
		switch (bnp){
		case ACRU_INT:				return term.getAcruInt();
		case ACRU_INT_DELAY:		return term.getAcruIntDelay();
		case ACRU_PEN:				return term.getAcruPen();
		case ACRU_PEN_PURPOSE:		return term.getAcruPenPurpose();
		case ACRU_COMP:				return term.getAcruComp();
		default: 
			throw new ProcessException(RespCode.E_001.name(), BNP_ERROR +bnp);
		}
	}
	
	
	/**
	 * 赋值期供各在途余额成份
	 * @param term
	 * @param bnp
	 * @param bnpBal
	 */
	public void setTransitBnpBal(ClsTerm term, String bnp, BigDecimal bnpBal) {
		switch (bnp){
		case TRANSIT_INT:					term.setTransitInt(bnpBal);				return;
		case TRANSIT_INT_DELAY: 			term.setTransitIntDelay(bnpBal);		return;
		case TRANSIT_PEN: 				term.setTransitPen(bnpBal);				return;
		case TRANSIT_PEN_PURPOSE:		term.setTransitPenPurpose(bnpBal);		return;
		case TRANSIT_COMP:				term.setTransitComp(bnpBal);			return;
		case TRANSIT_MULCT_FEE:			term.setTransitMulctFee(bnpBal);		return;
		case TRANSIT_LATE_FEE:			term.setTransitLateFee(bnpBal);			return;
		default: 
			throw new ProcessException(RespCode.E_001.name(), BNP_ERROR +bnp);
		}
	}
	
	/**
	 * 获取期供各在途余额成份金额
	 * @param term
	 * @param bnpType
	 * @return
	 */
	public BigDecimal getTransitBnpBal(ClsTerm term, String bnpType) {
		switch (bnpType){
		case TRANSIT_INT:				return term.getTransitInt();
		case TRANSIT_INT_DELAY:			return term.getTransitIntDelay();
		case TRANSIT_PEN:				return term.getTransitPen();
		case TRANSIT_PEN_PURPOSE:		return term.getTransitPenPurpose();
		case TRANSIT_COMP:				return term.getTransitComp();
		case TRANSIT_MULCT_FEE:			return term.getTransitMulctFee();
		case TRANSIT_LATE_FEE:			return term.getTransitLateFee();
		default: 
			throw new ProcessException(RespCode.E_001.name(), BNP_ERROR +bnpType);
		}
	}
	
	/**
	 * 获取期供各在途余额成份金额
	 * @param term
	 * @param bnpGroup
	 * @return
	 */
	public BigDecimal getTransitBnpGroupBal(ClsTerm term, String bnpGroup) {
		switch (bnpGroup){
		case INTEREST:				return term.getTransitInt().add(term.getTransitIntDelay());
		case PENALTY:				return term.getTransitPen().add(term.getTransitPenPurpose());
		case COMPOUND:				return term.getTransitComp();
		case MULCT_FEE:			return term.getTransitMulctFee();
		case LATE_FEE:				return term.getTransitLateFee();
		
		default: 
			throw new ProcessException(RespCode.E_001.name(), BNP_ERROR +bnpGroup);
		}
	}
	
	/**
	 * 获取期供各在途余额成份金额
	 * @param term
	 * @param bnpType
	 * @return
	 */
	public BigDecimal getTransitBnpTypeBals(ClsTerm term, String bnpType) {
		switch (bnpType){
		case INTEREST:				return term.getTransitInt();
		case INTEREST_DELAY:		return term.getTransitIntDelay();
		case PENALTY:				return term.getTransitPen();
		case PENALTY_PURPOSE:		return term.getTransitPenPurpose();
		case COMPOUND:				return term.getTransitComp();
		case MULCT_FEE:			return term.getTransitMulctFee();
		case LATE_FEE:				return term.getTransitLateFee();
		
		default: 
			throw new ProcessException(RespCode.E_001.name(), BNP_ERROR +bnpType);
		}
	}
	
	/**
	 * 获取期供上指定bnpType的在途金额
	 * @param term
	 * @param bnpType
	 * @return
	 */
	public BigDecimal getTransitBnpTypeBal(ClsTerm term, String bnpType) {
		switch (bnpType){
		case INTEREST:				return term.getTransitInt().add(term.getTransitIntDelay());
		case PENALTY:				return term.getTransitPen().add(term.getTransitPenPurpose());
		case TRANSIT_COMP:				return term.getTransitComp();
		case TRANSIT_MULCT_FEE:			return term.getTransitMulctFee();
		case TRANSIT_LATE_FEE:			return term.getTransitLateFee();
		default: 
			throw new ProcessException(RespCode.E_001.name(), BNP_ERROR +bnpType);
		}
	}
	
	/**
	 * 赋值期供已还余额成分
	 * 
	 * @param loan
	 * @param term
	 * @param termFeeMap
	 * @param bnp
	 * @param postAmt
	 */
	public void addPaidBnpBal(ClsLoan loan, ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnp, BigDecimal postAmt) {
		switch (bnp) {
		case CTD_PRINCIPAL:
		case PAST_PRINCIPAL:
			term.setPaidPrin(term.getPaidPrin().add(postAmt));
			term.setPaidAmt(term.getPaidAmt().add(postAmt));
			term.setUnpaidPrin(term.getUnpaidPrin().subtract(postAmt));
			loan.setPaidPrin(loan.getPaidPrin().add(postAmt));
			loan.setPaidAmt(loan.getPaidAmt().add(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_INTEREST:
		case CTD_INTEREST_DELAY:
			term.setPaidInt(term.getPaidInt().add(postAmt));
			term.setPaidAmt(term.getPaidAmt().add(postAmt));
			if (KcNumberUtils.gtZero(term.getUnpaidInt())) {
				term.setUnpaidInt(term.getUnpaidInt().subtract(postAmt));
				term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			}
			loan.setPaidInt(loan.getPaidInt().add(postAmt));
			loan.setPaidAmt(loan.getPaidAmt().add(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_PENALTY:
		case CTD_PENALTY_PURPOSE:
			term.setPaidPen(term.getPaidPen().add(postAmt));
			term.setPaidAmt(term.getPaidAmt().add(postAmt));
			if (KcNumberUtils.gtZero(term.getUnpaidPen())) {
				term.setUnpaidPen(term.getUnpaidPen().subtract(postAmt));
				term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			}
			loan.setPaidPen(loan.getPaidPen().add(postAmt));
			loan.setPaidAmt(loan.getPaidAmt().add(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_COMPOUND:
			term.setPaidComp(term.getPaidComp().add(postAmt));
			term.setPaidAmt(term.getPaidAmt().add(postAmt));
			if (KcNumberUtils.gtZero(term.getUnpaidComp())) {
				term.setUnpaidComp(term.getUnpaidComp().subtract(postAmt));
				term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			}
			loan.setPaidComp(loan.getPaidComp().add(postAmt));
			loan.setPaidAmt(loan.getPaidAmt().add(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_MULCT_FEE:
			term.setPaidMulctFee(term.getPaidMulctFee().add(postAmt));
			term.setPaidAmt(term.getPaidAmt().add(postAmt));
			loan.setPaidMulctFee(loan.getPaidMulctFee().add(postAmt));
			loan.setPaidAmt(loan.getPaidAmt().add(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_LATE_FEE:
			term.setPaidLateFee(term.getPaidLateFee().add(postAmt));
			term.setPaidAmt(term.getPaidAmt().add(postAmt));
			if (KcNumberUtils.gtZero(term.getUnpaidLateFee())) {
				term.setUnpaidLateFee(term.getUnpaidLateFee().subtract(postAmt));
				term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			}
			loan.setPaidLateFee(loan.getPaidLateFee().add(postAmt));
			loan.setPaidAmt(loan.getPaidAmt().add(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_TXN_FEE:
			term.setPaidTxnFee(term.getPaidTxnFee().add(postAmt));
			term.setPaidAmt(term.getPaidAmt().add(postAmt));
			loan.setPaidTxnFee(loan.getPaidTxnFee().add(postAmt));
			loan.setPaidAmt(loan.getPaidAmt().add(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_LOAN_SERV_FEE:
			term.setPaidLoanServFee(term.getPaidLoanServFee().add(postAmt));
			term.setPaidAmt(term.getPaidAmt().add(postAmt));
			loan.setPaidLoanServFee(loan.getPaidLoanServFee().add(postAmt));
			loan.setPaidAmt(loan.getPaidAmt().add(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_TERM_SERV_FEE:
			term.setPaidTermServFee(term.getPaidTermServFee().add(postAmt));
			term.setPaidAmt(term.getPaidAmt().add(postAmt));
			loan.setPaidTermServFee(loan.getPaidTermServFee().add(postAmt));
			loan.setPaidAmt(loan.getPaidAmt().add(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_GUARANTEE_FEE:
			term.setPaidGuaranteeFee(term.getPaidGuaranteeFee().add(postAmt));
			term.setPaidAmt(term.getPaidAmt().add(postAmt));
			if (KcNumberUtils.gtZero(term.getUnpaidGuarFee())) {
				term.setUnpaidGuarFee(term.getUnpaidGuarFee().subtract(postAmt));
				term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			}
			loan.setPaidGuaranteeFee(loan.getPaidGuaranteeFee().add(postAmt));
			loan.setPaidAmt(loan.getPaidAmt().add(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_AMC_FEE:
			term.setPaidAmcFee(term.getPaidAmcFee().add(postAmt));
			term.setPaidAmt(term.getPaidAmt().add(postAmt));
			if (KcNumberUtils.gtZero(term.getUnpaidAmcFee())) {
				term.setUnpaidAmcFee(term.getUnpaidAmcFee().subtract(postAmt));
				term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			}
			loan.setPaidAmcFee(loan.getPaidAmcFee().add(postAmt));
			loan.setPaidAmt(loan.getPaidAmt().add(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		default:
			if(termFeeMap.containsKey(term.getTermNo()+ TERM_FEE_SPLIT +bnp)){
				ClsTermFee termFee = termFeeMap.get(term.getTermNo()+ TERM_FEE_SPLIT +bnp);
				termFee.setPaidFeeAmt(termFee.getPaidFeeAmt().add(postAmt));
				term.setPaidTermFee(term.getPaidTermFee().add(postAmt));
				term.setPaidAmt(term.getPaidAmt().add(postAmt));
				loan.setPaidTermFee(loan.getPaidTermFee().add(postAmt));
				loan.setPaidAmt(loan.getPaidAmt().add(postAmt));
				loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
				return;
			}else{
				throw new ProcessException(RespCode.E_001.name(), BNP_ERROR +bnp);
			}
		
		}
	}
	
	/**
	 * 获取期供已还金额
	 * @param term
	 * @param termFeeMap
	 * @param bnpType
	 * @return
	 */
	public BigDecimal getPaidBnpBal(ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnpType){
		switch (bnpType) {
		case PRINCIPAL:
			return term.getPaidPrin();
		case INTEREST:
			return term.getPaidInt();
		case PENALTY:
			return term.getPaidPen();
		case COMPOUND:
			return term.getPaidComp();
		case MULCT_FEE:
			return term.getPaidMulctFee();
		case LATE_FEE:
			return term.getPaidLateFee();
		case TXN_FEE:
			return term.getPaidTxnFee();
		case LOAN_SERV_FEE:
			return term.getPaidLoanServFee();
		case TERM_SERV_FEE:
			return term.getPaidTermFee();
		case GUARANTEE_FEE:
			return term.getPaidGuaranteeFee();
		case ADV_SETTLE_FEE:
			return term.getPaidPreFee();
		case AMC_FEE:
			return term.getPaidAmcFee();
		default:
			if(!Objects.isNull(termFeeMap) && termFeeMap.containsKey(term.getTermNo()+ TERM_FEE_SPLIT + bnpType)){
				ClsTermFee termFee = termFeeMap.get(term.getTermNo()+ TERM_FEE_SPLIT +bnpType);
				return termFee.getPaidFeeAmt();
			}else{
				logger.warn("获取bnp[{}]的已还金额失败，未知的bnp类型，返回0金额", bnpType);
				return BigDecimal.ZERO;
			}
		}
		
	}
	
	/**
	 * 累加息费合计
	 * 利息、延迟利息、罚息、挪用罚息、复利、罚金、滞纳金
	 * @param loan
	 * @param term
	 * @param bnp 统一使用CTD_XXX，因为结息IntSettleManager时的使用CTD_XXX
	 * @param postAmt
	 */
	public void addTotBnpBal(ClsLoan loan, ClsTerm term, String bnp, BigDecimal postAmt) {
		switch (bnp) {
		case CTD_PRINCIPAL:
		case PAST_PRINCIPAL:
			return;
		case CTD_INTEREST:
		case CTD_INTEREST_DELAY:
			term.setTotInt(term.getTotInt().add(postAmt));
			loan.setTotInt(loan.getTotInt().add(postAmt));
			return;
		case CTD_PENALTY:
		case CTD_PENALTY_PURPOSE:
			term.setTotPen(term.getTotPen().add(postAmt));
			loan.setTotPen(loan.getTotPen().add(postAmt));
			return;
		case CTD_COMPOUND:
			term.setTotComp(term.getTotComp().add(postAmt));
			loan.setTotComp(loan.getTotComp().add(postAmt));
			return;
		case CTD_MULCT_FEE:
			term.setTotMulctFee(term.getTotMulctFee().add(postAmt));
			loan.setTotMulctFee(loan.getTotMulctFee().add(postAmt));
			return;
		case CTD_LATE_FEE:
			term.setTotLateFee(term.getTotLateFee().add(postAmt));
			loan.setTotLateFee(loan.getTotLateFee().add(postAmt));
			return;
		case CTD_TXN_FEE:
			term.setTotTxnFee(term.getTotTxnFee().add(postAmt));
			loan.setTotTxnFee(loan.getTotTxnFee().add(postAmt));
			return;
		case CTD_GUARANTEE_FEE:
		case CTD_AMC_FEE:
			return;
		default:
			throw new ProcessException(RespCode.E_001.name(), BNP_ERROR + bnp);
		}
	}
	
	/**
	 * 减少息费合计
	 * 利息、延迟利息、罚息、挪用罚息、复利、罚金、滞纳金
	 * @param loan
	 * @param term
	 * @param bnp 统一使用CTD_XXX，因为结息IntSettleManager时的使用CTD_XXX
	 * @param postAmt
	 */
	public void subtractTotBnpBal(ClsLoan loan, ClsTerm term, String bnp, BigDecimal postAmt) {
		switch (bnp) {
		case CTD_PRINCIPAL:
		case PAST_PRINCIPAL:
			return;
		case CTD_INTEREST:
		case CTD_INTEREST_DELAY:
			term.setTotInt(term.getTotInt().subtract(postAmt));
			loan.setTotInt(loan.getTotInt().subtract(postAmt));
			return;
		case CTD_PENALTY:
		case CTD_PENALTY_PURPOSE:
			term.setTotPen(term.getTotPen().subtract(postAmt));
			loan.setTotPen(loan.getTotPen().subtract(postAmt));
			return;
		case CTD_COMPOUND:
			term.setTotComp(term.getTotComp().subtract(postAmt));
			loan.setTotComp(loan.getTotComp().subtract(postAmt));
			return;
		case CTD_MULCT_FEE:
			term.setTotMulctFee(term.getTotMulctFee().subtract(postAmt));
			loan.setTotMulctFee(loan.getTotMulctFee().subtract(postAmt));
			return;
		case CTD_LATE_FEE:
			term.setTotLateFee(term.getTotLateFee().subtract(postAmt));
			loan.setTotLateFee(loan.getTotLateFee().subtract(postAmt));
			return;
		case CTD_TXN_FEE:
			term.setTotTxnFee(term.getTotTxnFee().add(postAmt));
			loan.setTotTxnFee(loan.getTotTxnFee().add(postAmt));
			return;
			
		default: 
			throw new ProcessException(RespCode.E_001.name(), BNP_ERROR + bnp);
		}
	}
	

	/**
	 * 增加息费合计，同时更新schd金额
	 * @param loan
	 * @param term
	 * @param termFeeMap
	 * @param bnp
	 * @param postAmt
	 */
	public void addTotSchdBnp(ClsLoan loan, ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnp, BigDecimal postAmt){
		switch (bnp) {
		case CTD_PRINCIPAL:
		case PAST_PRINCIPAL:
		case CTD_INTEREST:
		case CTD_INTEREST_DELAY:
		case CTD_PENALTY:
		case CTD_PENALTY_PURPOSE:
		case CTD_COMPOUND:
		case CTD_MULCT_FEE:
		case CTD_LATE_FEE:
		case CTD_TXN_FEE:
			this.addTotBnpBal(loan, term, bnp, postAmt);
			return;
		case CTD_LOAN_SERV_FEE:
			term.setSchdLoanServFee(term.getSchdLoanServFee().add(postAmt));
			loan.setLoanServFee(loan.getLoanServFee().add(postAmt));
			return;
		case CTD_TERM_SERV_FEE:
			term.setSchdTermServFee(term.getSchdTermServFee().add(postAmt));
			loan.setTermServFee(loan.getTermServFee().add(postAmt));
			return;
		case CTD_GUARANTEE_FEE:
			term.setSchdGuaranteeFee(term.getSchdGuaranteeFee().add(postAmt));
			loan.setGuaranteeFee(loan.getGuaranteeFee().add(postAmt));
			return;
		case CTD_AMC_FEE:
			term.setSchdAmcFee(term.getSchdAmcFee().add(postAmt));
			loan.setAmcFee(loan.getAmcFee().add(postAmt));
			return;
		default:
			if(termFeeMap.containsKey(term.getTermNo()+ TERM_FEE_SPLIT +bnp)){
				ClsTermFee termFee = termFeeMap.get(term.getTermNo()+ TERM_FEE_SPLIT +bnp);
				termFee.setSchdFeeAmt(termFee.getSchdFeeAmt().add(postAmt));
				term.setSchdTermFee(term.getSchdTermFee().add(postAmt));
				loan.setTermFee(loan.getTermFee().add(postAmt));
				return;
			}else{
				throw new ProcessException(RespCode.E_001.name(), BNP_ERROR +bnp);
			}
		}
	}
	
	/**
	 * 获取tot和schd金额
	 * @param term
	 * @param termFeeMap
	 * @param bnpType
	 * @return
	 */
	public BigDecimal getTotSchdBnpBal(ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnpType){
		switch (bnpType) {
		case PRINCIPAL:
			return term.getSchdPrin();
		case INTEREST:
			return term.getTotInt();
		case PENALTY:
			return term.getTotPen();
		case COMPOUND:
			return term.getTotComp();
		case MULCT_FEE:
			return term.getTotMulctFee();
		case LATE_FEE:
			return term.getTotLateFee();
		case TXN_FEE:
			return term.getTotTxnFee();
		case LOAN_SERV_FEE:
			return term.getSchdLoanServFee();
		case TERM_SERV_FEE:
			return term.getSchdTermServFee();
		case GUARANTEE_FEE:
			return term.getSchdGuaranteeFee();
		case AMC_FEE:
			return term.getSchdAmcFee();
		default:
			if(termFeeMap.containsKey(term.getTermNo()+ TERM_FEE_SPLIT + bnpType)){
				ClsTermFee termFee = termFeeMap.get(term.getTermNo()+ TERM_FEE_SPLIT + bnpType);
				return termFee.getSchdFeeAmt();
			}else{
				throw new ProcessException(RespCode.E_001.name(), BNP_ERROR + bnpType);
			}
		}
	}
	
	/**
	 * 按成分设置应还金额
	 * 
	 * @param loan
	 * @param term
	 * @param termFee
	 * @param bnpType
	 * @param bnpAmt
	 */
	public void setSchdServFeeBal(ClsLoan loan, ClsTerm term, ClsTermFee termFee, String bnpType, BigDecimal bnpAmt) {
		switch (bnpType) {
		case LOAN_SERV_FEE:
			term.setSchdLoanServFee(bnpAmt);
			term.setSchdAmt(term.getSchdAmt().add(bnpAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().add(bnpAmt));
			loan.setLoanServFee(loan.getLoanServFee().add(bnpAmt));
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().add(bnpAmt));
			break;
		case TERM_SERV_FEE:
			term.setSchdTermServFee(bnpAmt);
			term.setSchdAmt(term.getSchdAmt().add(bnpAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().add(bnpAmt));
			loan.setTermServFee(loan.getTermServFee().add(bnpAmt));
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().add(bnpAmt));
			break;
		case GUARANTEE_FEE:
			term.setSchdGuaranteeFee(bnpAmt);
			term.setSchdAmt(term.getSchdAmt().add(bnpAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().add(bnpAmt));
			loan.setGuaranteeFee(loan.getGuaranteeFee().add(bnpAmt));
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().add(bnpAmt));
			break;
		case AMC_FEE:
			term.setSchdAmcFee(bnpAmt);
			term.setSchdAmt(term.getSchdAmt().add(bnpAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().add(bnpAmt));
			loan.setAmcFee(loan.getAmcFee().add(bnpAmt));
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().add(bnpAmt));
			break;
		default:
			termFee.setSchdFeeAmt(bnpAmt);
			term.setSchdTermFee(term.getSchdTermFee().add(bnpAmt));
			term.setSchdAmt(term.getSchdAmt().add(bnpAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().add(bnpAmt));
			loan.setTermFee(loan.getTermFee().add(bnpAmt));
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().add(bnpAmt));
			break;
		}
	}
	
	/**
	 * 更新余额成分减免金额
	 */
	public void addWavBnp(ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnp, BigDecimal postAmt){
		switch (bnp) {
		case CTD_PRINCIPAL:
		case PAST_PRINCIPAL:
			return;
		case CTD_INTEREST:
		case CTD_INTEREST_DELAY:
			term.setWavInt(term.getWavInt().add(postAmt));
			term.setWavAmt(term.getWavAmt().add(postAmt));
			return;
		case CTD_PENALTY:
		case CTD_PENALTY_PURPOSE:
			term.setWavPen(term.getWavPen().add(postAmt));
			term.setWavAmt(term.getWavAmt().add(postAmt));
			return;
		case CTD_COMPOUND:
			term.setWavComp(term.getWavComp().add(postAmt));
			term.setWavAmt(term.getWavAmt().add(postAmt));
			return;
		case CTD_MULCT_FEE:
			term.setWavMulctFee(term.getWavMulctFee().add(postAmt));
			term.setWavAmt(term.getWavAmt().add(postAmt));
			return;
		case CTD_LATE_FEE:
			term.setWavLateFee(term.getWavLateFee().add(postAmt));
			term.setWavAmt(term.getWavAmt().add(postAmt));
			return;
		case CTD_TXN_FEE:
			term.setWavTxnFee(term.getWavTxnFee().add(postAmt));
			term.setWavAmt(term.getWavAmt().add(postAmt));
			return;
		case CTD_LOAN_SERV_FEE:
			term.setWavLoanServFee(term.getWavLoanServFee().add(postAmt));
			term.setWavAmt(term.getWavAmt().add(postAmt));
			return;
		case CTD_TERM_SERV_FEE:
			term.setWavTermServFee(term.getWavTermServFee().add(postAmt));
			term.setWavAmt(term.getWavAmt().add(postAmt));
			return;
		case CTD_GUARANTEE_FEE:
			term.setWavGuaranteeFee(term.getWavGuaranteeFee().add(postAmt));
			term.setWavAmt(term.getWavAmt().add(postAmt));
			return;
		case CTD_AMC_FEE:
			return;
		default:
			if(termFeeMap.containsKey(term.getTermNo()+ TERM_FEE_SPLIT +bnp)){
				ClsTermFee termFee = termFeeMap.get(term.getTermNo()+ TERM_FEE_SPLIT +bnp);
				termFee.setWavFeeAmt(termFee.getWavFeeAmt().add(postAmt));
				term.setWavAmt(term.getWavAmt().add(postAmt));
				term.setWavTermFee(term.getWavTermFee().add(postAmt));
				return;
			}else{
				throw new ProcessException(RespCode.E_001.name(), BNP_ERROR +bnp);
			}
		}
	}
	
	/**
	 * 更新余额成分调整金额，已结转
	 */
	public void addAdjBnpXFR(LoanInfo info, ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnp, BigDecimal postAmt){
		ClsLoan loan = info.getLoan();
		switch (bnp) {
		case CTD_PRINCIPAL:
		case PAST_PRINCIPAL:
			term.setSchdAmt(term.getSchdAmt().subtract(postAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(postAmt));
			term.setSchdPrin(term.getSchdPrin().subtract(postAmt));
			term.setSchdTotalPrin(term.getSchdTotalPrin().subtract(postAmt));
			term.setAdjPrin((term.getAdjPrin()==null ? BigDecimal.ZERO:term.getAdjPrin()).add(postAmt));
			term.setAdjAmt((term.getAdjAmt()== null ? BigDecimal.ZERO: term.getAdjAmt()).add(postAmt));
			term.setDueBal(term.getDueBal().subtract(postAmt));
			term.setCtdPrin(term.getCtdPrin().subtract(postAmt));
			term.setUnpaidPrin(term.getUnpaidPrin().subtract(postAmt));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_INTEREST:
		case CTD_INTEREST_DELAY:
			term.setSchdAmt(term.getSchdAmt().subtract(postAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(postAmt));
			term.setSchdInt(term.getSchdInt().subtract(postAmt));
			term.setSchdTotalInt(term.getSchdTotalInt().subtract(postAmt));
			term.setAdjInt((term.getAdjInt()==null?BigDecimal.ZERO:term.getAdjInt()).add(postAmt));
			term.setAdjAmt((term.getAdjAmt()==null? BigDecimal.ZERO:term.getAdjAmt()).add(postAmt));
			term.setDueBal(term.getDueBal().subtract(postAmt));
			term.setCtdInt(term.getCtdInt().subtract(postAmt));
			term.setUnpaidInt(term.getUnpaidInt().subtract(postAmt));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_PENALTY:
		case CTD_PENALTY_PURPOSE:
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(postAmt));
			term.setSchdTotalPen(term.getSchdTotalPen().subtract(postAmt));
			term.setCtdPen(term.getCtdPen().subtract(postAmt));
			term.setAdjPen(term.getAdjPen().add(postAmt));
			term.setAdjAmt((term.getAdjAmt()==null? BigDecimal.ZERO:term.getAdjAmt()).add(postAmt));
			term.setDueBal(term.getDueBal().subtract(postAmt));
			term.setUnpaidPen(term.getUnpaidPen().subtract(postAmt));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_COMPOUND:
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(postAmt));
			term.setSchdTotalComp(term.getSchdTotalComp().subtract(postAmt));
			term.setCtdComp(term.getCtdComp().subtract(postAmt));
			term.setAdjComp(term.getAdjComp().add(postAmt));
			term.setAdjAmt((term.getAdjAmt()==null? BigDecimal.ZERO:term.getAdjAmt()).add(postAmt));
			term.setDueBal(term.getDueBal().subtract(postAmt));
			term.setUnpaidComp((term.getUnpaidComp()==null?BigDecimal.ZERO:term.getUnpaidComp()).subtract(postAmt));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_LATE_FEE:
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(postAmt));
			term.setSchdTotalLateFee(term.getSchdTotalLateFee().subtract(postAmt));
			term.setCtdLateFee(term.getCtdLateFee().subtract(postAmt));
			term.setAdjLateFee(term.getAdjLateFee().add(postAmt));
			term.setAdjAmt((term.getAdjAmt()==null? BigDecimal.ZERO:term.getAdjAmt()).add(postAmt));
			term.setDueBal(term.getDueBal().subtract(postAmt));
			term.setUnpaidLateFee((term.getUnpaidLateFee()==null?BigDecimal.ZERO:term.getUnpaidLateFee()).subtract(postAmt));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_GUARANTEE_FEE:
			term.setSchdAmt(term.getSchdAmt().subtract(postAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(postAmt));
			term.setSchdGuaranteeFee(term.getSchdGuaranteeFee().subtract(postAmt));
			term.setSchdTotalGuarFee(term.getSchdTotalGuarFee().subtract(postAmt));
			term.setAdjGuarFee((term.getAdjGuarFee()==null? BigDecimal.ZERO:term.getAdjGuarFee()).add(postAmt));
			term.setAdjAmt((term.getAdjAmt()==null? BigDecimal.ZERO:term.getAdjAmt()).add(postAmt));
			term.setDueBal(term.getDueBal().subtract(postAmt));
			term.setCtdGuaranteeFee((term.getCtdGuaranteeFee()==null ? BigDecimal.ZERO:term.getCtdGuaranteeFee()).subtract(postAmt));
			term.setUnpaidGuarFee((term.getUnpaidGuarFee()==null? BigDecimal.ZERO:term.getUnpaidGuarFee()).subtract(postAmt));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_AMC_FEE:
			term.setSchdAmt(term.getSchdAmt().subtract(postAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(postAmt));
			term.setSchdAmcFee(term.getSchdAmcFee().subtract(postAmt));
			term.setSchdTotalAmcFee(term.getSchdTotalAmcFee().subtract(postAmt));
			term.setAdjAmcFee((term.getAdjAmcFee()==null? BigDecimal.ZERO:term.getAdjAmcFee()).add(postAmt));
			term.setAdjAmt((term.getAdjAmt()==null? BigDecimal.ZERO:term.getAdjAmt()).add(postAmt));
			term.setDueBal(term.getDueBal().subtract(postAmt));
			term.setCtdAmcFee((term.getCtdAmcFee()==null ? BigDecimal.ZERO:term.getCtdAmcFee()).subtract(postAmt));
			term.setUnpaidAmcFee((term.getUnpaidAmcFee()==null? BigDecimal.ZERO:term.getUnpaidAmcFee()).subtract(postAmt));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));

			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case ADV_SETTLE_FEE:
			term.setSchdAmt(term.getSchdAmt().subtract(postAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(postAmt));
			term.setSchdTotalPreFee(term.getSchdTotalPreFee().subtract(postAmt));
			term.setUnpaidPreFee(term.getUnpaidPreFee().subtract(postAmt));
			term.setAdjPreFee((term.getAdjPreFee()==null ? BigDecimal.ZERO:term.getAdjPreFee()).add(postAmt));
			term.setAdjAmt((term.getAdjAmt()==null? BigDecimal.ZERO:term.getAdjAmt()).add(postAmt));
			term.setDueBal(term.getDueBal().subtract(postAmt));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		default:
			throw new ProcessException(RespCode.E_001.name(), BNP_ERROR +bnp);
		}
	}
	
	/**
	 * 更新余额成分调整金额（数禾调应还，未结转）
	 */
	public void addAdjBnp(LoanInfo info, ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnp, BigDecimal postAmt){
		ClsLoan loan = info.getLoan();
		switch (bnp) {
		case CTD_PRINCIPAL:
		case PAST_PRINCIPAL:
			term.setSchdAmt(term.getSchdAmt().subtract(postAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(postAmt));
			term.setSchdPrin(term.getSchdPrin().subtract(postAmt));
			term.setSchdTotalPrin(term.getSchdTotalPrin().subtract(postAmt));
			term.setAdjPrin((term.getAdjPrin()==null?BigDecimal.ZERO:term.getAdjPrin()).add(postAmt));
			term.setAdjAmt((term.getAdjAmt()==null ?BigDecimal.ZERO:term.getAdjAmt()).add(postAmt));
			term.setUnpaidPrin(term.getUnpaidPrin().subtract(postAmt));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			//未结转本金调整，更新未结转本金
			info.getLoan().setXfrOutPrin(info.getLoan().getXfrOutPrin().subtract(postAmt));
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_INTEREST:
		case CTD_INTEREST_DELAY:
			term.setSchdAmt(term.getSchdAmt().subtract(postAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(postAmt));
			term.setSchdInt(term.getSchdInt().subtract(postAmt));
			term.setSchdTotalInt(term.getSchdTotalInt().subtract(postAmt));
			term.setAdjInt((term.getAdjInt()==null ? BigDecimal.ZERO: term.getAdjInt()).add(postAmt));
			term.setAdjAmt((term.getAdjAmt()==null ?BigDecimal.ZERO:term.getAdjAmt()).add(postAmt));
			term.setUnpaidInt(term.getUnpaidInt().subtract(postAmt));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_GUARANTEE_FEE:
			term.setSchdAmt(term.getSchdAmt().subtract(postAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(postAmt));
			term.setSchdGuaranteeFee(term.getSchdGuaranteeFee().subtract(postAmt));
			term.setSchdTotalGuarFee(term.getSchdTotalGuarFee().subtract(postAmt));
			term.setAdjGuarFee((term.getAdjGuarFee() ==null ? BigDecimal.ZERO:term.getAdjGuarFee()).add(postAmt));
			term.setAdjAmt((term.getAdjAmt()==null ?BigDecimal.ZERO:term.getAdjAmt()).add(postAmt));
			term.setUnpaidGuarFee(term.getUnpaidGuarFee().subtract(postAmt));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case CTD_AMC_FEE:
			term.setSchdAmt(term.getSchdAmt().subtract(postAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(postAmt));
			term.setSchdAmcFee(term.getSchdAmcFee().subtract(postAmt));
			term.setSchdTotalAmcFee(term.getSchdTotalAmcFee().subtract(postAmt));
			term.setAdjAmcFee((term.getAdjAmcFee() ==null ? BigDecimal.ZERO:term.getAdjAmcFee()).add(postAmt));
			term.setAdjAmt((term.getAdjAmt()==null ?BigDecimal.ZERO:term.getAdjAmt()).add(postAmt));
			term.setUnpaidAmcFee(term.getUnpaidAmcFee().subtract(postAmt));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));

			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		case ADV_SETTLE_FEE:
			term.setSchdAmt(term.getSchdAmt().subtract(postAmt));
			term.setSchdTotalAmt(term.getSchdTotalAmt().subtract(postAmt));
			term.setSchdTotalPreFee(term.getSchdTotalPreFee().subtract(postAmt));
			term.setUnpaidPreFee(term.getUnpaidPreFee().subtract(postAmt));
			term.setAdjPreFee((term.getAdjPreFee()==null ? BigDecimal.ZERO:term.getAdjPreFee()).add(postAmt));
			term.setAdjAmt((term.getAdjAmt()==null? BigDecimal.ZERO:term.getAdjAmt()).add(postAmt));
			term.setUnpaidAmt(term.getUnpaidAmt().subtract(postAmt));
			
			loan.setSchdTotalAmt(loan.getSchdTotalAmt().subtract(postAmt));
			loan.setUnpaidAmt(loan.getUnpaidAmt().subtract(postAmt));
			return;
		default:
			throw new ProcessException(RespCode.E_001.name(), BNP_ERROR +bnp);
		}
	}
	
	/**
	 * 获取减免金额
	 * @param term
	 * @param termFeeMap
	 * @param bnpType
	 * @return
	 */
	public BigDecimal getWaiveBnpBal(ClsTerm term, Map<String, ClsTermFee> termFeeMap, String bnpType){
		switch (bnpType) {
		case PRINCIPAL:
			return BigDecimal.ZERO;
		case INTEREST:
			return term.getWavInt();
		case PENALTY:
			return term.getWavPen();
		case COMPOUND:
			return term.getWavComp();
		case MULCT_FEE:
			return term.getWavMulctFee();
		case LATE_FEE:
			return term.getWavLateFee();
		case TXN_FEE:
			return term.getWavTxnFee();
		case LOAN_SERV_FEE:
			return term.getWavLoanServFee();
		case TERM_SERV_FEE:
			return term.getWavTermServFee();
		case GUARANTEE_FEE:
			return term.getWavGuaranteeFee();
		case ADV_SETTLE_FEE:
			return term.getAdjPreFee();
		case AMC_FEE:
			return BigDecimal.ZERO;
		default:
			if(!Objects.isNull(termFeeMap) && termFeeMap.containsKey(term.getTermNo()+ TERM_FEE_SPLIT + bnpType)){
				ClsTermFee termFee = termFeeMap.get(term.getTermNo()+ TERM_FEE_SPLIT + bnpType);
				return termFee.getWavFeeAmt();
			}else{
				throw new ProcessException(RespCode.E_001.name(), BNP_ERROR + bnpType);
			}
		}
	}

	/**
	 * <p>获取期供上应还金额</p>
	 * <p>date：2017年7月5日下午5:35:00</p>
	 * @author Zcoup
	 * @param term
	 * @param bnp
	 * @return
	 */
	public BigDecimal getTermSchdAmt(ClsTerm term, String bnp) {
		switch (bnp) {
			case PRINCIPAL:         return term.getSchdPrin()!=null?term.getSchdPrin():BigDecimal.ZERO;
			case INTEREST:          return term.getSchdInt()!=null?term.getSchdInt():BigDecimal.ZERO;
			case LOAN_SERV_FEE:     return term.getSchdLoanServFee()!=null?term.getSchdLoanServFee():BigDecimal.ZERO;
			case TERM_SERV_FEE:     return term.getSchdTermServFee()!=null?term.getSchdTermServFee():BigDecimal.ZERO;
			case GUARANTEE_FEE:     return term.getSchdGuaranteeFee()!=null?term.getSchdGuaranteeFee():BigDecimal.ZERO;
			case ADV_SETTLE_FEE:    return term.getSchdTotalPreFee()!=null?term.getSchdTotalPreFee():BigDecimal.ZERO;
			case AMC_FEE:           return term.getSchdTotalAmcFee()!=null?term.getSchdTotalAmcFee():BigDecimal.ZERO;
			default:
				return BigDecimal.ZERO;
		}
	}
	
	/**
	 * <p>获取期供上应还金额schdTotal</p>
	 * @author Zcoup
	 * @param term
	 * @param bnp
	 * @return
	 */
	public BigDecimal getTermSchdTotAmt(ClsTerm term, String bnp) {
		switch (bnp) {
			case PRINCIPAL:         return term.getSchdTotalPrin() != null ? term.getSchdTotalPrin() : BigDecimal.ZERO;
			case INTEREST:          return term.getSchdTotalInt() != null ? term.getSchdTotalInt() : BigDecimal.ZERO;
			case GUARANTEE_FEE:     return term.getSchdTotalGuarFee() !=null ? term.getSchdTotalGuarFee() : BigDecimal.ZERO;
			case PENALTY:     		return term.getSchdTotalPen()!=null?term.getSchdTotalPen():BigDecimal.ZERO;
			case COMPOUND:     		return term.getSchdTotalComp()!=null?term.getSchdTotalComp():BigDecimal.ZERO;
			case LATE_FEE:    		return term.getSchdTotalLateFee()!=null?term.getSchdTotalLateFee():BigDecimal.ZERO;
			case ADV_SETTLE_FEE:    return term.getSchdTotalPreFee()!=null?term.getSchdTotalPreFee():BigDecimal.ZERO;
			case AMC_FEE:           return term.getSchdTotalAmcFee()!=null?term.getSchdTotalAmcFee():BigDecimal.ZERO;
			default:
				return BigDecimal.ZERO;
		}
	}

	/**
	 * <p>获取期供上原始应还金额origSchd</p>
	 *
	 * @param term
	 * @param bnp
	 * @return
	 * @author Zcoup
	 */
	public BigDecimal getTermOrigAmt(ClsTerm term, String bnp) {
		switch (bnp) {
			case PRINCIPAL:
				return term.getOrigSchdPrin() != null ? term.getOrigSchdPrin() : BigDecimal.ZERO;
			case INTEREST:
				return term.getOrigSchdInt() != null ? term.getOrigSchdInt() : BigDecimal.ZERO;
			case GUARANTEE_FEE:
				return term.getOrigSchdGuarFee() != null ? term.getOrigSchdGuarFee() : BigDecimal.ZERO;
			case PENALTY:
				return term.getOrigSchdPen() != null ? term.getOrigSchdPen() : BigDecimal.ZERO;
			case COMPOUND:
				return term.getOrigSchdComp() != null ? term.getOrigSchdComp() : BigDecimal.ZERO;
			case LATE_FEE:
				return term.getOrigSchdLateFee() != null ? term.getOrigSchdLateFee() : BigDecimal.ZERO;
			case ADV_SETTLE_FEE:
				return term.getOrigSchdPreFee() != null ? term.getOrigSchdPreFee() : BigDecimal.ZERO;
			case AMC_FEE:
				return term.getOrigSchdAmcFee() != null ? term.getOrigSchdAmcFee() : BigDecimal.ZERO;
			default:
				return BigDecimal.ZERO;
		}
	}
	
	/**
	 * <p>获取期供上退货金额</p>
	 * @author Zcoup
	 * @param term
	 * @param bnp
	 * @return
	 */
	public BigDecimal getTermRefundAmt(ClsTerm term, String bnp) {
		switch (bnp) {
			case PRINCIPAL:         return term.getRefundPrin() != null ? term.getRefundPrin() : BigDecimal.ZERO;
			case INTEREST:          return term.getRefundInt() != null ? term.getRefundInt() : BigDecimal.ZERO;
			case GUARANTEE_FEE:     return term.getRefundGuarFee() !=null ? term.getRefundGuarFee() : BigDecimal.ZERO;
			default:
				return BigDecimal.ZERO;
		}
	}
	
	/**
	 * <p>获取期供上未还金额</p>
	 * @author Zcoup
	 * @param term
	 * @param bnp
	 * @return
	 */
	public BigDecimal getTermUnpaidAmt(ClsTerm term, String bnp) {
		switch (bnp) {
			case PRINCIPAL:         return term.getUnpaidPrin() != null ? term.getUnpaidPrin() : BigDecimal.ZERO;
			case INTEREST:          return term.getUnpaidInt() != null ? term.getUnpaidInt() : BigDecimal.ZERO;
			case GUARANTEE_FEE:     return term.getUnpaidGuarFee() !=null ? term.getUnpaidGuarFee() : BigDecimal.ZERO;
			case PENALTY:     		return term.getUnpaidPen()!=null?term.getUnpaidPen():BigDecimal.ZERO;
			case COMPOUND:     		return term.getUnpaidComp()!=null?term.getUnpaidComp():BigDecimal.ZERO;
			case LATE_FEE:    		return term.getUnpaidLateFee()!=null?term.getUnpaidLateFee():BigDecimal.ZERO;
			case ADV_SETTLE_FEE:    return term.getUnpaidPreFee()!=null?term.getUnpaidPreFee():BigDecimal.ZERO;
			case AMC_FEE:           return term.getUnpaidAmcFee()!=null?term.getUnpaidAmcFee():BigDecimal.ZERO;
			default:
				return BigDecimal.ZERO;
		}
	}
	
	/**
	 * <p>获取期供上调整金额</p>
	 * @author Zcoup
	 * @param term
	 * @param bnp
	 * @return
	 */
	public BigDecimal getTermAdjAmt(ClsTerm term, String bnp) {
		switch (bnp) {
			case PRINCIPAL:         return term.getAdjPrin() != null ? term.getAdjPrin() : BigDecimal.ZERO;
			case INTEREST:          return term.getAdjInt() != null ? term.getAdjInt() : BigDecimal.ZERO;
			case GUARANTEE_FEE:     return term.getAdjGuarFee() !=null ? term.getAdjGuarFee() : BigDecimal.ZERO;
			case PENALTY:     		return term.getAdjPen()!=null?term.getAdjPen():BigDecimal.ZERO;
			case COMPOUND:     		return term.getAdjComp()!=null?term.getAdjComp():BigDecimal.ZERO;
			case LATE_FEE:    		return term.getAdjLateFee()!=null?term.getAdjLateFee():BigDecimal.ZERO;
			case ADV_SETTLE_FEE:    return term.getAdjPreFee()!=null?term.getAdjPreFee():BigDecimal.ZERO;
			case AMC_FEE:           return term.getAdjAmcFee()!=null?term.getAdjAmcFee():BigDecimal.ZERO;
			default:
				return BigDecimal.ZERO;
		}
	}

	/**
	 * <p>获取期供上优惠金额</p>
	 * @author Zcoup
	 * @param term
	 * @param bnp
	 * @return
	 */
	public BigDecimal getTermCoupAmt(ClsTerm term, String bnp) {
		switch (bnp) {
			case PRINCIPAL:         return term.getCoupPrin() != null ? term.getCoupPrin() : BigDecimal.ZERO;
			case INTEREST:          return term.getCoupInt() != null ? term.getCoupInt() : BigDecimal.ZERO;
			case GUARANTEE_FEE:     return term.getCoupGuarFee() !=null ? term.getCoupGuarFee() : BigDecimal.ZERO;
			case AMC_FEE:           return term.getCoupAmcFee() !=null ? term.getCoupAmcFee() : BigDecimal.ZERO;
			default:
				return BigDecimal.ZERO;
		}
	}

	/**
	 * 分期余额成分平衡检查
	 * 1. 原始应还 = 应还 + 优惠 + 调整
	 * 2. 应还 = 已还 + 未还 + 已退 - 溢缴
	 * @param term
	 * @param bnps
	 * @return
	 */
	public boolean termBnpAmtCheck(ClsTerm term, String... bnps) {
		if (bnps != null && bnps.length > 0) {
			for (String bnp : bnps) {
				BigDecimal termOrigAmt = this.getTermOrigAmt(term, bnp);
				BigDecimal termSchdTotAmt = this.getTermSchdTotAmt(term, bnp);
				BigDecimal termCoupAmt = this.getTermCoupAmt(term, bnp);
				BigDecimal termAdjAmt = this.getTermAdjAmt(term, bnp);
				if (termOrigAmt.compareTo(MathUtil.add(termSchdTotAmt, termCoupAmt, termAdjAmt)) != 0) {
					logger.warn("termAmtCheck term {} termOrigAmt {} not equals termSchdTotAmt {} add termCoupAmt {}", term.getTermId(), termOrigAmt, termSchdTotAmt, termCoupAmt);
					return false;
				}
				BigDecimal addValue = MathUtil.subtract(MathUtil.add(this.getPaidBnpBal(term, null, bnp), this.getTermUnpaidAmt(term, bnp), this.getTermRefundAmt(term, bnp)), PRINCIPAL.equals(bnp) ? term.getReturnDepositBal() : BigDecimal.ZERO);
				if (termSchdTotAmt.compareTo(addValue) != 0) {
					logger.warn("termAmtCheck term {} termSchdTotAmt {} not equals addValue {}", term.getTermId(), termSchdTotAmt, addValue);
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * 分期余额成分平衡检查
	 * 1. 总优惠 = 优惠本金 + 优惠利息 + 优惠担保费 + 优化资产管理咨询费
	 * @param term
	 * @return
	 */
	public boolean termAmtCheck(ClsTerm term) {
		if (MathUtil.val(term.getCoupAmt()).compareTo(MathUtil.add(term.getCoupPrin(), term.getCoupInt(), term.getCoupGuarFee(), term.getCoupAmcFee())) != 0) {
			logger.warn("termAmtCheck term {} coupAmt inconformity", term.getTermId());
			return false;
		}
		return true;
	}
	
	/**
	 * 获取bnp的key-中文
	 * 
	 * @param product
	 * @return
	 */
	public Map<String, String> getBnpNameMap(Product product){
		Map<String, String> bnpNameMap = BucketConstants.bnpNameMap;
		bnpNameMap.putAll(product.serviceFeeDeclare);
		return bnpNameMap;
	}
	
	/**
	 * 获取bnp的key-中文
	 * 
	 * @param productCd
	 * @return
	 */
	public Map<String, String> getBnpNameMap(String productCd){
		Product product = paramManager.loadProduct(productCd);
		return getBnpNameMap(product);
	}
	
	/**
	 * 根据bnp获取bnpType，自定义费用为本身
	 * @param bnp
	 * @return
	 */
	public String getBnpType(String bnp) {
		String bnpType = bnpMapping.get(bnp);
		if (StringUtils.isBlank(bnpType)) {
			bnpType = bnp;
		}
		return bnpType;
	}

	/**
	 * <p>获取期供扩展信息获得应返现金额</p>
	 * @author Zcoup
	 * @param clsTermExt
	 * @param bnp
	 * @return
	 */
	public BigDecimal getTermSchdRebateAmt(ClsTermExt clsTermExt, String bnp) {
		switch (bnp) {
			case PRINCIPAL:         return Optional.ofNullable(clsTermExt.getSchdTotalRebatePrin()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			case INTEREST:          return Optional.ofNullable(clsTermExt.getSchdTotalRebateInt()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			case GUARANTEE_FEE:     return Optional.ofNullable(clsTermExt.getSchdTotalRebateGuarFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			case ADV_SETTLE_FEE:    return Optional.ofNullable(clsTermExt.getSchdTotalRebatePreFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			case AMC_FEE:           return Optional.ofNullable(clsTermExt.getSchdTotalRebateAmcFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			default:
				return BigDecimal.ZERO;
		}
	}

	/**
	 * <p>获取期供扩展信息获得已返现金额</p>
	 * @author Zcoup
	 * @param clsTermExt
	 * @param bnp
	 * @return
	 */
	public BigDecimal getTermRebatedAmt(ClsTermExt clsTermExt, String bnp) {
		switch (bnp) {
			case PRINCIPAL:         return Optional.ofNullable(clsTermExt.getRebatedPrin()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			case INTEREST:          return Optional.ofNullable(clsTermExt.getRebatedInt()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			case GUARANTEE_FEE:     return Optional.ofNullable(clsTermExt.getRebatedGuarFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			case ADV_SETTLE_FEE:    return Optional.ofNullable(clsTermExt.getRebatedPreFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			case AMC_FEE:           return Optional.ofNullable(clsTermExt.getRebatedAmcFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			default:
				return BigDecimal.ZERO;
		}
	}

	/**
	 * <p>获取期供扩展信息获得未返现金额</p>
	 * @author Zcoup
	 * @param clsTermExt
	 * @param bnp
	 * @return
	 */
	public BigDecimal getTermLeftRebateAmt(ClsTermExt clsTermExt, String bnp) {
		switch (bnp) {
			case PRINCIPAL:         return Optional.ofNullable(clsTermExt.getSchdTotalRebatePrin()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO).subtract(Optional.ofNullable(clsTermExt.getRebatedPrin()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO));
			case INTEREST:          return Optional.ofNullable(clsTermExt.getSchdTotalRebateInt()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO).subtract(Optional.ofNullable(clsTermExt.getRebatedInt()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO));
			case GUARANTEE_FEE:     return Optional.ofNullable(clsTermExt.getSchdTotalRebateGuarFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO).subtract(Optional.ofNullable(clsTermExt.getRebatedGuarFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO));
			case ADV_SETTLE_FEE:    return Optional.ofNullable(clsTermExt.getSchdTotalRebatePreFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO).subtract(Optional.ofNullable(clsTermExt.getRebatedPreFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO));
			case AMC_FEE:           return Optional.ofNullable(clsTermExt.getSchdTotalRebateAmcFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO).subtract(Optional.ofNullable(clsTermExt.getRebatedAmcFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO));
			default:
				return BigDecimal.ZERO;
		}
	}

	/**
	 * <p>获取期供扩展信息获得应返现金额</p>
	 * @author Zcoup
	 * @param clsTermExt
	 * @param bnp
	 * @return
	 */
	public BigDecimal getTermOrigRebateAmt(ClsTermExt clsTermExt, String bnp) {
		switch (bnp) {
			case PRINCIPAL:         return Optional.ofNullable(clsTermExt.getOriginRebatePrin()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			case INTEREST:          return Optional.ofNullable(clsTermExt.getOriginRebateInt()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			case GUARANTEE_FEE:     return Optional.ofNullable(clsTermExt.getOriginRebateGuarFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			case ADV_SETTLE_FEE:    return Optional.ofNullable(clsTermExt.getOriginRebatePreFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			case AMC_FEE:           return Optional.ofNullable(clsTermExt.getOriginRebateAmcFee()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
			default:
				return BigDecimal.ZERO;
		}
	}

	/**
	 * 订单查询设值子成分
	 *
	 * @param clsTermExt 分期扩展对象
	 * @param bnpCode    余额子成分类型
	 * @return 子成分查询对象
	 */
	public LoanSubBnpNewItem getLoanSubBnoItem(ClsTermExt clsTermExt, String bnpCode) {
		LoanSubBnpNewItem loanBnpItem = new LoanSubBnpNewItem();
		loanBnpItem.setBnpType(bnpCode);
		loanBnpItem.setBnpName(bnpNameMap.get(bnpCode));
		switch (bnpCode) {
			case GUARANTEE_FEE_IN:
				loanBnpItem.setSchdAmt(ObjectUtils.defaultIfNull(clsTermExt.getSchdGuaranteeFeeIn(), 0));
				loanBnpItem.setSchdTotAmt(ObjectUtils.defaultIfNull(clsTermExt.getSchdTotalGuarFeeIn(), 0));
				loanBnpItem.setUnpaidAmt(ObjectUtils.defaultIfNull(clsTermExt.getUnpaidGuarFeeIn(), 0));
				loanBnpItem.setAdjAmt(ObjectUtils.defaultIfNull(clsTermExt.getAdjGuarFeeIn(), 0));
				loanBnpItem.setPaidAmt(ObjectUtils.defaultIfNull(clsTermExt.getPaidGuaranteeFeeIn(), 0));
				loanBnpItem.setOrigSchdAmt(ObjectUtils.defaultIfNull(clsTermExt.getOrigSchdGuarFeeIn(), 0));
				loanBnpItem.setCouponAmt(ObjectUtils.defaultIfNull(clsTermExt.getCoupGuarFeeIn(), 0));
				break;
			case GUARANTEE_FEE_OUT:
				loanBnpItem.setSchdAmt(ObjectUtils.defaultIfNull(clsTermExt.getSchdGuaranteeFeeOut(), 0));
				loanBnpItem.setSchdTotAmt(ObjectUtils.defaultIfNull(clsTermExt.getSchdTotalGuarFeeOut(), 0));
				loanBnpItem.setUnpaidAmt(ObjectUtils.defaultIfNull(clsTermExt.getUnpaidGuarFeeOut(), 0));
				loanBnpItem.setAdjAmt(ObjectUtils.defaultIfNull(clsTermExt.getAdjGuarFeeOut(), 0));
				loanBnpItem.setPaidAmt(ObjectUtils.defaultIfNull(clsTermExt.getPaidGuaranteeFeeOut(), 0));
				loanBnpItem.setOrigSchdAmt(ObjectUtils.defaultIfNull(clsTermExt.getOrigSchdGuarFeeOut(), 0));
				loanBnpItem.setCouponAmt(ObjectUtils.defaultIfNull(clsTermExt.getCoupGuarFeeOut(), 0));
				break;
			default:
				throw new ProcessException(RespCode.E_001.name(), BNP_ERROR + bnpCode);
		}
		return loanBnpItem;
	}
}
