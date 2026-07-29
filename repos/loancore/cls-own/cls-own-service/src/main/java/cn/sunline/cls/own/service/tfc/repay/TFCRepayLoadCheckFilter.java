package cn.sunline.cls.own.service.tfc.repay;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 主动还款 业务处理
 *
 * @author liruilin
 */
public class TFCRepayLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<RepayReq, RepayResp>> {
	@Autowired
	private ParamManager paramService;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private LoadService loadService;

	@Override
	public ExecuteStatus process(ClsTxnContext<RepayReq, RepayResp> context) {
		RepayReq req = context.getReqInfo();

		// 加载借据
		ClsLoan loan = loadService.loadLoan(context, req.getBillNo());

		//参数中借据及合同不对应，拒绝
		if (!loan.getLoanAcctNo().equals(req.getContrNo())) {
			throw new ProcessException(RespCode.E_050.name(), RespCode.E_050.getDesc() + "，合同号[" + req.getContrNo() + "]");
		}

		if (loan.getLoanStatus().isEnd()) {
			RespCode.E_001.exception("借款状态为" + KC.Enum.getEnum(LoanStatus.class, loan.getLoanStatus().name()) + "不能还款");
		}

		// 加载产品
		paramService.loadProdParam(loan.getProductCd(), loan.getProductSubCd(), context.getLoanInfo());

		// 加载term、termFee
		loadService.retrieveTermAndTermFee(context, loan.getBillNo());

		// 在途订单
		orderManager.checkJourneyOrder(loan.getBillNo());

		return ExecuteStatus.CONTINUE;
	}
}
