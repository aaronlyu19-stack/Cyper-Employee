package cn.sunline.cls.base.facility.loan.action.term;

import java.math.BigDecimal;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.loan.action.term.BuildInfo;
import cn.sunline.cls.base.facility.loan.action.term.BuildInfo4FixAmt;
import cn.sunline.cls.base.facility.loan.action.term.ITermBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.param.enums.TermType;

/**
 * 核销期供
 * 
 * @author yuyang
 */
@Service("termBuilderW")
public class TermBuilderW implements ITermBuilder {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private TermManager termManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	public void build(LoanInfo info, BuildInfo build, boolean isTrial) {
		logger.debug("核销期供:{}", build);
		BuildInfo4FixAmt buildInfo = (BuildInfo4FixAmt)build;
		
		// 计算期供
		ClsTerm term = termManager.newTerm(info.getLoan(), TermType.Q, buildInfo.getFirstCycleDate(), 
				buildInfo.getBeginTermNo(), buildInfo.getPrin(), BigDecimal.ZERO, buildInfo.getInterest(), info.getProcessDate(), info.getProduct());
		info.getTermMap().put(term.getTermNo(), term);
		info.getTermList().add(term);
		info.setCurrTerm(term);
		if(!isTrial) {
			em.persist(term);
		}
		// 服务费不收
		
		// 自定义费不收
		for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
			ClsTermFee termFee= termManager.newTermFee(term, loanFeeDef.getLoanFeeCd(), loanFeeDef.getLoanFeeName(), BigDecimal.ZERO);
			
			info.getTermFeeMap().put(termManager.getTermFeeKey(term.getTermNo(), loanFeeDef.getLoanFeeCd()), termFee);
			
			if(!isTrial) {
				em.persist(termFee);
			}
		}
	}
	
}
