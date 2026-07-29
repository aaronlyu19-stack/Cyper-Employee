package cn.sunline.cls.base.facility.loan.action;

import static cn.sunline.cls.param.enums.LoanAction.*;
import static cn.sunline.cls.param.enums.RepayMethod.*;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.action.term.BuildHandler;
import cn.sunline.cls.base.facility.loan.action.term.ITermBuilder;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.yer.dictionary.enums.RespCode;

@Service
public class ActionHandler {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BuildHandler buildHandler;
	
	@Autowired
	Map<String, IAction> actionMap;
	
	public void excute(LoanInfo info) {
		this.excute(info, buildHandler.getTermBuilder(info.getLoanReg().getRepayMethod(), info.getLoanReg().getLoanAction()));
	}
	
	public void excute(LoanInfo info, ITermBuilder builder) {
		this.excute(info, builder, null);
	}
	
	public void excute(LoanInfo info, ITermBuilder builder, String actionBeanName) {
		IAction action = getAction(info.getLoanReg().getRepayMethod(), info.getLoanReg().getLoanAction(), actionBeanName);
		action.excute(info, builder);
	}
	
	public void excute(LoanInfo info, String actionBeanName) {
		IAction action = getAction(info.getLoanReg().getRepayMethod(), info.getLoanReg().getLoanAction(), actionBeanName);
		action.excute(info, buildHandler.getTermBuilder(info.getLoanReg().getRepayMethod(), info.getLoanReg().getLoanAction()));
	}

	public void trial(LoanInfo info) {
		this.trial(info, buildHandler.getTermBuilder(info.getLoanReg().getRepayMethod(), info.getLoanReg().getLoanAction()));
	}
	
	public void trial(LoanInfo info, ITermBuilder builder) {
		this.trial(info, builder, null);
	}
	
	public void trial(LoanInfo info, ITermBuilder builder, String actionBeanName) {
		IAction action = getAction(info.getLoanReg().getRepayMethod(), info.getLoanReg().getLoanAction(), actionBeanName);
		action.trial(info, builder);
	}
	
	public void trial(LoanInfo info, String actionBeanName) {
		IAction action = getAction(info.getLoanReg().getRepayMethod(), info.getLoanReg().getLoanAction(), actionBeanName);
		action.trial(info, buildHandler.getTermBuilder(info.getLoanReg().getRepayMethod(), info.getLoanReg().getLoanAction()));
	}
	
	public IAction getAction(RepayMethod method, LoanAction loanAction) {
		return this.getAction(method, loanAction, null);
	}
	
	public IAction getAction(String actionBeanName) {
		if(StringUtils.isBlank(actionBeanName)) {
			RespCode.E_001.exception("不支持的服务");
		}
		IAction action = actionMap.get(actionBeanName);
		if(action == null) {
			RespCode.E_010.exception();
		}
		return action;
	}
	
	private IAction getAction(RepayMethod method,LoanAction loanAction, String actionBeanName) {
		if(StringUtils.isBlank(actionBeanName)) {
			actionBeanName = getDefaultActionBeanName(method, loanAction);
			logger.debug("默认bean[{}]处理action", actionBeanName);
		} else {
			logger.debug("指定bean[{}]处理action", actionBeanName);
		}
		IAction action = actionMap.get(actionBeanName);
		if(action == null) {
			RespCode.E_010.exception();
		}
		return action;
	}
	
	public String getDefaultActionBeanName(RepayMethod method, LoanAction action) {
		return defaultActionBeanNameMap.get(method, action);
	}
	
	/**
	 * 默认提供服务的beanName
	 */
	public static final Table<RepayMethod, LoanAction, String> defaultActionBeanNameMap =  new ImmutableTable.Builder<RepayMethod, LoanAction, String>()
			// 等额本息
			.put(AI, A, "termQActionAdd")
			.put(AI, C, "termQActionCycleDay")
			.put(AI, E, "termQActionExtend")
			.put(AI, R, "termQActionReturn")
			.put(AI, S, "termQActionSettle")
			.put(AI, P, "termQActionSettle")
			.put(AI, K, "termQActionShrink")
			.put(AI, T, "termQActionTerminate")
			.put(AI, W, "termQActionWriteOff")
			
			// 等额本金
			.put(AP, A, "termQActionAdd")
			.put(AP, C, "termQActionCycleDay")
			.put(AP, E, "termQActionExtend")
			.put(AP, R, "termQActionReturn")
			.put(AP, S, "termQActionSettle")
			.put(AP, P, "termQActionSettle")
			.put(AP, K, "termQActionShrink")
			.put(AP, T, "termQActionTerminate")
			.put(AP, W, "termQActionWriteOff")
			
			// 先息后本
			.put(IF, A, "termQActionAdd")
			.put(IF, C, "termQActionCycleDay")
			.put(IF, E, "termQActionExtend")
			.put(IF, R, "termQActionReturn")
			.put(IF, S, "termQActionSettle")
			.put(IF, P, "termQActionSettle")
			.put(IF, K, "termQActionShrink")
			.put(IF, T, "termQActionTerminate")
			.put(IF, W, "termQActionWriteOff")
			
			// 一次性还本付息
			.put(OT, A, "termQActionAdd")
			.put(OT, R, "termQActionReturn")
			.put(OT, S, "termQActionSettle")
			.put(OT, P, "termQActionSettle")
			.put(OT, K, "termQActionShrink")
			.put(OT, T, "termQActionTerminate")
			.put(OT, W, "termQActionWriteOff")

			// 分期还本
			.put(PP, A, "termQActionAdd")
			.put(PP, R, "termQActionReturn")
			.put(PP, S, "termQActionSettle")
			.put(PP, T, "termQActionTerminate")
			.put(PP, W, "termQActionWriteOff")
			
			.build();
	
}
