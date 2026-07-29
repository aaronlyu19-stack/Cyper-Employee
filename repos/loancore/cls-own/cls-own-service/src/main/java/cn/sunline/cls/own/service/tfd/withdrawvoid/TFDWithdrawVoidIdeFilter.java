package cn.sunline.cls.own.service.tfd.withdrawvoid;

import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tfd.proto.TFDWithdrawVoidReq;
import cn.sunline.cls.own.service.api.tfd.proto.TFDWithdrawVoidResp;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 放款撤销幂等处理
 *
 * @author yuyang
 */
public class TFDWithdrawVoidIdeFilter extends AbstractProcessFilter<ClsTxnContext<TFDWithdrawVoidReq, TFDWithdrawVoidResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private LoanInquirer loanInquirer;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFDWithdrawVoidReq, TFDWithdrawVoidResp> context) {
		TFDWithdrawVoidReq req = context.getReqInfo();
		boolean isIde = false;
		if (loanInquirer.findLoanReg(req.getExBizOrderId(), LoanAction.V) != null) {
			logger.debug("幂等处理, 借据{}外部业务订单号重复", req.getExBizOrderId());
			isIde = true;
		}

		if (loanInquirer.findLoanReg(req.getBillNo(), LoanAction.V, LoanRegStatus.S) != null) {
			logger.debug("幂等处理, 借据{}借款撤销已成功", req.getBillNo());
			isIde = true;
		}

		if (isIde) {
			// 响应
			TFDWithdrawVoidResp resp = context.getRespInfo();
			resp.setCustId(req.getCustId());
			resp.setContrNo(req.getContrNo());
			resp.setBillNo(req.getBillNo());

			return ExecuteStatus.STOP;
		}

		return ExecuteStatus.CONTINUE;

	}
}
