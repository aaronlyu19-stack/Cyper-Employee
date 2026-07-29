package cn.sunline.cls.base.service.api.tnm;

import cn.sunline.cls.base.service.api.tnm.proto.*;

public interface ClsBaseTNMService {

	/**
	 * 额度调整接口
	 * @param req
	 * @return
	 */
	TNMLimitResp maintainLimit(TNMLimitReq req);

	/**
	 * 客户卡包银行卡维护
	 * @param req
	 * @return
	 */
	TNMCustCardResp maintainCustCard(TNMCustCardReq req);

	/**
	 * 合同银行卡维护
	 * @param req
	 * @return
	 */
	TNMContractCardResp maintainContrCard(TNMContractCardReq req);

	/**
	 * 手机号维护
	 * @param req
	 * @return
	 */
	TNMMobileAdjResp maintainMobile(TNMMobileAdjReq req);

	/**
	 * 维护客户浮动利率
	 * @param req
	 * @return
	 */
	TNMCustFloatRateResp maintainCustFloatRate(TNMCustFloatRateReq req);
}
