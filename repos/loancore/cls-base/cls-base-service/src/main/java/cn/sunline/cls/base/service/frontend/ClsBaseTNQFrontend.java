package cn.sunline.cls.base.service.frontend;

import cn.sunline.cls.base.service.api.tnq.ClsBaseTNQService;
import cn.sunline.cls.base.service.api.tnq.proto.*;


public class ClsBaseTNQFrontend extends AbsClsFrontend implements ClsBaseTNQService {

	@Override
	public TNQProductGroupResp queryProductGroup(TNQProductGroupReq req) {
		TNQProductGroupResp resp = handler.handler(SERVICE_ID, "tnqProductGroup", req, TNQProductGroupResp.class);
		return resp;
	}

	@Override
	public TNQProductResp queryProduct(TNQProductReq req) {
		TNQProductResp resp = handler.handler(SERVICE_ID, "tnqProduct", req, TNQProductResp.class);
		return resp;
	}

	@Override
	public TNQContractStatusResp queryContractStatus(TNQContractStatusReq req) {
		TNQContractStatusResp resp = handler.handler(SERVICE_ID, "tnqContractStatus", req, TNQContractStatusResp.class);
		return resp;
	}

	@Override
	public TNQContractResp queryContract(TNQContractReq req) {
		TNQContractResp resp = handler.handler(SERVICE_ID, "tnqContract", req, TNQContractResp.class);
		return resp;
	}

	@Override
	public TNQCustCardResp queryCustCard(TNQCustCardReq req) {
		TNQCustCardResp resp = handler.handler(SERVICE_ID, "tnqCustCard", req, TNQCustCardResp.class);
		return resp;
	}

	@Override
	public TNQCustInfoResp queryCustInfo(TNQCustInfoReq req) {
		TNQCustInfoResp resp = handler.handler(SERVICE_ID, "tnqCustInfo", req, TNQCustInfoResp.class);
		return resp;
	}

	@Override
	public TNQLimitResp queryLimit(TNQLimitReq req) {
		TNQLimitResp resp = handler.handler(SERVICE_ID, "tnqLimit", req, TNQLimitResp.class);
		return resp;
	}


	@Override
	public TNQOrderResp queryOrder(TNQOrderReq req) {
		TNQOrderResp resp = handler.handler(SERVICE_ID, "tnqOrder", req, TNQOrderResp.class);
		return resp;
	}
}
