package cn.sunline.cls.base.service.tfb.ppsyn;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.attach.WithdrawItem;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.base.service.tfb.ppsyn.abs.IPPSynSupport;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 支付结果同步 放款处理
 *
 * @author liruilin
 */
public class TFBPPSynProcLendingFilter extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>> implements IPPSynSupport {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private LoadService loadService;

	@Override
	public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
		if (!isSupport(context.getLoanInfo().getOrder().getOrderType())) {
			return ExecuteStatus.CONTINUE;
		}

		PushReq req = context.getReqInfo();
		ClsLoanReg loanReg = loadService.loadLoanRegByOrderId(context, context.getLoanInfo().getOrder().getOrderId());
		context.getLoanInfo().setAttachInfo(KC.json.reSerializerNoNull(loanReg.getAttachInfo(), WithdrawItem.class));

		// 加载定价
		loadService.loadLoanDefByLoanRegId(context, loanReg.getLoanRegId());
		loadService.loadLoanFeeDefByLoanRegId(context, loanReg.getLoanRegId());

		if (RespCode.isSuccess(req.getRespCode())) {
			if (req.getTransAmt().compareTo(loanReg.getLendingAmt()) == 0) {

			} else {
				logger.debug("放款金额: " + loanReg.getLendingAmt());
				logger.debug("支付订单金额: " + req.getTransAmt());
				RespCode.E_052.exception("支付订单金额≠放款金额");
			}
		} else if (RespCode.isFailure(req.getRespCode())) {
			loanReg.setLoanRegStatus(LoanRegStatus.F);
		}

		return ExecuteStatus.CONTINUE;
	}

	@Override
	public boolean isSupport(OrderType orderType) {
		if (orderType == OrderType.LENDING) {
			return true;
		}
		return false;
	}

}
