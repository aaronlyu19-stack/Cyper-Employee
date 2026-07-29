package cn.sunline.cls.base.facility.loan.action.term;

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

/**
 * 一次性还本付息
 * 
 *  公式1: 还款额 ＝ 贷款本金×(1+周期利率)×周期间隔
 *  
 * @author yuyang
 */
@Service("termBuilderOT")
public class TermBuilderOT implements ITermBuilder {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ServiceFeeManager serviceFeeManager;
	@Autowired
	private TermManager termManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	public void build(LoanInfo info, BuildInfo build, boolean isTrial) {
		logger.debug("一次性还本付息:{}", build);
		BuildInfo4Calc buildInfo = (BuildInfo4Calc)build;

		logger.debug(buildInfo.toString());
		ClsLoan loan = info.getLoan();
		Product product = info.getProduct();
		
		BigDecimal prin = buildInfo.getPrin();
		
		// 计算期供
		BigDecimal rate = Calculator.calcMonthIntRt(buildInfo.getRate(), buildInfo.getRatePeriod());//月利率 
		BigDecimal loanInt = prin.multiply(rate).multiply(BigDecimal.valueOf(loan.getCycleInterval()));
		
		ClsTerm term = termManager.newTerm(loan, TermType.Q, buildInfo.getFirstCycleDate(), 1, loan.getLoanPrin(), BigDecimal.ZERO, loanInt, info.getProcessDate(), product);
		info.getTermMap().put(term.getTermNo(), term);
		if(!isTrial) {
			em.persist(term);
		}
		// 服务费
		for (String bnpType : servFeeList) {
			serviceFeeManager.setSchdServFee(info, term, null, bnpType, BalSheet.N, isTrial, false);
		}
		// 自定义费
		for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
			serviceFeeManager.setSchdServFee(info, term, loanFeeDef, loanFeeDef.getLoanFeeCd(), BalSheet.N, isTrial, false);
		}
	}
	
}
