package cn.sunline.cls.own.service.tfc.repay.online;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tfc.repay.proto.CustRepayReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.param.enums.DepositPostMethod;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 主动还款业务处理
 * @author liruilin
 *
 */
public class TFCRepayOnlineProcBizFilter extends AbstractProcessFilter<ClsTxnContext<CustRepayReq, RepayResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private OrderManager orderManager;

	@Override
	public ExecuteStatus process(ClsTxnContext<CustRepayReq, RepayResp> context) {
		CustRepayReq req = context.getReqInfo();
		LoanInfo info = context.getLoanInfo();


		// 生成支付订单
		ClsOrder order = orderManager.saveOrder(info.getContr(), info.getLoan(), getOrderType(req.getDepositPostMethod()),
				req.getRepayAmt(), Indicator.Y,null,null,null, req.getExTxnSeq(), info.getProcessDate());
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

