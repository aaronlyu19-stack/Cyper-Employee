package cn.sunline.cls.base.facility.loan.action.term;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.param.constants.BucketConstants.servFeeList;

import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.loan.action.term.BuildInfo;
import cn.sunline.cls.base.facility.loan.action.term.BuildInfo4Calc;
import cn.sunline.cls.base.facility.loan.action.term.ITermBuilder;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.loan.fee.ServiceFeeManager;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.TermType;
import cn.sunline.common.KC;

/**
 * 等额本息
 * 
 *  公式1: 月还款额 ＝ 贷款额×月利率×(1+月利率)^总月数/[(1+月利率)^总月数-1]
 *  公式2: 第n个月应还本金 = 贷款额×月利率(1+月利率)^(第n月-1)/[(1+月利率)^总月数-1]
 *  公式3: 第n个月应还利息 = 月还款额-第n个月应还本金
 *  
 * @author yuyang
 */
@Service("termBuilderAI")
public class TermBuilderAI implements ITermBuilder {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ServiceFeeManager serviceFeeManager;
	@Autowired
	private TermManager termManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	public void build(LoanInfo info, BuildInfo build, boolean isTrial) {
		logger.debug("等额本息:{}", build);
		BuildInfo4Calc buildInfo = (BuildInfo4Calc)build;
		ClsLoan loan = info.getLoan();
		Product product = info.getProduct();
		
		BigDecimal prin = buildInfo.getPrin();
		if(KcNumberUtils.leZero(prin)) {
			logger.debug("重算还款计划，本金为0，不生成还款计划");
			return;
		}
		
		BigDecimal remainPrin = prin;
		BigDecimal currMonthPrin = BigDecimal.ZERO;//当期本金
		BigDecimal currMonthInt = BigDecimal.ZERO;//当期利息
		
		// 计算期供
		BigDecimal monthIntRt = Calculator.calcMonthIntRt(buildInfo.getRate(), buildInfo.getRatePeriod());//月利率 
		BigDecimal monthPmt = this.calcMonthPmt(prin, monthIntRt, buildInfo.getAddTerms());//每月应还款额
		
		Date nextCycleDate = null;

		for(int i = 1; i <= buildInfo.getAddTerms(); i++){
			if(i == 1){
				// 首期处理
				nextCycleDate = buildInfo.getFirstCycleDate();
				
				currMonthPrin = this.calcTermPrin(prin, monthIntRt, buildInfo.getAddTerms(), 1);
				remainPrin = remainPrin.subtract(currMonthPrin);
				
				// 整月利息计算
				if(KC.date.isSameDay(buildInfo.getBeginDate(), nextCycleDate)){
					currMonthInt = monthPmt.subtract(currMonthPrin);
				}
				// 非整月利息计算
				else{
					BigDecimal dayIntRt = Calculator.calcDayIntRt(buildInfo.getRate(), buildInfo.getRatePeriod());
					currMonthInt = prin.multiply(dayIntRt).multiply(BigDecimal.valueOf(KC.date.daysBetween(buildInfo.getBeginDate(), nextCycleDate))).setScale(RESULT_SCALE, ROUNDING_MODE);
				}
			} else if(i == buildInfo.getAddTerms()){
				// 末期处理
				nextCycleDate = DateUtils.getNextCycleDate(nextCycleDate, product, info.getLoanReg().getRepayMethod(), loan.getCycleInterval());
				
				currMonthPrin = remainPrin;
				remainPrin = BigDecimal.ZERO;
				
				currMonthInt = monthPmt.subtract(currMonthPrin);
			} else{
				// 往期处理
				nextCycleDate = DateUtils.getNextCycleDate(nextCycleDate, product, info.getLoanReg().getRepayMethod(), loan.getCycleInterval());
				
				currMonthPrin = this.calcTermPrin(prin, monthIntRt, buildInfo.getAddTerms(), i);
				remainPrin = remainPrin.subtract(currMonthPrin);
				
				currMonthInt = monthPmt.subtract(currMonthPrin);
			}
			
			// 当期期供
			ClsTerm term = termManager.newTerm(loan, TermType.Q, nextCycleDate, i + buildInfo.getBeginTermNo() - 1, currMonthPrin, remainPrin, currMonthInt, info.getProcessDate(), product);
			info.getTermMap().put(term.getTermNo(), term);
			if(!isTrial) {
				em.persist(term);
			}
			logger.debug("第[{}]期，本金[{}]，利息[{}]，到期还款日[{}]", term.getTermNo(), term.getSchdPrin(), term.getSchdInt(), KC.date.format(term.getPmtDueDate(),KC.datetimePattern.DATE));
			
			// 期缴服务费
			for (String bnpType : servFeeList) {
				serviceFeeManager.setSchdServFee(info, term, null, bnpType, BalSheet.N, isTrial, false);
			}
			for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
				serviceFeeManager.setSchdServFee(info, term, loanFeeDef, loanFeeDef.getLoanFeeCd(), BalSheet.N, isTrial,false);
			}
		}
	}
		
	/**
	 * 计算每期应还款额(月为单位)
	 *  月还款额 ＝ 贷款本金*月利率*(1+月利率)^总月数/[(1+月利率)^总月数-1]
	 * 
	 * @param loanPrin
	 * @param monthIntRt
	 * @param loanTerm
	 * @return
	 */
	private BigDecimal calcMonthPmt(BigDecimal loanPrin, BigDecimal monthIntRt, Integer loanTerm) {
		BigDecimal j = (monthIntRt.add(BigDecimal.ONE)).pow(loanTerm);
		if (monthIntRt.compareTo(BigDecimal.ZERO)==0) {
			return loanPrin.divide(new BigDecimal(loanTerm.intValue()), RESULT_SCALE, ROUNDING_MODE);
		}else {
			return loanPrin.multiply(monthIntRt).multiply(j).divide(j.subtract(BigDecimal.ONE), RESULT_SCALE, ROUNDING_MODE);
		}
	}
	
	/**
	 * 计算每期应还本金(月为单位)
	 *  第n个月应还本金 = 贷款额*月利率(1+月利率)^(第n月-1)/[(1+月利率)^总月数-1]
	 * 
	 * @param loanPrin
	 * @param monthIntRt
	 * @param loanTerm
	 * @param termNo
	 * @return
	 */
	private BigDecimal calcTermPrin(BigDecimal loanPrin, BigDecimal monthIntRt, Integer loanTerm, Integer termNo) {
		BigDecimal j = (monthIntRt.add(BigDecimal.ONE)).pow(termNo-1);
		BigDecimal k = (monthIntRt.add(BigDecimal.ONE)).pow(loanTerm);
		if (monthIntRt.compareTo(BigDecimal.ZERO)==0) {
			return loanPrin.divide(new BigDecimal(loanTerm.intValue()), RESULT_SCALE, ROUNDING_MODE);
		}else {
			return loanPrin.multiply(monthIntRt).multiply(j).divide(k.subtract(BigDecimal.ONE), RESULT_SCALE, ROUNDING_MODE);
		}
	}
	
}
