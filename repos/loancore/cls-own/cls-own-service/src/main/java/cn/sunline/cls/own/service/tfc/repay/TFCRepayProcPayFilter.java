package cn.sunline.cls.own.service.tfc.repay;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsRepayReg;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.comm.PayCaller;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.param.enums.RepayRegStatus;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PayResp;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 调用支付
 * @author liruilin
 *
 */
public class TFCRepayProcPayFilter extends AbstractProcessFilter<ClsTxnContext<RepayReq, RepayResp>> {

	@Autowired
	private PayCaller payCaller;
	@Autowired
	private LoadService loadService;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<RepayReq, RepayResp> context) {
		// 推送订单到支付平台
		PayResp payResp = payCaller.deductOrder(context.getLoanInfo().getOrder(), context);
		if(RespCode.isFailure(payResp.getRespCode())){
			if(context.getLoanInfo().getRepayReg() != null){
				ClsRepayReg repayReg = loadService.retrieveRepayReg(context, context.getLoanInfo().getOrder().getOrderId());
				repayReg.setRepayRegStatus(RepayRegStatus.V);
			}
		}
		return ExecuteStatus.CONTINUE;
	}
}
