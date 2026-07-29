package cn.sunline.cls.own.service.tfc.repay.stmtonline;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.DepositManager;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfc.repay.proto.CustRepayReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.CustRepayStmtReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayStmtResp;
import cn.sunline.cls.param.enums.DepositPostMethod;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 在线还账单还款业务处理
 * @author qinling
 *
 */
public class TFCRepayStmtOnlineProcBizFilter extends AbstractProcessFilter<ClsTxnContext<CustRepayStmtReq, RepayStmtResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private OrderManager orderManager;

	@Autowired
	private DepositManager depositManager;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<CustRepayStmtReq, RepayStmtResp> context) {
		CustRepayStmtReq req = context.getReqInfo();
		LoanInfo info = context.getLoanInfo();
		String custId = info.getContr().getCustId();
		//查询当前客户溢缴款，并返回溢缴款
		ClsAcct clsAcct = depositManager.findClsAcctDepositByCustId(custId);
		RepayStmtResp respInfo = context.getRespInfo();
		respInfo.setDepositAmt(clsAcct.getCurrBal());
		logger.debug("客户编号{},返回溢缴款金额{}", clsAcct.getCustId(), clsAcct.getCurrBal());

		// 生成支付订单
		ClsOrder order = orderManager.saveOrder(info.getContr(), info.getLoan(), getOrderType(DepositPostMethod.A),
				req.getRepayAmt(), Indicator.Y, null, null, null, req.getExTxnSeq(), info.getProcessDate());
		info.setOrder(order);
		
		// 修改order为支付中
		order.setOrderStatus(OrderStatus.J);
		order.setSendTime(context.getProcessDate());
		
		
		context.getRespInfo().setOrderId(order.getOrderId());
		
		logger.debug("还款订单{},状态{},金额{}", order.getOrderId(), order.getOrderStatus(), order.getOrderAmt());
		
		return ExecuteStatus.CONTINUE;
	}
	
	private OrderType getOrderType(DepositPostMethod depositPostMethod) {
		switch (depositPostMethod) {
		case D: return OrderType.REPAY_DEPOSIT;
		case C: return OrderType.REPAY_CURR;
		case A: return OrderType.REPAY_ALL;
		default:
			throw new ProcessException(RespCode.E_001.name(), "未知的溢缴款入账方式:"+ depositPostMethod);
		}
	}
}
