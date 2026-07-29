package cn.sunline.cls.own.service.tfc.repay.deduct;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsRepayReg;
import cn.sunline.cls.own.service.api.tfc.repay.proto.DeductReq;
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
public class TFCDeductProcPayFilter extends AbstractProcessFilter<ClsTxnContext<DeductReq, RepayResp>> {

	@Autowired
	private LoadService loadService;
	@Autowired
	private PayCaller payCaller;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<DeductReq, RepayResp> context) {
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
