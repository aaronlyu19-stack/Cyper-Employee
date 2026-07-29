package cn.sunline.cls.own.service.tfd.withdrawvoid;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.own.service.api.tfd.proto.TFDWithdrawVoidReq;
import cn.sunline.cls.own.service.api.tfd.proto.TFDWithdrawVoidResp;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 放款业务处理
 *
 * @author yuyang
 */
public class TFDWithdrawVoidProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFDWithdrawVoidReq, TFDWithdrawVoidResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private ActionHandler actionHandler;

	@Transactional
	@Override
	public ExecuteStatus process(ClsTxnContext<TFDWithdrawVoidReq, TFDWithdrawVoidResp> context) {

		TFDWithdrawVoidReq req = context.getReqInfo();
		LoanInfo info = context.getLoanInfo();

		ClsLoan loan = info.getLoan();
		// 借据登记信息
		ClsLoanReg loanReg = loanManager.newLoanReg(info.getContr(), loan.getBillNo(), loan.getLoanPrin(), req.getExBizOrderId(), loan.getRepayMethod(), LoanAction.V,
				BigDecimal.ZERO, null, null, null, Indicator.N, null, info);

		info.setLoanReg(loanReg);

		actionHandler.excute(info);

		return ExecuteStatus.CONTINUE;
	}
}