package cn.sunline.cls.own.service.tfc.repay;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 还款幂等
 * @author liruilin
 *
 */
public class TFCRepayIdeFilter extends AbstractProcessFilter<ClsTxnContext<RepayReq, RepayResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private OrderInquirer orderInquirer;

	@Override
	public ExecuteStatus process(ClsTxnContext<RepayReq, RepayResp> context) {
		RepayReq req = context.getReqInfo();
		ClsOrder order = orderInquirer.findOrder(req.getExSystem(), req.getExTxnSeq());

		RepayResp resp = context.getRespInfo();
		resp.setContrNo(req.getContrNo());
		resp.setBillNo(req.getBillNo());
		resp.setRepayAmt(req.getRepayAmt());

		if(order != null){
			logger.warn("还款幂等，外部系统[{}]外部交易流水[{}]的还款已受理，订单编号为[{}]", req.getExSystem(), req.getExTxnSeq(), order.getOrderId());
			resp.setOrderId(order.getOrderId());
			return ExecuteStatus.STOP;
		}

		return ExecuteStatus.CONTINUE;
	}
}
