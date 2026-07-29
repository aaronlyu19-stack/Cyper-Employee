package cn.sunline.cls.own.service.frontend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.service.frontend.AbsClsFrontend;
import cn.sunline.cls.own.service.api.tfm.ClsOwnTFMService;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCycleDayReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCycleDayResp;
import cn.sunline.cls.own.service.api.tfm.proto.TFMLoanExtendReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMLoanExtendResp;

@Service
public class ClsOwnTFMFrontend extends AbsClsFrontend implements ClsOwnTFMService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
	@Override
	public TFMLoanExtendResp loanExtend(TFMLoanExtendReq req) {
	    logger.debug("开始调用");
        TFMLoanExtendResp resp = handler.handler(SERVICE_ID, "tfmLoanExtend", req, TFMLoanExtendResp.class);
        logger.debug("调用结束");
		return resp;
	}

	@Override
	public TFMCycleDayResp cycleDayAdj(TFMCycleDayReq req) {
		TFMCycleDayResp resp = handler.handler(SERVICE_ID, "tfmCycleDay", req, TFMCycleDayResp.class);
		return resp;
	}
}
