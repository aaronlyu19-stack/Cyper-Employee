package cn.sunline.cls.base.service.tfb.ppsyn;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.interest.IntSettleManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 支付结果同步 清空loan上在途金额
 * @author liruilin
 *
 */
public class TFBPPSynLoanTransitAmt extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>> {
	@Autowired
	private IntSettleManager intSettleManager;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
		PushReq req = context.getReqInfo();
		LoanInfo info = context.getLoanInfo();
		
		if(!info.getOrder().getOrderType().isRepay()){
			return ExecuteStatus.CONTINUE;
		}
		
		if(info.getLoan() != null && RespCode.isFailure(req.getRespCode())){
			intSettleManager.cleanTransitBnp(info.getLoan());
		}
		return ExecuteStatus.CONTINUE;
	}
}
