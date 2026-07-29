package cn.sunline.cls.base.facility.trial;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.param.constants.BucketConstants.COMPOUND;
import static cn.sunline.cls.param.constants.BucketConstants.GUARANTEE_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.LATE_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.LOAN_SERV_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.MULCT_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.PENALTY;
import static cn.sunline.cls.param.constants.BucketConstants.TERM_SERV_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.servFeeList;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.attach.SettleItem;
import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.fee.ServiceFeeManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanFeeMethod;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * 借据提前结清试算
 * 
 * @author Lisy
 * @date 2017年3月31日
 * @version 1.0 
 */
@Component
public class LoanSettleTrial {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ServiceFeeManager serviceFeeManager;
	@Autowired
	private TermManager termManager;

	/**
	 * 提前结清试算
	 * @param info
	 * @param waiveItem
	 * @param action
	 * @return
	 */
	public LoanSettleTrialItem trial(LoanInfo info,Map<String, BigDecimal> waiveItem,LoanAction action){
		ClsLoan loan = info.getLoan();
		
		LoanSettleTrialItem trialItem = new LoanSettleTrialItem();
		// 初始化-金额
		trialItem.init();
		
		//费用列表，不包括提前结清手续费
		Map<String,BigDecimal> pastFeeMap = new HashMap<String,BigDecimal>();
		
		//发生所在期数
		trialItem.setTermNo(info.getLoan().getTermNo());
		
		// 当天是否账单日
		Boolean isStmtDate = false;

		// 如果是回盘时试算，则按当时日期、利息、费用计算
		if(info.getAttachInfo()!=null){
			SettleItem attachInfo = (SettleItem) info.getAttachInfo();
			isStmtDate = attachInfo.getItem().getIsStmtDate();
			
			logger.debug("支付回盘，使用报盘试算的服务费");
			// 当期费用
			trialItem.setCurrGuaranteeFee(attachInfo.getItem().getCurrGuaranteeFee());
			trialItem.setCurrLoanServFee(attachInfo.getItem().getCurrLoanServFee());
			trialItem.setCurrTermServFee(attachInfo.getItem().getCurrTermServFee());
			trialItem.setCurrCustomFeeMap(attachInfo.getItem().getCurrCustomFeeMap());
			trialItem.setCurrTermInt(attachInfo.getItem().getCurrTermInt());
			
			//利息也应以申请时为准，否则像这种按日计算的成分会出现延迟回盘时金额不一致而无法入账
		}else{
			//否则判断当天是否账单日且当期未还清，如是，则收取当期的费用
			isStmtDate = KC.date.isSameDay(info.getProcessDate(), info.getLoan().getNextCycleDate()) && !info.getCurrTerm().getTermStatus().isEnd();
		}
		trialItem.setIsStmtDate(isStmtDate);
		
		for(ClsTerm term : info.getTermMap().values()){
//			if(info.getCurrTerm() ==null && term.getTermNo() == info.getLoan().getTermNo()) info.setCurrTerm(term);
			//未到期，只收本金、截止到当天的利息
			if(!term.getTermStatus().isXfr()){
				trialItem.setUnStmtPrin(trialItem.getUnStmtPrin().add(term.getSchdPrin()));
				
				// 当期处理 回盘不重算利息、服务费
				if(term.getTermNo().intValue()==info.getLoan().getTermNo().intValue() && info.getAttachInfo() == null){
					trialItem.setTermNo(term.getTermNo());
					// 已计提利息
					trialItem.setCurrTermInt(info.getCurrTerm().getAcctingInt());
					
					//息费直接取当期期供
					switch (info.getProduct().advSettleCurrServFeeInd) {
					case D:
						calcFeeByDays(info, trialItem, term);
						break;
					case A:
						calcAllFee(info, trialItem, term);
						break;
					case C:
						if(isStmtDate) {
							calcAllFee(info, trialItem, term);
						}
						break;
					case U:
						break;
					default:
						RespCode.E_001.exception("提前结清不支持该种当期服务费收取标准");
						break;
					}
				}
				continue;
			}
			
			
			//是否宽限日外
			Boolean afterGraceDate = KC.date.truncatedDateCompareTo(info.getProcessDate(), term.getGraceDate())>0;
			
			//累息型余额成分，取2位小数，因为该成分入账前先结息为2位小数
			//已到期本金
			trialItem.setPastPrin(trialItem.getPastPrin().add(term.getCtdPrin()));
			//已到期利息
			trialItem.setPastInt(trialItem.getPastInt().add(term.getCtdInt()).add(term.getCtdIntDelay()));
			//宽限日外则不免利息累计
			if(afterGraceDate) trialItem.setPastInt(trialItem.getPastInt().add(term.getAcruInt().subtract(term.getTransitInt()).setScale(RESULT_SCALE, ROUNDING_MODE)).add(term.getAcruIntDelay().subtract(term.getTransitIntDelay()).setScale(RESULT_SCALE, ROUNDING_MODE)));
			//复利
			trialItem.setCompound(trialItem.getCompound().add(term.getCtdComp()));
			//宽限日外则不免复利累计
			if(afterGraceDate) trialItem.setCompound(trialItem.getCompound().add(term.getAcruComp().subtract(term.getTransitComp()).setScale(RESULT_SCALE, ROUNDING_MODE)));
			//罚息
			trialItem.setPenalty(trialItem.getPenalty().add(term.getCtdPen()));
			//宽限日外则不免罚息累计
			if(afterGraceDate) trialItem.setPenalty(trialItem.getPenalty().add(term.getAcruPenPurpose().subtract(term.getTransitPenPurpose()).setScale(RESULT_SCALE, ROUNDING_MODE)).add(term.getAcruPen().subtract(term.getTransitPen()).setScale(RESULT_SCALE, ROUNDING_MODE)));
			// 手续费
			trialItem.setPastTxnFee(trialItem.getPastTxnFee().add(term.getCtdTxnFee()));
			// 贷款服务费
			trialItem.setPastLoanServFee(trialItem.getPastLoanServFee().add(term.getCtdLoanServFee()));
			// 分期服务费
			trialItem.setPastTermServFee(trialItem.getPastTermServFee().add(term.getCtdTermServFee()));
			//灵活还款包费用
			trialItem.setPastGuaranteeFee(trialItem.getPastGuaranteeFee().add(term.getCtdGuaranteeFee()));
			//罚金
			trialItem.setMulct(trialItem.getMulct().add(term.getCtdMulctFee().subtract(term.getTransitMulctFee())));
			//滞纳金
			trialItem.setLateFee(trialItem.getLateFee().add(term.getCtdLateFee().subtract(term.getTransitLateFee())));
			//自定义费项
			if(term.getCtdTermFee().compareTo(BigDecimal.ZERO)==0){
				continue;
			}else{
				for(ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
					ClsTermFee termFee = info.getTermFeeMap().get(term.getTermNo() + Constants.TERM_FEE_SPLIT + loanFeeDef.getLoanFeeCd());
					this.getCustomFeeAmt(trialItem,pastFeeMap, termFee.getLoanFeeCd(), termFee.getCtdFeeAmt());
				}
			}
		}
		
		// 获取结清手续费
		ChargeFeeDef settleFeeDef = null;
		if(action == LoanAction.S){
			settleFeeDef = info.getProductSub().advSettleFeeDef;
		}
		if(action == LoanAction.P){
			settleFeeDef = info.getProduct().compenFeeDef;
		}
		//计算结清手续费
		BigDecimal settleTxnFee = RadixUtils.getRadixTotAmt(settleFeeDef.chargeFeeRadix, info.getLoan(),info.getTermList())
				.multiply(settleFeeDef.chargeFeeRate).add(settleFeeDef.chargeFeeVal);
			
		trialItem.setCurrTxnFee(settleTxnFee.setScale(RESULT_SCALE, ROUNDING_MODE));
		trialItem.setFelxReduceAmt(BigDecimal.ZERO);
		// 最后一期交易手续费=0
		if(KC.date.truncatedCompareTo(info.getProcessDate(), loan.getExpireDate(), Calendar.DATE) > 0){
			logger.debug("最后一期交易手续费=0");
			trialItem.setCurrTxnFee(BigDecimal.ZERO);
			trialItem.setFelxReduceAmt(BigDecimal.ZERO);
		}
		
		//到期自定义费用
		trialItem.setPastCustomFeeMap(pastFeeMap);

		trialItem.setDepositBal(info.getLoan().getDepositBal());
		
		// 减免处理
		if(waiveItem != null) {
			for (Entry<String, BigDecimal> entry : waiveItem.entrySet()) {
				BigDecimal waiveAmt = entry.getValue() == null ? BigDecimal.ZERO : entry.getValue();
				switch (entry.getKey()) {
				case PENALTY:
					trialItem.setPenalty(trialItem.getPenalty().subtract(waiveAmt));
					break;
				case COMPOUND:
					trialItem.setCompound(trialItem.getCompound().subtract(waiveAmt));
					break;
				case MULCT_FEE:
					trialItem.setMulct(trialItem.getMulct().subtract(waiveAmt));
					break;
				case LATE_FEE:
					trialItem.setLateFee(trialItem.getLateFee().subtract(waiveAmt));
					break;
				default:
					logger.debug("不支持的减免类型[{}]，不处理", entry.getKey());
					break;
				}
			}
		}

		// 各项成分合计-包含溢缴款计算
		trialItem.calcTotalAmt();
		
		//计算减免息费
		//TODO
		return trialItem;
	}

	private void calcFeeByDays(LoanInfo info, LoanSettleTrialItem trialItem, ClsTerm term) {
		logger.debug("按日收取服务费，处理日期[{}]", info.getProcessDate());
		Map<String,BigDecimal> currFeeMap = new HashMap<String,BigDecimal>();
		trialItem.setCurrCustomFeeMap(currFeeMap);
		
		Date startDate = info.getLoan().getLastCycleDate() == null ? info.getLoan().getSetupDate() : info.getLoan().getLastCycleDate();
		
		// 间隔天数
		int days = KC.date.daysBetween(startDate, info.getProcessDate());
		
		// 期缴服务费
		for (String feeCd : servFeeList) {
			this.calcFee(info, trialItem, term, info.getLoanDef(), null, feeCd, days);
		}
		for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
			this.calcFee(info, trialItem, term, info.getLoanDef(), loanFeeDef, loanFeeDef.getLoanFeeCd(), days);
		}
		
		
	}

	private void calcFee(LoanInfo info, LoanSettleTrialItem trialItem, ClsTerm term, ClsLoanDef loanDef, ClsLoanFeeDef loanFeeDef, String feeCd, int days) {
		BigDecimal feeAmt = BigDecimal.ZERO;
		// 产品是否收取服务费
		if(serviceFeeManager.isServFeeProduct(feeCd, info.getProduct())){
			LoanFeeMethod servFeeMethod = serviceFeeManager.getServFeeMethod(feeCd, loanDef, loanFeeDef);
			
			if(servFeeMethod.charge(term.getTermNo())){
				// 获取服务费基数
				BucketRadix radix = serviceFeeManager.getBucketRadix(feeCd, info.getLoanDef(), loanFeeDef);
				
				if(!radix.isSupport(servFeeMethod)){
					throw new ProcessException("服务费[" + feeCd + "]基数[" + radix + "]不支持费用收取方式[" + servFeeMethod + "]");
				}
				
				BigDecimal radixAmt = RadixUtils.getRadixAmt(radix, info.getLoan(), term);
				feeAmt = serviceFeeManager.calcServiceFeeAmt(feeCd, radixAmt, days, info.getProduct().cycleTypeMap.get(loanDef.getRepayMethod()), loanDef, loanFeeDef);
				logger.debug("[{}]计算金额[{}]", feeCd, feeAmt);
			}
		}
		
		switch (feeCd) {
		case LOAN_SERV_FEE:
			if (feeAmt.compareTo(term.getSchdLoanServFee()) >= 0) {
				feeAmt = term.getSchdLoanServFee();
			}
			trialItem.setCurrLoanServFee(feeAmt);
			
			break;
		case TERM_SERV_FEE:
			if (feeAmt.compareTo(term.getSchdTermServFee()) >= 0) {
				feeAmt = term.getSchdTermServFee();
			}
			trialItem.setCurrTermServFee(feeAmt);
			break;
		case GUARANTEE_FEE:
			if (feeAmt.compareTo(term.getSchdGuaranteeFee()) >= 0) {
				feeAmt = term.getSchdGuaranteeFee();
			}
			trialItem.setCurrGuaranteeFee(feeAmt);
			break;
		default:
			ClsTermFee termFee = info.getTermFeeMap().get(termManager.getTermFeeKey(term.getTermNo(), feeCd));
			if(feeAmt.compareTo(termFee.getSchdFeeAmt()) >= 0) {
				feeAmt = termFee.getSchdFeeAmt();
			}
			this.getCustomFeeAmt(trialItem, trialItem.getCurrCustomFeeMap(), feeCd, feeAmt);
			break;
		}
		
	}

	private void calcAllFee(LoanInfo info, LoanSettleTrialItem trialItem, ClsTerm term) {
		logger.debug("全额收取服务费");
		trialItem.setCurrGuaranteeFee(term.getSchdGuaranteeFee());
		trialItem.setCurrLoanServFee(term.getSchdLoanServFee());
		trialItem.setCurrTermServFee(term.getSchdTermServFee());
		
		trialItem.setTotSettAmt(trialItem.getTotSettAmt()
				.add(trialItem.getCurrGuaranteeFee())
				.add(trialItem.getCurrLoanServFee())
				.add(trialItem.getCurrTermServFee()));
		
		Map<String,BigDecimal> currFeeMap = new HashMap<String,BigDecimal>();
		
		for(ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
			ClsTermFee termFee = info.getTermFeeMap().get(termManager.getTermFeeKey(term.getTermNo(), loanFeeDef.getLoanFeeCd()));
			this.getCustomFeeAmt(trialItem,currFeeMap, termFee.getLoanFeeCd(), termFee.getSchdFeeAmt());
		}
		
		trialItem.setCurrCustomFeeMap(currFeeMap);
	}

	public LoanSettleTrialItem trialCompen(LoanInfo loanInfo){
		ClsLoan loan = loanInfo.getLoan();
		if(KC.date.truncatedCompareTo(loanInfo.getProcessDate(), loan.getExpireDate(), Calendar.DATE) > 0){
			return trialCompenRepayAll(loanInfo);
		}else{
			return trial(loanInfo,null,LoanAction.P);
		}
	}

	/**
	 * 借据全部逾期后代偿使用
	 * @param loanInfo
	 * @return
	 */
	public LoanSettleTrialItem trialCompenRepayAll(LoanInfo loanInfo){
		ClsLoan loan = loanInfo.getLoan();

		// 交易费
		// BigDecimal txnFee = loanManager.calcTxnFee(loanInfo);
		// 折扣后交易费
		// BigDecimal discountTxnFee = loanManager.calcDiscounTxnFee(loanInfo.getProductSub(), loanInfo.getLoan(), loanInfo.getLoanReg(), txnFee);

		LoanSettleTrialItem trial = new LoanSettleTrialItem();
		trial.init();
		trial.setPreCompen(false);
		trial.setTotSettAmt(loan.getOverDueAmt());
		trial.setPastPrin(loan.getOverDuePrin());
		trial.setPastInt(loan.getOverDueInt());
		trial.setPenalty(loan.getOverDuePen());
		trial.setCompound(loan.getOverDueComp());
		trial.setMulct(loan.getOverDueMulctFee());
		trial.setLateFee(loan.getOverDueLateFee());
		trial.setPastTxnFee(loan.getOverDueFee());//自定义费汇总
		trial.setPastLoanServFee(loan.getOverDueLoanServFee());
		trial.setPastGuaranteeFee(loan.getOverDueGuaranteeFee());
		trial.setPastTermServFee(loan.getOverDueTermServFee());
		//trial.put(txnFee,discountTxnFee);// 交易手续费-代偿\结清\展期\缩期
		trial.put(BigDecimal.ZERO,BigDecimal.ZERO);// 最后一期逾期不收取手续费
		trial.calcTotalAmt();
		return trial;
	}

	/**
	 * 计算往期自定义费用并赋值总金额
	 */
	private void getCustomFeeAmt(LoanSettleTrialItem trialItem, Map<String, BigDecimal> feeMap,String bucket,BigDecimal feeAmt) {
		if(feeMap.containsKey(bucket)){
			feeMap.put(bucket,feeMap.get(bucket).add(feeAmt));
		}else{
			feeMap.put(bucket, feeAmt);
		}
		trialItem.setCurrCustomFee(trialItem.getCurrCustomFee().add(feeAmt));
	}
}
