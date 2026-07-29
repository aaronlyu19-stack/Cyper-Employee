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
 * 等额本金(按实际天数计算利息)
 * 
 * 公式1: 每月应还本金 = 贷款本金÷还款月数
 * 公式2: 每月应还利息 = 剩余本金×日利率×当月实际天数
 * 公式3: 每月月供额 = 每月应还本金+每月应还利息
 * 
 * @author yuyang
 */
@Service("termBuilderAPActualDaysInt")
public class TermBuilderAPActualDaysInt implements ITermBuilder {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ServiceFeeManager serviceFeeManager;
	@Autowired
	private TermManager termManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	public void build(LoanInfo info, BuildInfo build, boolean isTrial) {
		logger.debug("等额本金(按实际天数计算利息):{}", build);
		BuildInfo4Calc buildInfo = (BuildInfo4Calc)build;
		
		ClsLoan loan = info.getLoan();
		Product product = info.getProduct();
		
		BigDecimal prin = buildInfo.getPrin();
		BigDecimal remainPrin = buildInfo.getPrin();
		
		// 计算期供
		BigDecimal dayIntRt = Calculator.calcDayIntRt(buildInfo.getRate(), buildInfo.getRatePeriod());//日利率 
		BigDecimal monthPrin = prin.divide(BigDecimal.valueOf(buildInfo.getAddTerms()), RESULT_SCALE, ROUNDING_MODE);//月还本金
		BigDecimal monthInt = BigDecimal.ZERO;//当期利息
		
		Date currCycleDate = null;
		Date nextCycleDate = null;

		for(int i = 1; i <= buildInfo.getAddTerms(); i++){
			if(i == 1){
				// 首期处理
				currCycleDate = info.getProcessDate();
				nextCycleDate = buildInfo.getFirstCycleDate();
			} else if(i == buildInfo.getAddTerms()){
				// 末期处理
				currCycleDate = nextCycleDate;
				nextCycleDate = DateUtils.getNextCycleDate(currCycleDate, product, info.getLoanReg().getRepayMethod(), loan.getCycleInterval());
				
				monthPrin = remainPrin;
			} else{
				// 往期处理
				currCycleDate = nextCycleDate;
				nextCycleDate = DateUtils.getNextCycleDate(currCycleDate, product, info.getLoanReg().getRepayMethod(), loan.getCycleInterval());
			}
			
			int days = KC.date.daysBetween(currCycleDate, nextCycleDate);
			monthInt = remainPrin.multiply(dayIntRt).multiply(BigDecimal.valueOf(days)).setScale(RESULT_SCALE, ROUNDING_MODE); //月还利息 = 上月末本金金额 * 日利率 * 实际天数
			remainPrin = remainPrin.subtract(monthPrin); //剩余本金 = 上月末本金金额 - 当月本金
			
			// 当期期供
			ClsTerm term = termManager.newTerm(loan, TermType.Q, nextCycleDate, i + buildInfo.getBeginTermNo() - 1, monthPrin, remainPrin, monthInt, info.getProcessDate(), product); //当期期供
			if(!isTrial) {
				em.persist(term);
			}
			info.getTermMap().put(term.getTermNo(), term);
			logger.debug("第[{}]期，本金[{}]，利息[{}]，到期还款日[{}]", term.getTermNo(), term.getSchdPrin(), term.getSchdInt(), KC.date.format(term.getPmtDueDate(),KC.datetimePattern.DATE));
			
			// 期缴服务费
			for (String bnpType : servFeeList) {
				serviceFeeManager.setSchdServFee(info, term, null, bnpType, days, BalSheet.N, isTrial, false);
			}
			for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
				serviceFeeManager.setSchdServFee(info, term, loanFeeDef, loanFeeDef.getLoanFeeCd(), days, BalSheet.N, isTrial, false);
			}
		}
	}
	
}
