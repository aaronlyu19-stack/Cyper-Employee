package cn.sunline.cls.base.facility.loan.action.term;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.param.constants.BucketConstants.servFeeList;

import java.math.BigDecimal;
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
 * 一次性还本付息(按实际天数计算利息)
 * 
 *  公式1: 还款额 ＝ 贷款本金+贷款本金×日利率×实际天数
 *  
 * @author yuyang
 */
@Service("termBuilderOTActualDaysInt")
public class TermBuilderOTActualDaysInt implements ITermBuilder {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ServiceFeeManager serviceFeeManager;
	@Autowired
	private TermManager termManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	public void build(LoanInfo info, BuildInfo build, boolean isTrial) {
		logger.debug("一次性还本付息(按实际天数计算利息):{}", build);
		BuildInfo4Calc buildInfo = (BuildInfo4Calc)build;

		ClsLoan loan = info.getLoan();
		Product product = info.getProduct();
		
		BigDecimal prin = buildInfo.getPrin();
		
		// 计算期供
		BigDecimal dayIntRt = Calculator.calcDayIntRt(buildInfo.getRate(), buildInfo.getRatePeriod());//日利率
		int days = KC.date.daysBetween(info.getProcessDate(), buildInfo.getFirstCycleDate());
		BigDecimal loanInt = prin.multiply(dayIntRt).multiply(BigDecimal.valueOf(days)).setScale(RESULT_SCALE, ROUNDING_MODE); //利息 = 本金 * 日利率 * 实际天数
		
		ClsTerm term = termManager.newTerm(loan, TermType.Q, buildInfo.getFirstCycleDate(), 1, loan.getLoanPrin(), BigDecimal.ZERO, loanInt, info.getProcessDate(), product);
		info.getTermMap().put(term.getTermNo(), term);
		if(!isTrial) {
			em.persist(term);
		}

		// 服务费
		for (String bnpType : servFeeList) {
			serviceFeeManager.setSchdServFee(info, term, null, bnpType, days, BalSheet.N, isTrial, false);
		}
		// 自定义费
		for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
			serviceFeeManager.setSchdServFee(info, term, loanFeeDef, loanFeeDef.getLoanFeeCd(), days, BalSheet.N, isTrial, false);
		}
	}
	
}
