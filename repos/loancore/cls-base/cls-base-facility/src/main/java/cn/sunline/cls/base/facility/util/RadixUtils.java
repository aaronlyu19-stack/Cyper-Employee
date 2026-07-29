package cn.sunline.cls.base.facility.util;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.RespCode;

public class RadixUtils {
	public static Logger logger = LoggerFactory.getLogger(RadixUtils.class);

	/**
	 * 获取余额成分基数对应金额
	 * 
	 * @param bucketRadix
	 * @param loan
	 * @param currTerm
	 * @return
	 */
	public static BigDecimal getRadixAmt(BucketRadix bucketRadix, ClsLoan loan, ClsTerm currTerm){
		try {
			switch (bucketRadix) {
			case WITHDRAW_AMT:
				return loan.getWithdrawAmt();
			case LENDING_AMT:
				return loan.getLendingAmt();
			case INIT_PRIN:
				return loan.getLoanPrin().subtract(loan.getReturnAmt()).subtract(loan.getAdvRepayPrin());
			case REMAIN_PRIN:
				return loan.getXfrOutPrin();
			case OVER_DUE_PRIN:
				return loan.getOverDuePrin();
			case UNPAID_PRIN:
				return loan.getXfrOutPrin().add(loan.getOverDuePrin());
			case SCHD_PRIN:
				return currTerm.getSchdPrin();
			case SCHD_PRIN_INT:
				return currTerm.getSchdPrin().add(currTerm.getSchdInt());
			case CTD_PRIN:
				return currTerm.getCtdPrin();
			case CTD_PRIN_INT:
				return currTerm.getCtdPrin().add(currTerm.getCtdInt());
			case CTD_PRIN_INT_FEE:
				return currTerm.getCtdPrin().add(currTerm.getCtdInt()).add(currTerm.getCtdGuaranteeFee()).add(currTerm.getCtdTermFee());
			case ZERO:
				return BigDecimal.ZERO;
			default:
				throw new ProcessException("余额成份基数异常: " +bucketRadix);
			}
		} catch (NullPointerException ne) {
			logger.error("余额成份基数异常: " +bucketRadix, ne);
			throw new ProcessException(RespCode.E_998.name(), "获取费用计算基数金额");
		}
	}
	
	/**
	 * 获取余额成分基数对应金额
	 * 
	 * @param bucketRadix
	 * @param loan
	 * @param termList
	 * @return
	 */
	public static BigDecimal getRadixTotAmt(BucketRadix bucketRadix, ClsLoan loan, List<ClsTerm> termList){
		try {
			switch (bucketRadix) {
			case WITHDRAW_AMT:
				return loan.getWithdrawAmt();
			case INIT_PRIN:
				return loan.getLoanPrin();
			case REMAIN_PRIN:
				return loan.getXfrOutPrin();
			case OVER_DUE_PRIN:
				return loan.getOverDuePrin();
			case UNPAID_PRIN:
				return loan.getXfrOutPrin().add(loan.getOverDuePrin());
			case SCHD_PRIN:
				for(ClsTerm term :termList){
					if(term.getTermNo().intValue()==loan.getTermNo().intValue()){
						return term.getCtdPrin();
					}
				}
			case SCHD_PRIN_INT:
				for(ClsTerm term :termList){
					if(term.getTermNo().intValue()==loan.getTermNo().intValue()){
						return term.getCtdPrin().add(term.getCtdInt());
					}
				}
			case CTD_PRIN:
				for(ClsTerm term :termList){
					if(term.getTermNo().intValue()==loan.getTermNo().intValue()){
						if(term.getTermStatus().isXfr()){
							return term.getCtdPrin();
						}else{
							return term.getSchdPrin();
						}
					}
				}
			case CTD_PRIN_INT:
				for(ClsTerm term :termList){
					if(term.getTermNo().intValue()==loan.getTermNo().intValue()){
						if(term.getTermStatus().isXfr()){
							return term.getCtdPrin().add(term.getCtdInt());
						}else{
							return term.getSchdPrin().add(term.getSchdInt());
						}
					}
				}
			case ZERO:
				return BigDecimal.ZERO;
			default:
				throw new ProcessException("余额成份基数异常: " +bucketRadix);
			}
		} catch (NullPointerException ne) {
			logger.error("余额成份基数异常: " +bucketRadix, ne);
			throw new ProcessException(RespCode.E_998.name(), "获取费用计算基数金额");
		}
	}
}
