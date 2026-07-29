package cn.sunline.cls.base.service.comm;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.base.facility.constants.Constants.TERM_FEE_SPLIT;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.Lists;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanBnpItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.TrialScheduleFee;
import cn.sunline.cls.base.service.api.comm.loan.proto.TrialScheduleItem;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.ServiceFeeDef;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.yer.dictionary.enums.RespCode;
/**
 * 试算公共服务
 * @author liruilin
 *
 */
@Service
public class TrialService {
	public Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private TermManager termManager;
	
	/**
	 * 加载试算loanReg
	 * @param info
	 * @return
	 */
	public ClsLoanReg loadLoanReg(LoanInfo info) {
		ClsLoanReg reg  = new ClsLoanReg();
		reg.setRepayMethod(info.getProductSub().repayMethod);
		info.setLoanReg(reg);
		return reg;
	}
	
	/**
	 * 加载试算合同
	 * 目前加载还款试算合同
	 * @param trialAmt
	 * @param info
	 * @return
	 */
	public ClsLoanAcct loadTrialContr(BigDecimal trialAmt, LoanInfo info) {
		ClsLoanAcct contr = new ClsLoanAcct();
		contr.setStmtDay(null);
		contr.setNextStmtDate(null);
		info.setContr(contr);
		return contr;
	}

	/**
	 * 加载试算LoanDef
	 * @param applyAmt
	 * @param loanTerm
	 * @param intRatePeriod
	 * @param baseRate
	 * @param info
	 * @return
	 */
	public ClsLoanDef loadLoanDef(BigDecimal applyAmt, Integer loanTerm, RatePeriod intRatePeriod, BigDecimal baseRate, LoanInfo info) {
		Product product = info.getProduct();
		ProductSub productSub = info.getProductSub();
		
		ClsLoanDef loanDef = new ClsLoanDef();
		loanDef.setWithdrawAmt(applyAmt);
		loanDef.setLoanTerm(loanTerm);
		loanDef.setRepayMethod(productSub.repayMethod);
		
		//基准利率(如果上送就用上送值，否则取产品上)
		if(null != baseRate && null != intRatePeriod){
			loanDef.setIntRate(baseRate);
			loanDef.setIntRatePeriod(intRatePeriod);
		}else{
			loanDef.setIntRate(productSub.interestRate);
			loanDef.setIntRatePeriod(productSub.interestRatePeriod);
		}
		if(loanDef.getIntRate() == null || loanDef.getIntRatePeriod() == null){
			RespCode.E_001.exception("加载还款试算借款定价失败，基准利率和利率单位不能为空");
		}
		
		//罚息利率
		loanDef.setPenRate(productSub.penaltyRate);
		loanDef.setPenRatePeriod(product.penaltyRatePeriod);

		//升档罚息利率
		loanDef.setPenUpRate(productSub.penaltyUpRate);

		//默认挪用罚息利率
		loanDef.setPenPurposeRate(productSub.penaltyPurposeRate);

		//默认复利利率
		loanDef.setCompRate(productSub.compoundRate);
		loanDef.setCompRatePeriod(product.compoundRatePeriod);

		//贷款服务费
		loanDef.setLoanServFeeRate(productSub.loanServFeeDef.serviceFeeRate);	
		loanDef.setLoanServFeeRadix(productSub.loanServFeeDef.serviceFeeRadix);
		loanDef.setLoanServFeeVal(productSub.loanServFeeDef.serviceFeeVal);	
		loanDef.setLoanServFeeMethod(productSub.loanServFeeDef.serviceFeeMethod);	

		//分期服务费
		loanDef.setTermServFeeRate(productSub.termServFeeDef.serviceFeeRate);	
		loanDef.setTermServFeeRadix(productSub.termServFeeDef.serviceFeeRadix);
		loanDef.setTermServFeeVal(productSub.termServFeeDef.serviceFeeVal);	
		loanDef.setTermServFeeMethod(productSub.termServFeeDef.serviceFeeMethod);	

		//担保费
		loanDef.setGuaranteeFeeRate(productSub.guaranteeFeeDef.serviceFeeRate);	
		loanDef.setGuaranteeFeeRadix(productSub.guaranteeFeeDef.serviceFeeRadix);
		loanDef.setGuaranteeFeeVal(productSub.guaranteeFeeDef.serviceFeeVal);	
		loanDef.setGuaranteeFeeMethod(productSub.guaranteeFeeDef.serviceFeeMethod);

		info.setLoanDef(loanDef);
		return loanDef;
	}

	/**
	 * 加载试算LoanFeeDefs
	 * @param info
	 * @return
	 */
	public List<ClsLoanFeeDef> loadLoanFeeDef(LoanInfo info) {
		ProductSub productSub = info.getProductSub();
		List<ClsLoanFeeDef> loanFeeDefs = Lists.newArrayList();
		if(null != productSub.serviceFeeList){
			for (ServiceFeeDef feeDef : productSub.serviceFeeList) {
				ClsLoanFeeDef loanFeeDef = new ClsLoanFeeDef();
				loanFeeDef.setLoanFeeCd(feeDef.serviceFeeCd);
				loanFeeDef.setLoanFeeName(feeDef.serviceFeeName);
				loanFeeDef.setLoanFeeMethod(feeDef.serviceFeeMethod);
				loanFeeDef.setLoanFeeRadix(feeDef.serviceFeeRadix);
				loanFeeDef.setLoanFeeRate(feeDef.serviceFeeRate);
				loanFeeDef.setLoanFeeVal(feeDef.serviceFeeVal);
				loanFeeDefs.add(loanFeeDef);
			}
		}
		info.setLoanFeeDefList(loanFeeDefs);
		return loanFeeDefs;
	}

	/**
	 * 贷后试算剩余还款计划
	 * @param product 产品参数
	 * @param termMap 借据所有期供
	 * @param termFeeMap 借据所有费用
	 */
	public List<TrialScheduleItem> trailNewSchedule(Product product,Map<Integer,ClsTerm> termMap,Map<String, ClsTermFee> termFeeMap,List<ClsLoanFeeDef> feeDefList){
		//重算后还款计划
		List<TrialScheduleItem> newScheduleList = new ArrayList<TrialScheduleItem>();
		
		for(ClsTerm term : termMap.values()){
			//转出计划不参与
			if(term.getTermType().isXfrOut()) continue;
			
			TrialScheduleItem scheItem = new TrialScheduleItem();
			
			List<TrialScheduleFee> feeList = new ArrayList<TrialScheduleFee>();
			
			scheItem.setTermNo(term.getTermNo());
			
			scheItem.setTermTotalAmt(BigDecimal.ZERO);
			
			//已到期的Term取Due
			if(term.getTermStatus().isXfr()){
				//本金
				scheItem.setTermPrin(term.getCtdPrin());
				
				//利息=逾期利息+利息+利息累计
				scheItem.setTermInt(term.getCtdInt().add(term.getCtdIntDelay()).add(term.getAcruInt().setScale(RESULT_SCALE,ROUNDING_MODE)).add(term.getAcruIntDelay().setScale(RESULT_SCALE,ROUNDING_MODE)));
								
				//罚息=罚息+挪用罚息+罚息累计
				setTermFee(scheItem,feeList,BucketConstants.PENALTY,term.getCtdPen().add(term.getAcruPen().setScale(RESULT_SCALE,ROUNDING_MODE)).add(term.getCtdPenPurpose()).add(term.getAcruPenPurpose().setScale(RESULT_SCALE,ROUNDING_MODE)));
				//复利=复利+复利累计
				setTermFee(scheItem,feeList,BucketConstants.COMPOUND,term.getAcruComp().setScale(RESULT_SCALE,ROUNDING_MODE).add(term.getCtdComp()));
				if(null != product.isGuaranteeFee && product.isGuaranteeFee.getBooleanValue()){
					setTermFee(scheItem,feeList,BucketConstants.GUARANTEE_FEE,term.getCtdGuaranteeFee());
				}
				if(null != product.isLateFee && product.isLateFee.getBooleanValue()){
					setTermFee(scheItem,feeList,BucketConstants.LATE_FEE,term.getCtdLateFee());
				}
				if(null != product.isLoanServFee && product.isLoanServFee.getBooleanValue()){
					setTermFee(scheItem,feeList,BucketConstants.LOAN_SERV_FEE,term.getCtdLoanServFee());
				}
				if(null != product.isTermServFee && product.isTermServFee.getBooleanValue()){
					setTermFee(scheItem,feeList,BucketConstants.TERM_SERV_FEE,term.getCtdTermServFee());
				}
				if(null != product.isMulctFee && product.isMulctFee.getBooleanValue()){
					setTermFee(scheItem,feeList,BucketConstants.MULCT_FEE,term.getCtdMulctFee());
				}
				for(ClsLoanFeeDef feeDef : feeDefList){
					String feeCd = feeDef.getLoanFeeCd();
					setTermFee(scheItem,feeList,feeCd,termFeeMap.get(term.getTermNo() + TERM_FEE_SPLIT + feeCd).getCtdFeeAmt());
				}
			}else{
				//未到期的Term取Sche，且无拖欠成分
				scheItem.setTermPrin(term.getSchdPrin());
				scheItem.setTermInt(term.getSchdInt());
				if(product.isGuaranteeFee.getBooleanValue()){
					setTermFee(scheItem,feeList,BucketConstants.GUARANTEE_FEE,term.getSchdGuaranteeFee());
				}
				if(product.isLoanServFee.getBooleanValue()){
					setTermFee(scheItem,feeList,BucketConstants.LOAN_SERV_FEE,term.getSchdLoanServFee());
				}
				if(product.isTermServFee.getBooleanValue()){
					setTermFee(scheItem,feeList,BucketConstants.TERM_SERV_FEE,term.getSchdTermServFee());
				}
				for(ClsLoanFeeDef feeDef : feeDefList){
					String feeCd = feeDef.getLoanFeeCd();
					setTermFee(scheItem,feeList,feeCd,termFeeMap.get(term.getTermNo() + TERM_FEE_SPLIT + feeCd).getSchdFeeAmt());
				}
			}
			scheItem.setTermTotalAmt(scheItem.getTermTotalAmt().add(scheItem.getTermPrin()));
			scheItem.setTermTotalAmt(scheItem.getTermTotalAmt().add(scheItem.getTermInt()));

			scheItem.setTermFeeList(feeList);
			newScheduleList.add(scheItem);
		}
		return newScheduleList;
	}
	
	private void setTermFee(TrialScheduleItem scheItem, List<TrialScheduleFee> feeList, String bucketConstants, BigDecimal amt) {
		if(amt.compareTo(BigDecimal.ZERO) <=0){
			return;
		}
		
		TrialScheduleFee fee = new TrialScheduleFee();
		fee.setFeeCode(bucketConstants);
		fee.setFeeSum(amt);
		feeList.add(fee);
		scheItem.setTermTotalAmt(scheItem.getTermTotalAmt().add(amt));
	}
	
	/**
	 * 返回TermList信息
	 */
	public List<LoanTermItem> makeTermList(LoanInfo info){
		List<LoanTermItem> termList = new ArrayList<LoanTermItem>();
		
		for(ClsTerm term : info.getTermMap().values()){
			LoanTermItem termItem = new LoanTermItem();
			termItem.setTermNo(term.getTermNo().toString());
			termItem.setPmtDueDate(term.getPmtDueDate());
			termItem.setOverDueAmt(termManager.getTermBalWithAcru(term));
			termItem.setTermStatus(term.getTermStatus());
			List<LoanBnpItem> bnpList = new ArrayList<LoanBnpItem>();
			
			//当期本金
			LoanBnpItem ctdPrinItem = new LoanBnpItem();
			ctdPrinItem.setBnpType(BucketConstants.CTD_PRINCIPAL);
			ctdPrinItem.setBnpName("当期本金");
			ctdPrinItem.setOverDueAmt(term.getCtdPrin());
			ctdPrinItem.setSchdAmt(term.getSchdPrin());
			ctdPrinItem.setPaidAmt(term.getPaidPrin());
			ctdPrinItem.setWavAmt(BigDecimal.ZERO);
			bnpList.add(ctdPrinItem);
			
			//当期利息=利息+逾期利息
			LoanBnpItem ctdIntItem = new LoanBnpItem();
			ctdIntItem.setBnpType(BucketConstants.CTD_INTEREST);
			ctdIntItem.setBnpName("当期利息");
			ctdIntItem.setOverDueAmt(term.getCtdInt().add(term.getCtdIntDelay()));
			BigDecimal acruInt = term.getAcruIntDelay().setScale(RESULT_SCALE,ROUNDING_MODE).add(term.getAcruInt().setScale(RESULT_SCALE,ROUNDING_MODE));
			if(term.getGraceDate().after(info.getProcessDate())){
				ctdIntItem.setOverDueAmt(ctdIntItem.getOverDueAmt().add(acruInt));
			}
			//已结转，则取累计利息，否则取还款计划利息
			ctdIntItem.setSchdAmt(term.getTermStatus().isXfr()?term.getTotInt().add(acruInt):term.getSchdInt());
			ctdIntItem.setPaidAmt(term.getPaidInt());
			ctdIntItem.setWavAmt(term.getWavInt());
			bnpList.add(ctdIntItem);
			
			//当期贷款服务费
			LoanBnpItem ctdLoanServFeeItem = new LoanBnpItem();
			ctdLoanServFeeItem.setBnpType(BucketConstants.CTD_LOAN_SERV_FEE);
			ctdLoanServFeeItem.setBnpName("当期贷款服务费");
			ctdLoanServFeeItem.setOverDueAmt(term.getCtdLoanServFee());
			ctdLoanServFeeItem.setSchdAmt(term.getSchdLoanServFee());
			ctdLoanServFeeItem.setPaidAmt(term.getPaidLoanServFee());
			ctdLoanServFeeItem.setWavAmt(term.getWavLoanServFee());
			bnpList.add(ctdLoanServFeeItem);
			
			//当期分期服务费
			LoanBnpItem ctdTermServFeeItem = new LoanBnpItem();
			ctdTermServFeeItem.setBnpType(BucketConstants.CTD_TERM_SERV_FEE);
			ctdTermServFeeItem.setBnpName("当期分期服务费");
			ctdTermServFeeItem.setOverDueAmt(term.getCtdTermServFee());
			ctdTermServFeeItem.setSchdAmt(term.getSchdTermServFee());
			ctdTermServFeeItem.setPaidAmt(term.getPaidTermServFee());
			ctdTermServFeeItem.setWavAmt(term.getWavTermServFee());
			bnpList.add(ctdTermServFeeItem);
			
			//当期担保费
			LoanBnpItem ctdGuaranteeFeeItem = new LoanBnpItem();
			ctdGuaranteeFeeItem.setBnpType(BucketConstants.CTD_GUARANTEE_FEE);
			ctdGuaranteeFeeItem.setBnpName("当期担保费");
			ctdGuaranteeFeeItem.setOverDueAmt(term.getCtdGuaranteeFee());
			ctdGuaranteeFeeItem.setSchdAmt(term.getSchdGuaranteeFee());
			ctdGuaranteeFeeItem.setPaidAmt(term.getPaidGuaranteeFee());
			ctdGuaranteeFeeItem.setWavAmt(term.getWavGuaranteeFee());
			bnpList.add(ctdGuaranteeFeeItem);
			
			//当期罚息
			LoanBnpItem ctdPenItem = new LoanBnpItem();
			ctdPenItem.setBnpType(BucketConstants.CTD_PENALTY);
			ctdPenItem.setBnpName("当期罚息");
			ctdPenItem.setOverDueAmt(term.getCtdPen());
			if(term.getGraceDate().after(info.getProcessDate())){
				ctdPenItem.setOverDueAmt(ctdPenItem.getOverDueAmt().add(term.getAcruPen().setScale(RESULT_SCALE,ROUNDING_MODE)));
			}
			//应还利息取累计
			ctdPenItem.setSchdAmt(term.getTotPen());
			ctdPenItem.setPaidAmt(term.getPaidPen());
			ctdPenItem.setWavAmt(term.getWavPen());
			bnpList.add(ctdPenItem);
			
			//当期罚金
			LoanBnpItem ctdMulctFeeItem = new LoanBnpItem();
			ctdMulctFeeItem.setBnpType(BucketConstants.CTD_MULCT_FEE);
			ctdMulctFeeItem.setBnpName("当期罚金");
			ctdMulctFeeItem.setOverDueAmt(term.getCtdMulctFee());
			ctdMulctFeeItem.setPaidAmt(term.getPaidMulctFee());
			ctdMulctFeeItem.setWavAmt(term.getWavMulctFee());
			ctdMulctFeeItem.setSchdAmt(term.getTotMulctFee());
			bnpList.add(ctdMulctFeeItem);
			
			//当期滞纳金
			LoanBnpItem ctdLateFeeItem = new LoanBnpItem();
			ctdLateFeeItem.setBnpType(BucketConstants.CTD_LATE_FEE);
			ctdLateFeeItem.setBnpName("当期滞纳金");
			ctdLateFeeItem.setOverDueAmt(term.getCtdLateFee());
			ctdLateFeeItem.setPaidAmt(term.getPaidLateFee());
			ctdLateFeeItem.setWavAmt(term.getWavLateFee());
			ctdLateFeeItem.setSchdAmt(term.getTotLateFee());
			bnpList.add(ctdLateFeeItem);
			
			//当期手续费
			LoanBnpItem ctdTxnFeeItem = new LoanBnpItem();
			ctdTxnFeeItem.setBnpType(BucketConstants.CTD_TXN_FEE);
			ctdTxnFeeItem.setBnpName("当期手续费");
			ctdTxnFeeItem.setOverDueAmt(term.getCtdTxnFee());
			ctdTxnFeeItem.setPaidAmt(term.getPaidTxnFee());
			ctdTxnFeeItem.setWavAmt(term.getWavTxnFee());
			ctdTxnFeeItem.setSchdAmt(term.getTotTxnFee());
			bnpList.add(ctdTxnFeeItem);
			
			for(ClsLoanFeeDef feeDef : info.getLoanFeeDefList()){
				ClsTermFee termFee = info.getTermFeeMap().get(term.getTermNo()+TERM_FEE_SPLIT+feeDef.getLoanFeeCd());
				LoanBnpItem bnpItem = new LoanBnpItem();
				bnpItem.setBnpType(termFee.getLoanFeeCd());
				bnpItem.setBnpName(termFee.getLoanFeeName());
				bnpItem.setOverDueAmt(termFee.getCtdFeeAmt());
				bnpItem.setSchdAmt(termFee.getSchdFeeAmt());
				bnpItem.setPaidAmt(termFee.getPaidFeeAmt());
				bnpItem.setWavAmt(termFee.getWavFeeAmt());
				bnpList.add(bnpItem);
			}
			
			termItem.setBnpList(bnpList);
			
			termList.add(termItem);
		}
		
		return termList;
	}
}
