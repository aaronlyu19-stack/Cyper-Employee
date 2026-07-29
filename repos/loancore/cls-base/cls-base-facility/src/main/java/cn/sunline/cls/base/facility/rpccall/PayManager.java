package cn.sunline.cls.base.facility.rpccall;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.Lists;

import cn.sunline.cls.base.facility.constants.ReadMe;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.RPCHandler;
import cn.sunline.yer.dictionary.api.pp.protocol.PayBatchReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PayReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PayResp;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.PayAccountType;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.enums.TransType;

/**
 * 三方支付管理
 *
 * @author liruilin
 * @see {@link ReadMe}
 */
@Component
public class PayManager {
	private Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("#{env['ppQueryAddr']?:'pmpServiceHandler'}")
	private String ppPaymentAddr;
	@Value("#{env['ppPaymentSingle']?:'paySingleComm'}")
	private String ppPaymentSingle;
	@Value("#{env['ppPaymentBatch']?:'payBatch'}")
	private String ppPaymentBatch;


	//现在查询交易都通过ppPaymentSingle发送
	// @Value("#{env['ppQueryAddr']?:'ppQuery'}")
	// private String ppQueryAddr;
	// @Value("#{env['ppQueryOrder']}")
	// private String ppQueryOrder;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private RPCHandler payService;

	/**
	 * 调用支付平台查询订单
	 *
	 * @param order
	 * @return
	 */
	public PayResp queryOrder(ClsOrder order) {
		if (!check(order)) {
			return makeNullOrderPayResp();
		}
		return processQuery(this.makePayReq(order, TransType.INQ));
	}


	/**
	 * 支付订单 代付
	 *
	 * @param order
	 * @return
	 */
	public PayResp payOrder(ClsOrder order) {
		if (!check(order)) {
			return makeNullOrderPayResp();
		}
		return processTrans(this.makePayReq(order, TransType.PAY), order);
	}

	/**
	 * 支付订单 代收
	 *
	 * @param order
	 * @return
	 */
	public PayResp deductOrder(ClsOrder order) {
		if (!check(order)) {
			return makeNullOrderPayResp();
		}
		return processTrans(this.makePayReq(order, TransType.RECEIVE), order);
	}


	/**
	 * 批量支付订单 代付
	 *
	 * @param orders
	 * @return
	 */
	public PayResp payOrders(List<ClsOrder> orders) {
		if (!check(orders)) {
			return makeNullOrderPayResp();
		}
		return processBatchTran(this.makePayBatchReq(orders, TransType.PAY), orders);
	}

	/**
	 * 批量支付订单 代收
	 *
	 * @param orders
	 * @return
	 */
	public PayResp deductOrders(List<ClsOrder> orders) {
		if (!check(orders)) {
			return makeNullOrderPayResp();
		}
		return processBatchTran(this.makePayBatchReq(orders, TransType.RECEIVE), orders);
	}

	/**
	 * 支付异常处理
	 *
	 * @param e
	 * @return
	 */
	public PayResp payException(Exception e) {
		PayResp payResp = null;
		if (e instanceof ProcessException) {
			ProcessException pe = (ProcessException) e;
			logger.error("调用支付平台查询发生异常" + pe.getErrorCode() + ":" + pe.getMessage(), pe);
			payResp = new PayResp();
			payResp.put(null, pe.getErrorCode(), pe.getMessage());
		} else {
			logger.error("调用支付平台查询发生异常", e);
			payResp = new PayResp();
			payResp.put(null, RespCode.P_001.name(), RespCode.P_001.getDesc());
		}
		return payResp;
	}

	/**
	 * 支付异常处理
	 *
	 * @param e
	 * @return
	 */
	public PayResp batchPayException(Exception e) {
		return payException(e);
	}

	/**
	 * 联机支付直接返回结果同步order
	 *
	 * @param payResp
	 * @param order
	 */
	@Transactional
	public void payRespSyn(PayResp payResp, ClsOrder order) {
		if (order != null) {
			logger.debug("单笔支付订单联机返回结果处理，返回码[{}]返回描述[{}]，外部返回码[{}]外部返回描述[{}]", payResp.getRespCode(), payResp.getRespDesc());
			if (RespCode.isProcessing(payResp.getRespCode())) {
				// 记录为在途
				order.setOrderStatus(OrderStatus.J);
			} else if (RespCode.isFailure(payResp.getRespCode())) {
				order.setOrderStatus(OrderStatus.F);
			} else {
				// 不可能直接返回成功
			}
			order.setRespCode(payResp.getRespCode());
			order.setRespMemo(payResp.getRespDesc());
			order.setExRespCode(payResp.getExRespCode());
			order.setExRespMemo(payResp.getExRespDesc());
			em.merge(order);
		}
	}

	/**
	 * 联机支付直接返回结果同步orders
	 *
	 * @param payResp
	 * @param orders
	 */
	@Transactional
	public void payRespSyn(PayResp payResp, List<ClsOrder> orders) {
		if (orders != null && !orders.isEmpty()) {
			logger.debug("批量支付订单联机返回结果处理，返回码[{}]返回描述[{}]，外部返回码[{}]外部返回描述[{}]", payResp.getRespCode(), payResp.getRespDesc());
			if (RespCode.isProcessing(payResp.getRespCode())) {
				// 记录为在途
				for (ClsOrder order : orders) {
					order.setOrderStatus(OrderStatus.J);
					order.setRespCode(payResp.getRespCode());
					order.setRespMemo(payResp.getRespDesc());
					order.setExRespCode(payResp.getExRespCode());
					order.setExRespMemo(payResp.getExRespDesc());
					em.merge(order);
				}
			} else if (RespCode.isFailure(payResp.getRespCode())) {
				// 记录为失败
				for (ClsOrder order : orders) {
					order.setOrderStatus(OrderStatus.F);
					order.setRespCode(payResp.getRespCode());
					order.setRespMemo(payResp.getRespDesc());
					order.setExRespCode(payResp.getExRespCode());
					order.setExRespMemo(payResp.getExRespDesc());
					em.merge(order);
				}
			} else {
				// 不可能直接返回成功
			}
		}
	}

	/**
	 * 查询订单
	 * 异常不需要更新订单
	 *
	 * @param req
	 * @return
	 */
	private PayResp processQuery(PayReq req) {
		PayResp resp = null;
		try {
			resp = payService.handler(ppPaymentAddr, ppPaymentSingle, req, PayResp.class);
		} catch (Exception e) {
			resp = this.payException(e);
		}
		if (resp == null) {
			resp = new PayResp(req);
			resp.put(null, RespCode.P_001.name(), "查询支付结果返回结果为空");
		}
		return resp;
	}

	/**
	 * 执行支付订单
	 *
	 * @param req
	 * @param order
	 * @return
	 */
	private PayResp processTrans(PayReq req, ClsOrder order) {
		PayResp resp = null;
		try {
			resp = payService.handler(ppPaymentAddr, ppPaymentSingle, req, PayResp.class);
		} catch (Exception e) {
			resp = this.payException(e);
		}
		if (resp == null) {
			resp = new PayResp(req);
			resp.put(null, RespCode.P_001.name(), "支付返回支付结果为空");
		}
		this.payRespSyn(resp, order);
		return resp;
	}

	/**
	 * 执行批量支付订单
	 *
	 * @param req
	 * @param orders
	 * @return
	 */
	private PayResp processBatchTran(PayBatchReq req, List<ClsOrder> orders) {
		PayResp resp = null;
		try {
			resp = payService.handler(ppPaymentAddr, ppPaymentBatch, req, PayResp.class);
		} catch (Exception e) {
			resp = this.batchPayException(e);
		}
		this.payRespSyn(resp, orders);
		return resp;
	}

	/**
	 * 生成代收订单请求
	 *
	 * @param order
	 * @param transType
	 * @return
	 */
	private PayReq makePayReq(ClsOrder order, TransType transType) {
		PayReq req = new PayReq();
//		req.setExSystem(Constants.getPayCallbackSystem(order.getAcctingMode()));
		req.setPayOrg(order.getPayOrgCd());
		req.setOrderId(order.getOrderId().toString());
		req.setTransDate(order.getSetupDate());
		req.setTransAmt(order.getOrderAmt());
		req.setTransType(transType);
		req.setContrNo(order.getLoanAcctNo());
		req.setBillNo(order.getBillNo());
		req.setProductCd(order.getProductCd());

		req.setPayAccountType(PayAccountType.I);//指定对私支付
		return req;
	}

	/**
	 * 生产批量支付请求
	 *
	 * @param orders
	 * @param receive
	 * @return
	 */
	private PayBatchReq makePayBatchReq(List<ClsOrder> orders, TransType receive) {
		PayBatchReq req = new PayBatchReq();
		List<PayReq> list = Lists.newArrayList();
		for (ClsOrder order : orders) {
			list.add(this.makePayReq(order, receive));
		}
		req.setPayReqList(list);
		return req;
	}

	/**
	 * 检查订单
	 *
	 * @param order
	 */
	private boolean check(ClsOrder order) {
		if (order == null) {
			logger.error("调用支付系统订单不能为空， 未调用支付平台");
			return false;
		}
		return true;
	}

	private PayResp makeNullOrderPayResp() {
		PayResp pay = new PayResp();
		pay.put("", RespCode.E_001.name(), "支付订单不能为空");
		return pay;
	}

	/**
	 * 检查订单
	 *
	 * @param orders
	 */
	private boolean check(List<ClsOrder> orders) {
		if (orders == null || orders.isEmpty()) {
			logger.error("调用支付系统订单不能为空， 未调用支付平台");
			return false;
		}
		return true;
	}

}
