package cn.sunline.cls.base.service.comm;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.base.facility.rpccall.PayManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import cn.sunline.yer.dictionary.api.pp.protocol.PayResp;

/**
 * 支付服务调用工具
 * 调用支付，处理响应结果
 * @author liruilin
 *
 */
@Component
public class PayCaller {

	@Autowired
	private PayManager payManager;
	
	/**
	 * 单笔查询订单
	 * @param order
	 * @param context
	 * @return
	 */
	public PayResp queryOrder(ClsOrder order, ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context){
		PayResp payResp = null;
		try {
			payResp = payManager.queryOrder(order);
		}catch (Exception e){
			// 查询时订单，不需要更新订单
			payResp = payManager.payException(e);
		}
		context.setPayResp(payResp);
		context.getRespInfo().putResp(payResp.getRespCode(), payResp.getRespDesc());
		return payResp;
	}

	/**
	 * 单笔订单代付
	 * @param order
	 * @param context
	 * @return
	 */
	public PayResp payOrder(ClsOrder order, ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context) {
		PayResp payResp = null;
		try {
			payResp = payManager.payOrder(order);
		}catch (Exception e){
			payResp = payManager.payException(e);
			payManager.payRespSyn(payResp, order);
		}
		context.setPayResp(payResp);
		context.getRespInfo().putResp(payResp.getRespCode(), payResp.getRespDesc());
		return payResp;
	}

	/**
	 * 单笔订单代收
	 * @param order
	 * @param context
	 * @return
	 */
	public PayResp deductOrder(ClsOrder order, ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context) {
		PayResp payResp = null;
		try {
			payResp = payManager.deductOrder(order);
		}catch (Exception e){
			payResp = payManager.payException(e);
			payManager.payRespSyn(payResp, order);
		}
		context.setPayResp(payResp);
		context.getRespInfo().putResp(payResp.getRespCode(), payResp.getRespDesc());
		return payResp;
	}
	
	/**
	 * 批量订单代付
	 * @param orders
	 * @param context
	 * @return
	 */
	public PayResp payOrders(List<ClsOrder> orders, ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context) {
		PayResp payResp = null;
		try {
			payResp = payManager.payOrders(orders);
		}catch (Exception e){
			payResp = payManager.batchPayException(e);
			payManager.payRespSyn(payResp, orders);
		}
		context.setPayResp(payResp);
		context.getRespInfo().putResp(payResp.getRespCode(), payResp.getRespDesc());
		return payResp;
	}

	/**
	 * 批量订单代收
	 * @param orders
	 * @param context
	 * @return
	 */
	public PayResp deductOrders(List<ClsOrder> orders, ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context) {
		PayResp payResp = null;
		try {
			payResp = payManager.deductOrders(orders);
		}catch (Exception e){
			payResp = payManager.batchPayException(e);
			payManager.payRespSyn(payResp, orders);
		}
		context.setPayResp(payResp);
		context.getRespInfo().putResp(payResp.getRespCode(), payResp.getRespDesc());
		return payResp;
	}
}
