package cn.sunline.cls.own.service.tfc.repay.deduct;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.attach.RepayItem;
import cn.sunline.cls.base.facility.attach.WaiveItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.manager.RepayManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayReg;
import cn.sunline.cls.own.service.api.tfc.repay.proto.DeductReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.param.enums.RepayRegStatus;
import cn.sunline.cls.param.enums.RepayType;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

/**
 * 系统划扣 业务处理
 * @author liruilin
 *
 */
public class TFCDeductProcBizFilter extends AbstractProcessFilter<ClsTxnContext<DeductReq, RepayResp>> {

	@Autowired
	private OrderManager orderManager;
	@Autowired
	private RepayManager repayManager;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<DeductReq, RepayResp> context) {
		DeductReq req = context.getReqInfo();
		LoanInfo info = context.getLoanInfo();
		
		
		if(req.getWaivedMap() != null && !req.getWaivedMap().isEmpty()){
			RepayItem repayItem = new RepayItem();
			repayItem.setWaiveItem(WaiveItem.getInstance(req.getWaivedMap()));
			// 不考虑审核
			ClsRepayReg reg = repayManager.saveRepayReg(info.getLoan(), req.getRepayAmt(), null, RepayType.P, null, Indicator.N, KC.threadLocal.getLoginId(), null, info.getProcessDate(), null, req.getExSystem(), req.getExTxnSeq() ,KC.json.serializerNoNull(repayItem));
			reg.setRepayRegStatus(RepayRegStatus.S);
			info.setRepayReg(reg);
		}
		
		
		// 生成支付订单
		ClsOrder order = orderManager.saveOrder(info.getContr(), info.getLoan(), OrderType.OVER_DUE_REPAY, 
				req.getRepayAmt(), Indicator.Y, req.getTerminalType(), null, req.getExSystem(), req.getExTxnSeq(), info.getProcessDate());
		if(info.getRepayReg() != null){
			info.getRepayReg().setOrderId(order.getOrderId());
		}
		info.setOrder(order);
		
		
		// 修改order为支付中
		order.setOrderStatus(OrderStatus.J);
		order.setSendTime(context.getProcessDate());

		context.getRespInfo().setOrderId(order.getOrderId());
		return ExecuteStatus.CONTINUE;
	}
	
}
