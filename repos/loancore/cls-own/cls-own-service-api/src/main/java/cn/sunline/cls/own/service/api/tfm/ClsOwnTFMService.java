package cn.sunline.cls.own.service.api.tfm;

import cn.sunline.cls.own.service.api.tfm.proto.TFMCycleDayReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCycleDayResp;
import cn.sunline.cls.own.service.api.tfm.proto.TFMLoanExtendReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMLoanExtendResp;

public interface ClsOwnTFMService {

	/**
	 * 展期
	 * @param req
	 * @return
	 */
	TFMLoanExtendResp loanExtend(TFMLoanExtendReq req);

	/**
	 * 周期日调整
	 * @param req
	 * @return
	 */
	TFMCycleDayResp cycleDayAdj(TFMCycleDayReq req);
}
