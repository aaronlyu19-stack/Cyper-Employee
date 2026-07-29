package cn.sunline.cls.own.service.tfc.repay.offline;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineRepayReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

public class TFCRepayOfflineLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<OfflineRepayReq, RepayResp>> {
	
	@Override
	public ExecuteStatus process(ClsTxnContext<OfflineRepayReq, RepayResp> context) {
		OfflineRepayReq req = context.getReqInfo();
		
		
		// 对公还款的参数校验
		if (null != req.getCorpRepay() && req.getCorpRepay().getBooleanValue()) {
			if (null == req.getBankFlowNo())
				RespCode.E_001.exception("对公还款时[bankFlowNo]必传");
		}
		
		return ExecuteStatus.CONTINUE;
	}

}
