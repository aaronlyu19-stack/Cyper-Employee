package cn.sunline.cls.own.service.tfb.reposting;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 重写幂等 不跑支付同步的 LoanTransitAmt 和 OrderUpdate
 * @author chenpengyu 13526652680
 * 2017年6月1日 下午2:43:26
 */
public class TFBRepostingIdeFilter extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private LoadService loadService;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
		PushReq req = context.getReqInfo();
		PushResp resp = context.getRespInfo();
		resp.setRespCode(RespCode.S_000.name());
		resp.setRespDesc(RespCode.S_000.getDesc());
		
		String orderId = null;
		
		try {
			orderId = req.getOrderId();
			
			logger.debug("重入账orderId[{}]", req.getOrderId());
		} catch (Exception e) {
			RespCode.E_001.exception("非法的订单号");
		}
		ClsOrder order = loadService.loadOrder(context, orderId);
		
		if(order == null){
			logger.error("重入账tfbReposting，找不到支付订单，订单编号:[{}]", req.getOrderId());
			RespCode.E_001.exception("找不到指定编号的支付订单");
		} else if(! (order.getOrderStatus().equals(OrderStatus.S) && order.getPostingFlag().equals(PostingFlag.FFF))) {
			logger.warn("重入账，订单[{}]状态为[{}]，不执行重入账 ", order.getOrderId(), order.getOrderStatus());
			return ExecuteStatus.STOP;
		}
		return ExecuteStatus.CONTINUE;
	}
	
	
}
