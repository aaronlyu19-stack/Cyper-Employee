package cn.sunline.cls.own.service.frontend;

import org.springframework.stereotype.Service;

import cn.sunline.cls.base.service.frontend.AbsClsFrontend;
import cn.sunline.cls.own.service.api.tnt.ClsOwnTNTService;
import cn.sunline.cls.own.service.api.tnt.proto.*;

@Service
public class ClsOwnTNTFrontend extends AbsClsFrontend implements ClsOwnTNTService {


	@Override
	public TNTWithdrawResp trialWithdraw(TNTWithdrawReq req) {
		TNTWithdrawResp resp = handler.handler(SERVICE_ID, "tntWithdraw", req, TNTWithdrawResp.class);
		return resp;
	}

	@Override
	public TNTReturnResp trialReturn(TNTReturnReq req) {
		TNTReturnResp resp = handler.handler(SERVICE_ID, "tntReturn", req, TNTReturnResp.class);
		return resp;
	}

	@Override
	public TNTAdvSettleResp trialAdvSettle(TNTAdvSettleReq req) {
		TNTAdvSettleResp resp = handler.handler(SERVICE_ID, "tntAdvSettle", req, TNTAdvSettleResp.class);
		return resp;
	}

	@Override
	public TNTLoanExtendResp trialLoanExtend(TNTLoanExtendReq req) {
		TNTLoanExtendResp resp = handler.handler(SERVICE_ID, "tntLoanExtend", req, TNTLoanExtendResp.class);
		return resp;
	}

	@Override
	public TNTCycleDayResp trialCycleDay(TNTCycleDayReq req) {
		TNTCycleDayResp resp = handler.handler(SERVICE_ID, "tntCycleDay", req, TNTCycleDayResp.class);
		return resp;
	}

	@Override
	public TNTShrinkResp trialShrink(TNTShrinkReq req) {
		TNTShrinkResp resp = handler.handler(SERVICE_ID, "tntShrink", req, TNTShrinkResp.class);
		return resp;
	}
}
