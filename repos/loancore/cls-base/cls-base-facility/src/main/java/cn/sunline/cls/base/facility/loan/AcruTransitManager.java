package cn.sunline.cls.base.facility.loan;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.fee.FeeAcruManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.facility.util.KcDateUtils;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.def.loan.fee.LateFeeDef;
import cn.sunline.cls.param.def.loan.fee.MulctFeeDef;
import cn.sunline.cls.param.def.loan.fee.MulctTable;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.param.constants.BucketConstants.*;

@Service
public class AcruTransitManager {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private UnifiedParameterFacility parameterFacility;
	@Autowired
	private TermManager termManager;
	@Autowired
	private BnpManager bnpManager;
	@Autowired
	private FeeAcruManager feeAcruManager;

	/**
	 * 在途计息
	 *
	 * @param info
	 * @param txnDate
	 * @param days
	 */
	public void acruTransitInt(LoanInfo info, String bnp, Date txnDate, int days) {
		switch (bnp) {
			case ACRU_INT:
				break;
			case ACRU_INT_DELAY:
				ClsTerm term = termManager.findLastTermO(info);
				if (term == null) {
					logger.warn("借据[{}]找不到延迟利息入账对应期[{}]，无法利息入账", info.getLoan().getBillNo(), KC.date.truncatedCompareTo(info.getProcessDate(), info.getLoan().getExpireDate(), Calendar.DATE) > 0 ? info.getLoan().getTermNo() : info.getLoan().getTermNo() - 1);
					break;
				}
				this.acruTransit(term, ACRU_INT_DELAY, RadixUtils.getRadixAmt(BucketRadix.CTD_PRIN, info.getLoan(), term), info.getLoan().getIntRate(), info.getLoan().getIntRatePeriod(), days);
				break;
			case ACRU_PEN:
				this.acruTransitPen(info, days);
				break;
			case ACRU_PEN_PURPOSE:
			case ACRU_COMP:
				logger.debug("不支持");
				break;
			case CTD_LATE_FEE:
				this.acruTransitLateFee(info, info.getProductSub().lateFeeDef);
				break;
			case CTD_MULCT_FEE:
				if(info.getProduct().isMulctFee.getBooleanValue()) {   //产品配置收取罚金
					this.acruTransitMulctFee(info, txnDate);
				}
				break;
			default:
				throw new ProcessException("未知的计息类型：" + bnp);
		}
	}

	private BigDecimal calcBaseAmt(LoanInfo info, ClsTerm term, String... baseBnps) {
		BigDecimal baseAmt = BigDecimal.ZERO;
		// 累计计息基数
		for (String baseBnp : baseBnps) {
			baseAmt = baseAmt.add(bnpManager.getDueBnpBal(term, info.getTermFeeMap(), baseBnp));
		}

		if (baseAmt.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
		return baseAmt;
	}

	/**
	 * 累计在途bnp
	 *
	 * @param term
	 * @param bnp
	 * @param baseAmt
	 * @param rate
	 * @param ratePeriod
	 * @param days
	 */
	private void acruTransit(ClsTerm term, String bnp, BigDecimal baseAmt, BigDecimal rate, RatePeriod ratePeriod, int days) {
		if (baseAmt.compareTo(BigDecimal.ZERO) <= 0 || rate.compareTo(BigDecimal.ZERO) <= 0) return;

		// 计算日利率
		BigDecimal dailyRate = Calculator.calcDayIntRt(rate, ratePeriod);

		// 计算累计金额 8位小数
		BigDecimal acruInt = Calculator.calcAcruAmt(baseAmt, dailyRate, days);
	    logger.debug("累计余额成分为{[]}",bnp);
		String transitBnp = transitMap.get(bnp);
		BigDecimal transitAmt = bnpManager.getTransitBnpBal(term, transitBnp).add(acruInt);
		// 存在在途订单 累计在途利息
		logger.info("第[{}]期在途[{}]金额[{}]", term.getTermNo(), transitBnp, transitAmt);
		bnpManager.setTransitBnpBal(term, transitBnp, transitAmt);
	}

	/**
	 * 累计在途罚息
	 *
	 * @param info
	 * @param days
	 */
	private void acruTransitPen(LoanInfo info, int days) {
		// 获取罚息利率
		BigDecimal rate;
		if (info.getLoan().getPenUpDate() == null) {
			rate = info.getLoan().getPenRate();
		} else {
			rate = info.getLoan().getPenUpRate();
			logger.debug("罚息已升档，按照升档罚息利率[{}]计算", rate);
		}
		if (info.getLoan().getRepayMethod() == RepayMethod.AT && info.getLoan().getPenRadix() != BucketRadix.UNPAID_PRIN) {
			RespCode.E_002.exception("随借随还产品只能使用未还本金作为罚息基数");
		}
		switch (info.getLoan().getPenRadix()) {
			case UNPAID_PRIN:
				ClsTerm termO = termManager.findLastTermO(info);
				if (termO == null) {
					logger.warn("借据[{}]找不到罚息入账对应期[{}]，无法罚息入账", info.getLoan().getBillNo(), KC.date.truncatedCompareTo(info.getProcessDate(), info.getLoan().getExpireDate(), Calendar.DATE) > 0 ? info.getLoan().getTermNo() : info.getLoan().getTermNo() - 1);
					break;
				}
				this.acruTransit(termO, ACRU_PEN, RadixUtils.getRadixAmt(info.getLoan().getPenRadix(), info.getLoan(), null), rate, info.getLoan().getPenRatePeriod(), days);
				break;
			case SCHD_PRIN:
			case SCHD_PRIN_INT:
			case CTD_PRIN:
			case CTD_PRIN_INT:
				for (ClsTerm term : info.getTermList()) {
					this.acruTransit(term, ACRU_PEN, RadixUtils.getRadixAmt(info.getLoan().getPenRadix(), info.getLoan(), term), rate, info.getLoan().getPenRatePeriod(), days);
				}
				break;
			case ZERO:
				break;
			default:
				throw new ProcessException(RespCode.E_002.name(), "累计罚息失败，不支持的罚息计息基数" + info.getLoan().getPenRadix());
		}
	}

	/**
	 * 记录滞纳金 需要指定入账的term
	 *
	 * @param info
	 * @param lateFeeDef
	 */
	private void acruTransitLateFee(LoanInfo info, LateFeeDef lateFeeDef) {
		//补偿滞纳金
		ClsLoan loan = info.getLoan();

		for (ClsTerm term : info.getTermList()) {
			// term余额>0，且回溯日期大于0
			if (KcNumberUtils.gtZero(term.getDueBal())) {
				//在途滞纳金
				if (info.getProduct().isLateFee.getBooleanValue() && KcDateUtils.containsDateRightOpen(term.getGraceDate(), info.getRepayReg().getTxnDate(), info.getProcessDate())) {
					BigDecimal radixAmt = RadixUtils.getRadixAmt(lateFeeDef.lateFeeRadix, loan, term);
					BigDecimal lateFeeAmt = radixAmt.multiply(lateFeeDef.lateFeeRate).add(lateFeeDef.lateFeeVal).setScale(RESULT_SCALE, ROUNDING_MODE);
					logger.debug("在途滞纳金金额: " + lateFeeAmt);

					// 滞纳金修正
					if (lateFeeAmt.compareTo(lateFeeDef.maxAmt) > 0) {
						lateFeeAmt = lateFeeDef.maxAmt;
						logger.debug("修正滞纳金最大金额: " + lateFeeAmt);
					} else if (lateFeeAmt.compareTo(lateFeeDef.minAmt) < 0) {
						lateFeeAmt = lateFeeDef.minAmt;
						logger.debug("修正滞纳金最小金额: " + lateFeeAmt);
					}

					// 记录在途滞纳金
					bnpManager.setTransitBnpBal(term, TRANSIT_LATE_FEE, bnpManager.getTransitBnpBal(term, TRANSIT_LATE_FEE).add(lateFeeAmt));
				}
			}
		}
	}

	/**
	 * 记录罚金 需要指定入账的term
	 *
	 * @param info
	 * @param txnDate
	 */
	private void acruTransitMulctFee(LoanInfo info, Date txnDate) {
		ClsLoan loan = info.getLoan();
		ClsTerm term = termManager.findLastTermO(info);
		if (term == null) {
			logger.warn("借据[{}]找不到罚金入账对应期[{}]，无法罚金入账", loan.getBillNo(), KC.date.truncatedCompareTo(info.getProcessDate(), info.getLoan().getExpireDate(), Calendar.DATE) > 0 ? info.getLoan().getTermNo() : info.getLoan().getTermNo() - 1);
			return;
		}
		info.setPostingTerm(term);
		MulctTable mulctTable = parameterFacility.retrieveParameterObject(info.getProductSub().mulctTableCd, MulctTable.class);
		logger.debug("罚金列表为[{}]", info.getProductSub().mulctTableCd);
		int days = feeAcruManager.getOverDueDays(loan, txnDate, mulctTable);
		if (mulctTable.mulctFeeDefMap.containsKey(days)) {
			logger.debug("达到收取在途罚金线: {}", days);
			// 计算罚金
			MulctFeeDef mulctFee = mulctTable.mulctFeeDefMap.get(days);
			BigDecimal radixAmt = RadixUtils.getRadixAmt(mulctTable.mulctFeeRadix, info.getLoan(), term);
			BigDecimal mulctFeeAmt = radixAmt.multiply(mulctFee.mulctFeeRate).add(mulctFee.mulctFeeVal).setScale(RESULT_SCALE, ROUNDING_MODE);
			logger.debug("在途罚金金额: {}", mulctFeeAmt);

			// 记录在途罚金
			bnpManager.setTransitBnpBal(term, TRANSIT_MULCT_FEE, bnpManager.getTransitBnpBal(term, TRANSIT_MULCT_FEE).add(mulctFeeAmt));
		}
	}


}
