package cn.sunline.cls.own.service.tfd.deposit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.own.service.api.tfd.proto.TFDDepositReq;
import cn.sunline.cls.own.service.api.tfd.proto.TFDDepositResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 溢缴款转出 幂等处理
 * @author chenpengyu 13526652680
 * 2017年5月10日 下午4:45:05
 */
public class TFDDepositIdeFilter extends AbstractProcessFilter<ClsTxnContext<TFDDepositReq, TFDDepositResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private OrderInquirer OrderInquirer;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFDDepositReq, TFDDepositResp> context) {
		TFDDepositReq req = context.getReqInfo();
		
		//按外部流水号和外部系统号查订单 如果存在 直接返回成功
		ClsOrder order = OrderInquirer.findOrder(req.getExSystem(), req.getExTxnSeq());
		if(order != null) {
			logger.warn("溢缴款转出幂等处理, exTxnSeq:[{}], exSystem:[{}]", req.getExTxnSeq(), req.getExSystem());
			
			TFDDepositResp resp = context.getRespInfo();
			resp.setContrNo(order.getLoanAcctNo());
			resp.setAmount(req.getAmount());
			resp.setBillNo(order.getBillNo());
			resp.setOrderId(order.getOrderId().toString());
			
			context.setRespInfo(resp);
			
			return ExecuteStatus.STOP;
		}
		
		return ExecuteStatus.CONTINUE;
	}

}

