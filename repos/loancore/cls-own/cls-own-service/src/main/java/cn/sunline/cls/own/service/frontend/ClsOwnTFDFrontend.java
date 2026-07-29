package cn.sunline.cls.own.service.frontend;

import org.springframework.stereotype.Service;

import cn.sunline.cls.base.service.frontend.ClsBaseTFDFrontend;
import cn.sunline.cls.own.service.api.tfd.ClsOwnTFDService;
import cn.sunline.cls.own.service.api.tfd.proto.TFDDepositReq;
import cn.sunline.cls.own.service.api.tfd.proto.TFDDepositResp;

@Service
public class ClsOwnTFDFrontend extends ClsBaseTFDFrontend implements ClsOwnTFDService {

	@Override
	public TFDDepositResp tfdDeposit(TFDDepositReq req) {
		TFDDepositResp resp = handler.handler(SERVICE_ID, "tfdDeposit", req, TFDDepositResp.class);
		return resp;
	}

}
