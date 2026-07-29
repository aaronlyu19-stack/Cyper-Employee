package cn.sunline.cls.base.facility.loan.action;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.term.ITermBuilder;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.cls.param.enums.RepayMethod;

/**
 * 基础贷后变更动作
 * @author liruilin
 *
 */
public abstract class BaseAction implements IAction {
	protected Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Autowired
	private LoanManager loanManager;

	/**
	 * 贷后变更
	 */
	@Override
	public final void excute(LoanInfo info, ITermBuilder builder) {
		if(this.support(info.getLoanReg().getRepayMethod(), info.getLoanReg().getLoanAction())) {
			this.process(info, builder, false);
			
			//更新loanReg状态
			info.getLoanReg().setLoanRegStatus(LoanRegStatus.S);
			info.getLoanReg().setActionDate(info.getProcessDate());
			loanManager.updateLoanActionHst(info.getLoan());
			info.getLoan().setLastLoanAction(info.getLoanReg().getLoanAction());
			info.getLoan().setLastActionDate(info.getProcessDate());
		} else {
			logger.debug("不支持此服务{}", this.getClass().getCanonicalName());
		}
	}

	/**
	 * 贷后变更试算
	 */
	@Override
	public final void trial(LoanInfo info, ITermBuilder builder) {
		if(this.support(info.getLoanReg().getRepayMethod(), info.getLoanReg().getLoanAction())) {
			this.process(info, builder, true);
		} else {
			logger.debug("不支持此服务{}", this.getClass().getCanonicalName());
		}
	}
	
	/**
	 * 执行变更动作
	 * 待override
	 * @param info
	 * @param builder
	 * @param isTrial
	 */
	protected abstract void process(LoanInfo info, ITermBuilder builder, boolean isTrial);
	
	
	/**
	 * 是否支持该变更
	 * 默认通过 repayMethod判断 自定义action时需要覆盖
	 * {@link} {@link RepayMethod#support(LoanAction)} 
	 * @param repayMethod
	 * @param action
	 * @return
	 */
	public boolean support(RepayMethod repayMethod, LoanAction action) {
		return repayMethod.support(action);
	};
}
