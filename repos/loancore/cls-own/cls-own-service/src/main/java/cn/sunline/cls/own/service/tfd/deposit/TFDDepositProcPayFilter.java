package cn.sunline.cls.own.service.tfd.deposit;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.own.service.api.tfd.proto.TFDDepositReq;
import cn.sunline.cls.own.service.api.tfd.proto.TFDDepositResp;
import cn.sunline.cls.base.service.comm.PayCaller;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 溢缴款转出
 * 支付事务
 * @author chenpengyu 13526652680
 * 2017年5月23日 下午4:54:53
 */
public class TFDDepositProcPayFilter extends AbstractProcessFilter<ClsTxnContext<TFDDepositReq, TFDDepositResp>> {

	@Autowired
	private PayCaller payCaller;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFDDepositReq, TFDDepositResp> context) {
		// 推送订单到支付平台
		payCaller.payOrder(context.getLoanInfo().getOrder(), context);
		return ExecuteStatus.CONTINUE;
	}
	
	
}
