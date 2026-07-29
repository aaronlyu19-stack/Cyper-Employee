package cn.sunline.cls.own.service.api.tnt;

import cn.sunline.cls.own.service.api.tnt.proto.*;

public interface ClsOwnTNTService {
	/**
	 * 借款试算
	 * @param req
	 * @return
	 */
	TNTWithdrawResp trialWithdraw(TNTWithdrawReq req);

	/**
	 * 退货试算
	 * @param req
	 * @return
	 */
	TNTReturnResp trialReturn(TNTReturnReq req);

	/**
	 * 提前结清试算
	 * @param req
	 * @return
	 */
	TNTAdvSettleResp trialAdvSettle(TNTAdvSettleReq req);

	/**
	 * 展期试算
	 * @param req
	 * @return
	 */
	TNTLoanExtendResp trialLoanExtend(TNTLoanExtendReq req);

	/**
	 * 账单日变更试算
	 */
	TNTCycleDayResp trialCycleDay(TNTCycleDayReq req);

	/**
	 * 缩额（摊薄）
	 * @param req
	 * @return
	 */
	TNTShrinkResp trialShrink(TNTShrinkReq req);
}
