package cn.sunline.cls.base.facility.loan.action;

import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.loan.action.BaseAction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.loan.action.term.BuildInfo;
import cn.sunline.cls.base.facility.loan.action.term.BuildInfo4Calc;
import cn.sunline.cls.base.facility.loan.action.term.BuilderHelper;
import cn.sunline.cls.base.facility.loan.action.term.ITermBuilder;
import cn.sunline.cls.base.facility.attach.ExtendItem;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 展期
 * 当期不变
 * @author liruilin
 *
 */
@Service("termQActionExtend")
public class TermQActionExtend extends BaseAction {

	@Autowired
	private AcctingManager acctingManager;
	@Autowired
	private BuilderHelper buildHelper;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private TermManager termManager;
	@Autowired
	private TxnManager txnManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Override
	protected void process(LoanInfo info, ITermBuilder builder, boolean isTrial) {
		ClsLoan loan = info.getLoan();
		Integer origLoanTerm = loan.getLoanTerm();
		Integer newLoanTerm = ((ExtendItem) info.getAttachInfo()).getApplyExtendTerm();
		
		// 记录balSheet
		acctingManager.loadBalSheet(info);
		
		ClsTerm origUnXfrTerm = buildHelper.refreshTermReserveCurr(info, isTrial);
		
		if(origUnXfrTerm != null) {
			if(origUnXfrTerm.getTermNo() == loan.getLoanTerm()) {
				RespCode.E_010.exception("最后一期不支持展期");
			}
			
			int unXfrTermNo = origUnXfrTerm.getTermNo();
			
			BuildInfo4Calc buildInfo = null;
			if(loan.getTermNo() == unXfrTermNo) {
				// 没有提前还款 从origUnXfrTerm下一期开始重算
				buildInfo = BuildInfo.buildInfo(info.getLoan().getXfrOutPrin().subtract(origUnXfrTerm.getSchdPrin()), 
						loan.getIntRate(), loan.getIntRatePeriod(), 
						origUnXfrTerm.getPmtDueDate(), 
						DateUtils.getNextCycleDate(origUnXfrTerm.getPmtDueDate(), info.getProduct(), loan.getRepayMethod(), loan.getCycleInterval()),
						newLoanTerm - origUnXfrTerm.getTermNo(), origUnXfrTerm.getTermNo() + 1);
			} else {
				// 有提前还款 从origUnXfrTerm开始算
				//获取上一个term的pmtDueDate作为重算开始日期 origUnXfrTermNo不可能 <= 1
				Date buildBeginDate  = info.getTermMap().get(unXfrTermNo - 1).getPmtDueDate();
				
				buildInfo = BuildInfo.buildInfo(info.getLoan().getXfrOutPrin(), 
						loan.getIntRate(), loan.getIntRatePeriod(),  
						buildBeginDate,
						origUnXfrTerm.getPmtDueDate(),
						newLoanTerm - origUnXfrTerm.getTermNo() + 1, origUnXfrTerm.getTermNo());
			}
			
			logger.debug("展期重算还款计划，原始期数[{}]，展期后期数[{}]，从第[{}]期重算，共重算[{}]期", loan.getLoanTerm(), newLoanTerm, buildInfo.getBeginTermNo(), buildInfo.getAddTerms());
			
			// 重算还款计划
			builder.build(info, buildInfo, isTrial);
			
			// 更新借据上的贷款期数
			loan.setLoanTerm(newLoanTerm);
			info.getLoanDef().setLoanTerm(newLoanTerm);

			loan.setExpireDate(info.getTermMap().get(newLoanTerm).getPmtDueDate()); 
			buildHelper.statFee(info, loan);
		}
		
		// 展期手续费处理
		if(info.getLoanReg().getTxnFeeAmt().compareTo(BigDecimal.ZERO)>0){
			ClsTerm txnTerm = termManager.findLastTermO(info);
			//如果有上一期，则还到上一期
			if(txnTerm==null){
				//如果没有上一期，则还到重算后的第一期
				txnTerm = info.getTermMap().get(origUnXfrTerm.getTermNo() + 1);
			}
			
			if(txnTerm!=null){
				//入账，借记
				txnManager.postingTxn(info, info.getOrder(), txnTerm, TxnCode.T413, info.getLoanReg().getTxnFeeAmt());
				//还款，贷记
				txnManager.postingTxn(info, info.getOrder(), txnTerm, TxnCode.T423, info.getLoanReg().getTxnFeeAmt());
			}
		}
		
		// 添加事件
		if (!isTrial) {
			loanManager.saveLoanEvent(info.getLoan(), LoanEventConstants.EXTEND, info.getProcessTime(), "展期成功, 于第["+info.getLoan().getTermNo()+"]期, 由["+origLoanTerm+"]期展到["+newLoanTerm+"]期");
		}
	}

}
