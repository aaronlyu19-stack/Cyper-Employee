package cn.sunline.cls.own.service.tfd.overPayOut;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsAcctFlow;
import cn.sunline.cls.own.service.api.tfd.proto.TFDOverPayOutReq;
import cn.sunline.cls.own.service.api.tfd.proto.TFDOverPayOutResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 溢缴款转出 幂等处理
 * @author gaomeiling
 *
 */
public class TFDOverPayOutIdeFilter extends AbstractProcessFilter<ClsTxnContext<TFDOverPayOutReq, TFDOverPayOutResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private OrderInquirer OrderInquirer;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFDOverPayOutReq, TFDOverPayOutResp> context) {
		TFDOverPayOutReq req = context.getReqInfo();
		//按外部流水号查CLS_ACCT_FLOW订单号 如果存在 直接返回成功
		ClsAcctFlow acctFlow = OrderInquirer.findAcctFlowOrder(req.getExTxnSeq());
		if(null != acctFlow) {
			logger.warn("溢缴款转出幂等处理, exTxnSeq:[{}]", req.getExTxnSeq());
			TFDOverPayOutResp resp = context.getRespInfo();
			resp.setUid(req.getUid());
			resp.setAcctNo(acctFlow.getAcctNo());
			resp.setDepositAmt(req.getDepositAmt());
			context.setRespInfo(resp);
			return ExecuteStatus.STOP;
		}
		
		return ExecuteStatus.CONTINUE;
	}

}

