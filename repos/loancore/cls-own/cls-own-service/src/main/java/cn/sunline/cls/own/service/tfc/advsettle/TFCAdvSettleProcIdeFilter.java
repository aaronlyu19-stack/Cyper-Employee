package cn.sunline.cls.own.service.tfc.advsettle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfc.adv.proto.TFCAdvSettleReq;
import cn.sunline.cls.own.service.api.tfc.adv.proto.TFCAdvSettleResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 提前结清 幂等处理
 * @author zhangdb
 */
public class TFCAdvSettleProcIdeFilter extends AbstractProcessFilter<ClsTxnContext<TFCAdvSettleReq, TFCAdvSettleResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private OrderInquirer orderInquirer;
	@Autowired
	private ContrInquirer contrInquirer;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFCAdvSettleReq, TFCAdvSettleResp> context) {
		TFCAdvSettleReq req = context.getReqInfo();
		
		//按外部流水号和外部系统号查订单 如果存在 直接返回成功
		ClsOrder order = orderInquirer.findOrder(req.getExSystem(), req.getExTxnSeq());
		if(order != null) {
			logger.warn("提前结清幂等处理, exTxnSeq:[{}], exSystem:[{}]", req.getExTxnSeq(), req.getExSystem());
			//按合同号去查合同
			ClsLoanAcct clsContract = contrInquirer.findContrByContrNo(order.getLoanAcctNo());
			//组装返回对象
			TFCAdvSettleResp resp = context.getRespInfo();
			resp.setContrNo(order.getLoanAcctNo());
			resp.setRepayAmt(order.getDealAmt());
			resp.setBillNo(order.getBillNo());
			resp.setApplyNo(clsContract.getApplyNo());
			
			context.setRespInfo(resp);
			
			return ExecuteStatus.STOP;
		}
		
		return ExecuteStatus.CONTINUE;
	}

}

