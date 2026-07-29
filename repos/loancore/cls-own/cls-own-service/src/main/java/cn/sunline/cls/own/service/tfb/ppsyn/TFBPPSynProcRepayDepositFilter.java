package cn.sunline.cls.own.service.tfb.ppsyn;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.attach.RepayItem;
import cn.sunline.cls.base.facility.attach.WaiveItem;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.WaiveManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.base.service.tfb.ppsyn.abs.IPPSynSupport;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayReg;
import cn.sunline.cls.param.enums.DepositPostMethod;
import cn.sunline.cls.param.enums.RepayType;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 支付结果同步 主动还款到溢缴款
 *
 * @author liruilin
 */
public class TFBPPSynProcRepayDepositFilter extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>> implements IPPSynSupport {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private WaiveManager waiveManager;
	@Autowired
	private LoadService loadService;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private TxnManager txnManager;

	@Override
	public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
		if (!isSupport(context.getLoanInfo().getOrder().getOrderType())) {
			return ExecuteStatus.CONTINUE;
		}

		PushReq req = context.getReqInfo();

		context.getLoanInfo().setPostMethod(DepositPostMethod.D);

		// 数据准备 加载合同、订单、还款注册、term、termFee
		ClsOrder order = context.getLoanInfo().getOrder();
		ClsRepayReg repayReg = loadService.retrieveRepayReg(context, order.getOrderId());
		loadService.retrieveTermAndTermFee(context, context.getLoanInfo().getLoan().getBillNo());
		loadService.retrieveLoanFeeDefByBillNo(context, context.getLoanInfo().getLoan().getBillNo());

		if (RespCode.isSuccess(req.getRespCode())) {
			// 支付成功
			if (repayReg != null && repayReg.getRepayType() == RepayType.P && order.getOrderAmt().compareTo(order.getDealAmt()) == 0) {
				logger.debug("订单金额等于成功金额，执行减免");
				// 存在还款注册且所有金额划扣成功 减免
				WaiveItem waiveItem = KC.json.reSerializerNoNull(repayReg.getAttachInfo(), RepayItem.class).getWaiveItem();

				// 减免
				waiveManager.waive(context.getLoanInfo(), waiveItem.getWaivedMap());
			}

			// 生成交易入账
			txnManager.postingTxn(context.getLoanInfo(), order, null);

			// 更新loan
			loanManager.statLoan(context.getLoanInfo());
		}

		return ExecuteStatus.CONTINUE;
	}


	@Override
	public boolean isSupport(OrderType orderType) {
		if (orderType == OrderType.REPAY_DEPOSIT) {
			return true;
		}
		return false;
	}

}
