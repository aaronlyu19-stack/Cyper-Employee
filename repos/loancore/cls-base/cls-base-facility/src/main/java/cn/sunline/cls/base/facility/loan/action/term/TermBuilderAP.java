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
 * 等额本金
 * 
 * 公式1: 每月应还本金 = 贷款本金÷还款月数
 * 公式2: 每月应还利息 = 剩余本金×月利率
 * 公式3: 每月月供额 = 每月应还本金+每月应还利息
 * 
 * @author yuyang
 */
@Service("termBuilderAP")
public class TermBuilderAP implements ITermBuilder {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ServiceFeeManager serviceFeeManager;
	@Autowired
	private TermManager termManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	public void build(LoanInfo info, BuildInfo build, boolean isTrial) {
		logger.debug("等额本金:{}", build);
		BuildInfo4Calc buildInfo = (BuildInfo4Calc)build;
		ClsLoan loan = info.getLoan();
		Product product = info.getProduct();
		
		BigDecimal prin = buildInfo.getPrin();
		BigDecimal remainPrin = buildInfo.getPrin();
		
		// 计算期供
		BigDecimal monthIntRt = Calculator.calcMonthIntRt(buildInfo.getRate(), buildInfo.getRatePeriod());//月利率 
		BigDecimal monthPrin = prin.divide(BigDecimal.valueOf(buildInfo.getAddTerms()), RESULT_SCALE, ROUNDING_MODE);//月还本金
		BigDecimal currMonthInt = BigDecimal.ZERO;//当期利息
		
		Date nextCycleDate = null;

		for(int i = 1; i <= buildInfo.getAddTerms(); i++){
			if(i == 1){
				// 首期处理
				nextCycleDate = buildInfo.getFirstCycleDate();
				
				// 整月利息计算
				if(KC.date.isSameDay(buildInfo.getBeginDate(), nextCycleDate)){
					currMonthInt = remainPrin.multiply(monthIntRt).setScale(RESULT_SCALE, ROUNDING_MODE); //月还利息 = 上月末本金金额 * 月利率
				}
				// 非整月利息计算
				else{
					BigDecimal dayIntRt = Calculator.calcDayIntRt(buildInfo.getRate(), buildInfo.getRatePeriod());
					currMonthInt = prin.multiply(dayIntRt).multiply(BigDecimal.valueOf(KC.date.daysBetween(buildInfo.getBeginDate(), nextCycleDate))).setScale(RESULT_SCALE, ROUNDING_MODE);
				}
				
				remainPrin = remainPrin.subtract(monthPrin); //剩余本金 = 上月末本金金额 - 当月本金
			} else if(i == buildInfo.getAddTerms()){
				// 末期处理
				nextCycleDate = DateUtils.getNextCycleDate(nextCycleDate, product, info.getLoanReg().getRepayMethod(), loan.getCycleInterval());
				
				currMonthInt = remainPrin.multiply(monthIntRt).setScale(RESULT_SCALE, ROUNDING_MODE); //月还利息 = 上月末本金金额 * 月利率
				monthPrin = remainPrin;
				remainPrin = BigDecimal.ZERO;
			} else{
				// 往期处理
				nextCycleDate = DateUtils.getNextCycleDate(nextCycleDate, product, info.getLoanReg().getRepayMethod(), loan.getCycleInterval());
				
				currMonthInt = remainPrin.multiply(monthIntRt).setScale(RESULT_SCALE, ROUNDING_MODE); //月还利息 = 上月末本金金额 * 月利率
				remainPrin = remainPrin.subtract(monthPrin); //剩余本金 = 上月末本金金额 - 当月本金
			}
			
			// 当期期供
			ClsTerm term = termManager.newTerm(loan, TermType.Q, nextCycleDate, i + buildInfo.getBeginTermNo() - 1, monthPrin, remainPrin, currMonthInt, info.getProcessDate(), product); //当期期供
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
	
}
