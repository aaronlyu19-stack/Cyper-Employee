package cn.sunline.cls.base.service.frontend;

import cn.sunline.cls.base.service.api.tfd.ClsBaseTFDService;
import cn.sunline.cls.base.service.api.tfd.proto.*;


public class ClsBaseTFDFrontend extends AbsClsFrontend implements ClsBaseTFDService {

	@Override
	public TFDSetupWithdrawResp setupWithdraw(TFDSetupWithdrawReq req) {
		TFDSetupWithdrawResp resp = handler.handler(SERVICE_ID, "tfdSetupWithdraw", req, TFDSetupWithdrawResp.class);
		return resp;
	}

	@Override
	public TFDWithdrawResp withdraw(TFDWithdrawReq req) {
		TFDWithdrawResp resp = handler.handler(SERVICE_ID, "tfdWithdraw", req, TFDWithdrawResp.class);
		return resp;
	}

	@Override
	public TFDLoanBatchRecommitResp loanBatchRecommit(TFDLoanBatchRecommitReq req) {
		TFDLoanBatchRecommitResp resp = handler.handler(SERVICE_ID, "tfdLoanBatchRecommit", req, TFDLoanBatchRecommitResp.class);
		return resp;
	}

}
