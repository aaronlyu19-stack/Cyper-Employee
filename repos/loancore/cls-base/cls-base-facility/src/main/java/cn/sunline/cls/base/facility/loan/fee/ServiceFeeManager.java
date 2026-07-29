package cn.sunline.cls.base.facility.loan.fee;

import cn.sunline.cls.base.facility.constants.ReadMe;
import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;

import static cn.sunline.cls.base.facility.constants.Constants.*;
import static cn.sunline.cls.param.constants.BucketConstants.*;

/**
 * 服务费管理者
 *
 * @author yuyang
 * @see {@link ReadMe}
 */
@Component
public class ServiceFeeManager {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private TermManager termManager;
	@Autowired
	private BnpManager bnpManager;
	@Autowired
	private TxnManager txnManager;

	@PersistenceContext(unitName = "default")
	private EntityManager em;


	/**
	 * 应收服务费登记
	 *
	 * @param info
	 * @param term
	 * @param loanFeeDef
	 * @param serviceFeeCd
	 * @param days
	 * @param balSheet
	 * @param isTrial
	 * @param isXfr
	 * @return
	 */
	public BigDecimal setSchdServFee(LoanInfo info, ClsTerm term, ClsLoanFeeDef loanFeeDef, String serviceFeeCd, Integer days, BalSheet balSheet, boolean isTrial, boolean isXfr) {
		BigDecimal servFeeAmt = BigDecimal.ZERO;
		// 产品是否收取服务费
		if (!isServFeeProduct(serviceFeeCd, info.getProduct())) {
			return servFeeAmt;
		}

		ClsLoanDef loanDef = info.getLoanDef();
		LoanFeeMethod servFeeMethod = getServFeeMethod(serviceFeeCd, loanDef, loanFeeDef);
		if (servFeeMethod.charge(term.getTermNo())) {
			// 获取服务费基数
			BucketRadix radix = getBucketRadix(serviceFeeCd, info.getLoanDef(), loanFeeDef);

			if (!radix.isSupport(servFeeMethod)) {
				throw new ProcessException("服务费[" + serviceFeeCd + "]基数[" + radix + "]不支持费用收取方式[" + servFeeMethod + "]");
			}

			BigDecimal radixAmt = RadixUtils.getRadixAmt(radix, info.getLoan(), term);
			servFeeAmt = calcServiceFeeAmt(serviceFeeCd, radixAmt, days, info.getProduct().cycleTypeMap.get(loanDef.getRepayMethod()), loanDef, loanFeeDef);
		}

		//费用入账
		if (loanFeeDef == null) {
			// 固定服务费
			if (servFeeAmt.compareTo(BigDecimal.ZERO) > 0) {
				// 更新应还
				bnpManager.setSchdServFeeBal(info.getLoan(), term, null, serviceFeeCd, servFeeAmt);
			}
			// 交易
			if (!isTrial) {
				if (isXfr) {
					txnManager.postingTxn(info, info.getOrder(), term, getServFeeTxnCode(serviceFeeCd), servFeeAmt);
				}
			}
		}
		//自定义费用入账
		else {
			// 自定义服务费
			ClsTermFee termFee = termManager.newTermFee(term, loanFeeDef.getLoanFeeCd(), loanFeeDef.getLoanFeeName(), servFeeAmt);
			info.getTermFeeMap().put(termManager.getTermFeeKey(term.getTermNo(), loanFeeDef.getLoanFeeCd()), termFee);
			if (servFeeAmt.compareTo(BigDecimal.ZERO) > 0) {
				// 更新应还
				bnpManager.setSchdServFeeBal(info.getLoan(), term, termFee, serviceFeeCd, servFeeAmt);
			}
			// 交易
			if (!isTrial) {
				em.persist(termFee);
				//结转入账
				if (isXfr) {
					txnManager.postingTxn(info, TxnCode.G511, servFeeAmt, term, termFee);
				}
			}
		}

		if (servFeeAmt.compareTo(BigDecimal.ZERO) > 0) {
			logger.debug("第[{}]期余额成分[{}]应还金额[{}]", term.getTermNo(), serviceFeeCd, servFeeAmt);
		}
		return servFeeAmt;
	}

	/**
	 * 应收服务费登记
	 *
	 * @param info
	 * @param term
	 * @param loanFeeDef
	 * @param serviceFeeCd
	 * @param balSheet
	 * @param isTrial
	 * @param isXfr
	 * @return
	 */
	public BigDecimal setSchdServFee(LoanInfo info, ClsTerm term, ClsLoanFeeDef loanFeeDef, String serviceFeeCd, BalSheet balSheet, boolean isTrial, boolean isXfr) {
		return this.setSchdServFee(info, term, loanFeeDef, serviceFeeCd, null, balSheet, isTrial, isXfr);
	}


	public BigDecimal calcServiceFeeAmt(String serviceFeeCd, BigDecimal radixAmt, Integer days, CycleType cycleType, ClsLoanDef loanDef, ClsLoanFeeDef loanFeeDef) {
		BigDecimal servFeeAmt;
		BigDecimal rate = getServFeeRate(serviceFeeCd, loanDef, loanFeeDef);
		BigDecimal val = getServFeeVal(serviceFeeCd, loanDef, loanFeeDef);

		if (days == null) {
			servFeeAmt = radixAmt.multiply(rate).add(val).setScale(RESULT_SCALE, ROUNDING_MODE);
		} else {
			BigDecimal dayRate = Calculator.calcDayIntRt(rate, cycleType.getRatePeriod()).divide(BigDecimal.valueOf(loanDef.getCycleInterval()), CALC_SCALE, ROUNDING_MODE);//日费率
			BigDecimal dayVal = Calculator.calcDayIntRt(val, cycleType.getRatePeriod()).divide(BigDecimal.valueOf(loanDef.getCycleInterval()), CALC_SCALE, ROUNDING_MODE);//日费额
			servFeeAmt = radixAmt.multiply(dayRate).multiply(BigDecimal.valueOf(days)).add(dayVal.multiply(BigDecimal.valueOf(days))).setScale(RESULT_SCALE, ROUNDING_MODE);
		}
		return servFeeAmt;
	}

	public BigDecimal calcServiceFeeAmt(String serviceFeeCd, BigDecimal radixAmt, ClsLoanDef loanDef, ClsLoanFeeDef loanFeeDef) {
		return this.calcServiceFeeAmt(serviceFeeCd, radixAmt, null, null, loanDef, loanFeeDef);
	}

	private TxnCode getServFeeTxnCode(String serviceFeeCd) {
		if (serviceFeeCd.equals(LOAN_SERV_FEE)) {
			return TxnCode.G521;
		} else if (serviceFeeCd.equals(TERM_SERV_FEE)) {
			return TxnCode.G531;
		}
//		else if (serviceFeeCd.equals(GUARANTEE_FEE)) {
//			return TxnCode.G541;
//		}
		throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "；无效结转费用类型[" + serviceFeeCd + "]");
	}

	/**
	 * 是否支持服务费收取
	 *
	 * @param serviceFeeCd
	 * @param product
	 * @return
	 */
	public boolean isServFeeProduct(String serviceFeeCd, Product product) {
		switch (serviceFeeCd) {
			case LOAN_SERV_FEE:
				return null == product.isLoanServFee ? false : product.isLoanServFee.getBooleanValue();
			case TERM_SERV_FEE:
				return null == product.isTermServFee ? false : product.isTermServFee.getBooleanValue();
			case GUARANTEE_FEE:
				return null == product.isGuaranteeFee ? false : product.isGuaranteeFee.getBooleanValue();
			default:
				return false;
		}
	}

	/**
	 * 获取服务费基数
	 *
	 * @param serviceFeeCd
	 * @param loanDef
	 * @param loanFeeDef
	 * @return
	 */
	public BucketRadix getBucketRadix(String serviceFeeCd, ClsLoanDef loanDef, ClsLoanFeeDef loanFeeDef) {
		switch (serviceFeeCd) {
			case LOAN_SERV_FEE:
				return loanDef.getLoanServFeeRadix();
			case TERM_SERV_FEE:
				return loanDef.getTermServFeeRadix();
			case GUARANTEE_FEE:
				return loanDef.getGuaranteeFeeRadix();
			default:
				return loanFeeDef.getLoanFeeRadix();
		}
	}

	/**
	 * 获取服务费收取方式
	 *
	 * @param serviceFeeCd
	 * @param loanDef
	 * @param loanFeeDef
	 * @return
	 */
	public LoanFeeMethod getServFeeMethod(String serviceFeeCd, ClsLoanDef loanDef, ClsLoanFeeDef loanFeeDef) {
		switch (serviceFeeCd) {
			case LOAN_SERV_FEE:
				return loanDef.getLoanServFeeMethod();
			case TERM_SERV_FEE:
				return loanDef.getTermServFeeMethod();
			case GUARANTEE_FEE:
				return loanDef.getGuaranteeFeeMethod();
			default:
				return loanFeeDef.getLoanFeeMethod();
		}
	}

	/**
	 * 获取服务费率
	 *
	 * @param serviceFeeCd
	 * @param loanDef
	 * @param loanFeeDef
	 * @return
	 */
	private BigDecimal getServFeeRate(String serviceFeeCd, ClsLoanDef loanDef, ClsLoanFeeDef loanFeeDef) {
		switch (serviceFeeCd) {
			case LOAN_SERV_FEE:
				return loanDef.getLoanServFeeRate();
			case TERM_SERV_FEE:
				return loanDef.getTermServFeeRate();
			case GUARANTEE_FEE:
				return loanDef.getGuaranteeFeeRate();
			default:
				return loanFeeDef.getLoanFeeRate();
		}
	}

	/**
	 * 获取服务附加费
	 *
	 * @param serviceFeeCd
	 * @param loanDef
	 * @param loanFeeDef
	 * @return
	 */
	private BigDecimal getServFeeVal(String serviceFeeCd, ClsLoanDef loanDef, ClsLoanFeeDef loanFeeDef) {
		switch (serviceFeeCd) {
			case LOAN_SERV_FEE:
				return loanDef.getLoanServFeeVal();
			case TERM_SERV_FEE:
				return loanDef.getTermServFeeVal();
			case GUARANTEE_FEE:
				return loanDef.getGuaranteeFeeVal();
			default:
				return loanFeeDef.getLoanFeeVal();
		}
	}

	/**
	 * 获取服务费交易码
	 *
	 * @param bnpType
	 * @return
	 */
	public TxnCode getSingleServFeeTxnCode(String bnpType) {
		switch (bnpType) {
			case LOAN_SERV_FEE:
				return TxnCode.G912;
			case TERM_SERV_FEE:
				return TxnCode.G913;
			case GUARANTEE_FEE:
				return TxnCode.G914;
			default:
				return TxnCode.G911;
		}
	}

}
