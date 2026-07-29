package cn.sunline.cls.own.service.tfc.repay.stmt;

import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfc.repay.proto.CustRepayStmtReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayStmtReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayStmtResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 按账单还款幂等
 * @author tanghaitao
 *
 */
public class TFCRepayStmtIdeFilter extends AbstractProcessFilter<ClsTxnContext<RepayStmtReq, RepayStmtResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private OrderInquirer orderInquirer;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<RepayStmtReq, RepayStmtResp> context) {
		RepayStmtReq req = context.getReqInfo();
		ClsOrder order = orderInquirer.findOrder(null,req.getExTxnSeq());

		RepayStmtResp resp = context.getRespInfo();
		resp.setContrNo(req.getContrNo());
		resp.setStmtNo(req.getStmtNo());
//		resp.setRepayAmt(req.getRepayAmt());
		
		if(order != null){
			logger.warn("还款幂等，外部交易流水[{}]的还款已受理，订单编号为[{}]", req.getExTxnSeq(), order.getOrderId());
			resp.setOrderId(order.getOrderId());
			return ExecuteStatus.STOP;
		}
		
		return ExecuteStatus.CONTINUE;
	}
}
