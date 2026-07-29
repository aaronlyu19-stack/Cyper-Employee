package cn.sunline.cls.own.service.frontend;

import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.service.frontend.AbsClsFrontend;
import cn.sunline.cls.own.service.api.tfc.ClsOwnTFCService;
import cn.sunline.cls.own.service.api.tfc.adv.proto.*;
import cn.sunline.cls.own.service.api.tfc.compen.proto.CompenReq;
import cn.sunline.cls.own.service.api.tfc.compen.proto.CompenResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.*;
import cn.sunline.cls.own.service.api.tfc.shrink.proto.TFCShrinkReq;
import cn.sunline.cls.own.service.api.tfc.shrink.proto.TFCShrinkResp;


@Service
public class ClsOwnTFCFrontend extends AbsClsFrontend implements ClsOwnTFCService {
	private org.slf4j.Logger logger = LoggerFactory.getLogger(getClass());

	@Override
		public TFCReturnResp loanReturn(TFCReturnReq req) {
		TFCReturnResp resp = handler.handler(SERVICE_ID, "tfcReturn", req, TFCReturnResp.class);
		return resp;
	}

	@Override
	public TFCRetryReturnResp loanRetryRetrun(TFCRetryReturnReq req) {
		TFCRetryReturnResp resp = handler.handler(SERVICE_ID, "tfcRetryReturn", req, TFCRetryReturnResp.class);
		return resp;
	}

	@Override
	public TFCAdvSettleResp loanAdvSettle(TFCAdvSettleReq req) {
		TFCAdvSettleResp resp = handler.handler(SERVICE_ID, "tfcAdvSettle", req, TFCAdvSettleResp.class);
		return resp;
	}

	@Override
	public TFCAdvSettleOfflineResp loanAdvSettleOffline(TFCAdvSettleOfflineReq req) {
		TFCAdvSettleOfflineResp resp = handler.handler(SERVICE_ID, "tfcAdvSettleOffline", req, TFCAdvSettleOfflineResp.class);
		return resp;
	}

	@Override
	public RepayResp repayOnline(CustRepayReq req) {
		RepayResp resp = handler.handler(SERVICE_ID, "tfcRepayOnline", req, RepayResp.class);
		return resp;
	}

	@Override
	public RepayResp repayOffline(OfflineRepayReq req) {
		RepayResp resp = handler.handler(SERVICE_ID, "tfcRepayOffline", req, RepayResp.class);
		return resp;
	}

	@Override
	public RepayResp repayDeduct(DeductReq req) {
		RepayResp resp = handler.handler(SERVICE_ID, "tfcRepayDeduct", req, RepayResp.class);
		return resp;
	}

	@Override
	public RepayResp repayTerm(TermRepayReq req) {
		RepayResp resp = handler.handler(SERVICE_ID, "tfcRepayTerm", req, RepayResp.class);
		return resp;
	}

	@Override
	public RepayResp repayTermOffline(TermRepayReq req) {
		RepayResp resp = handler.handler(SERVICE_ID, "tfcRepayTermOffline", req, RepayResp.class);
		return resp;
	}

	@Override
	public CompenResp redeem(CompenReq req) {
		CompenResp resp = handler.handler(SERVICE_ID, "tfcRedeem", req, CompenResp.class);
		return resp;
	}

	@Override
	public TFCShrinkResp loanShrink(TFCShrinkReq req) {
		TFCShrinkResp resp = handler.handler(SERVICE_ID, "tfcShrink", req, TFCShrinkResp.class);
		return resp;
	}
}
