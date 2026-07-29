package cn.sunline.cls.base.facility.message;

import java.util.Arrays;
import java.util.List;

public class MessageExcnangeConstant {

	public static final String LOAN_EXCHANGE_USEREXCEED = "loan.exchange.userExceed";

	public static final String LOAN_EXCHANGE_STAGEPLANCUTDAY = "loan.exchange.stagePlanCutDay";

	public static final String LOAN_EXCHANGE_REPAYSUCCESSINFONEW = "loan.exchange.repaySuccessInfoNew";

	public static final String DATAANALYSIS_EXCHANGE_PLANEXCEED = "dataanalysis.exchange.planExceed";

	public static final String LOANCORE_EXCHANGE_CHANNELUSEREXCEED = "loancore.exchange.channelUserExceed";

	public static final String LOANCORE_EXCHANGE_LOAN_CHANGE = "loancore.exchange.loanChange";

	public static final List<String> ASYN_MSG_TOPIC_LIST = Arrays.asList(LOAN_EXCHANGE_USEREXCEED,LOANCORE_EXCHANGE_CHANNELUSEREXCEED);

	public static final String EXCHANGE_TRADE_MSG = "loan.exchange.tradeMsg";

	public static final String EXCHANGE_TRADE_MSG_NEW = "loan.exchange.tradeMsgNew";

	public static final String EXCHANGE_DATAANALYSIS_REPAYMENT_SUCCESS = "dataanalysis.exchange.repaymentSuccess";

	/**
	 * 协商还款通知
	 */
	public static final String LOAN_EXCHANGE_NEGOTIATE = "loan.exchange.negotiate";

}
