package cn.sunline.cls.base.service.frontend;

import cn.sunline.cls.base.service.api.tnm.ClsBaseTNMService;
import cn.sunline.cls.base.service.api.tnm.proto.*;


public class ClsBaseTNMFrontend extends AbsClsFrontend implements ClsBaseTNMService {


	@Override
	public TNMLimitResp maintainLimit(TNMLimitReq req) {
		TNMLimitResp resp = handler.handler(SERVICE_ID, "tnmLimit", req, TNMLimitResp.class);
		return resp;
	}

	@Override
	public TNMCustCardResp maintainCustCard(TNMCustCardReq req) {
		TNMCustCardResp resp = handler.handler(SERVICE_ID, "tnmCustCard", req, TNMCustCardResp.class);
		return resp;
	}

	@Override
	public TNMContractCardResp maintainContrCard(TNMContractCardReq req) {
		TNMContractCardResp resp = handler.handler(SERVICE_ID, "tnmContractCard", req, TNMContractCardResp.class);
		return resp;
	}

	@Override
	public TNMMobileAdjResp maintainMobile(TNMMobileAdjReq req) {
		TNMMobileAdjResp resp = handler.handler(SERVICE_ID, "tnmMobile", req, TNMMobileAdjResp.class);
		return resp;
	}

	@Override
	public TNMCustFloatRateResp maintainCustFloatRate(TNMCustFloatRateReq req) {
		TNMCustFloatRateResp resp = handler.handler(SERVICE_ID, "tnmCustFloatRate", req, TNMCustFloatRateResp.class);
		return resp;
	}
}
