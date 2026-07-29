package cn.sunline.cls.own.service.tfd.withdrawvoid;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.service.api.tfd.proto.TFDWithdrawVoidReq;
import cn.sunline.cls.own.service.api.tfd.proto.TFDWithdrawVoidResp;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 放款参数校验
 *
 * @author yuyang
 */
public class TFDWithdrawVoidCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFDWithdrawVoidReq, TFDWithdrawVoidResp>> {
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private LoadService loadService;
	@Autowired
	private ParamManager paramService;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFDWithdrawVoidReq, TFDWithdrawVoidResp> context) {
		TFDWithdrawVoidReq req = context.getReqInfo();
		LoanInfo info = context.getLoanInfo();
		ClsLoan loan = loadService.loadLoan(context, req.getBillNo());
		if (loan.getLoanStatus() != LoanStatus.N) {
			RespCode.E_000.exception(KC.format.format("借据[{0}]状态[{1}]不支持借款撤销", loan.getBillNo(), loan.getLoanStatus()));
		}

		// 存在处理中订单，则状态为处理中，等待入账
		if (orderManager.hasJourneyOrder(loan.getBillNo()) ||
				loanInquirer.findLoanRegOnJourney(loan.getBillNo()).size() > 1) {
			RespCode.E_000.exception(KC.format.format("借据[{0}]存在在途订单,不支持借款撤销", loan.getBillNo()));
		}

		loadService.retrieveTermAndTermFee(context, req.getBillNo());
		// 加载校验产品
		paramService.loadProduct(loan.getProductCd(), info);
		paramService.loadProductSub(loan.getProductSubCd(), info);

		return ExecuteStatus.CONTINUE;
	}
}