package cn.sunline.cls.base.service.tfd.loanrecommit;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.base.service.api.tfd.proto.TFDLoanBatchRecommitReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDLoanBatchRecommitResp;
import cn.sunline.cls.base.service.comm.PayCaller;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 批量放款重提接口
 * @author chenpengyu 13526652680
 * 2017年5月3日 下午4:47:10
 */
public class TFDRedrawingProcPayFilter extends AbstractProcessFilter<ClsTxnContext<TFDLoanBatchRecommitReq, TFDLoanBatchRecommitResp>>  {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private PayCaller payCaller;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFDLoanBatchRecommitReq, TFDLoanBatchRecommitResp> context) {
		logger.debug("放款重提推送支付系统");
		List<ClsOrder> orderList = context.getOrderList();
		
		if(orderList != null && orderList.size() > 0) {
			 payCaller.payOrders(orderList, context);
		}
		
		return ExecuteStatus.CONTINUE;
	}
	
}
