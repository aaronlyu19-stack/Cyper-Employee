package cn.sunline.cls.own.service.api.tfc;

import cn.sunline.cls.own.service.api.tfc.adv.proto.*;
import cn.sunline.cls.own.service.api.tfc.compen.proto.CompenReq;
import cn.sunline.cls.own.service.api.tfc.compen.proto.CompenResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.*;
import cn.sunline.cls.own.service.api.tfc.shrink.proto.TFCShrinkReq;
import cn.sunline.cls.own.service.api.tfc.shrink.proto.TFCShrinkResp;

public interface ClsOwnTFCService {
	/**
	 * 退货
	 * @param req
	 * @return
	 */
	TFCReturnResp loanReturn(TFCReturnReq req);

	/**
	 * 退货重提
	 * @param req
	 * @return
	 */
	TFCRetryReturnResp loanRetryRetrun(TFCRetryReturnReq req);

	/**
	 * 提前结清
	 * @param req
	 * @return
	 */
	TFCAdvSettleResp loanAdvSettle(TFCAdvSettleReq req);

	/**
	 * 离线提前结清
	 * @param req
	 * @return
	 */
	TFCAdvSettleOfflineResp loanAdvSettleOffline(TFCAdvSettleOfflineReq req);

	/**
	 * 客户在线还款
	 * @param req
	 * @return
	 */
	RepayResp repayOnline(CustRepayReq req);

	/**
	 * 客户离线还款
	 * @param req
	 * @return
	 */
	RepayResp repayOffline(OfflineRepayReq req);

	/**
	 * 系统划扣还款 逾期后催收系统调用服务扣款
	 * @param req
	 * @return
	 */
	RepayResp repayDeduct(DeductReq req);

	/**
	 * 客户按期还款
	 * @param req
	 * @return
	 */
	RepayResp repayTerm(TermRepayReq req);

	/**
	 * 客户按期离线还款
	 * @param req
	 * @return
	 */
	RepayResp repayTermOffline(TermRepayReq req);

	/**
	 * 全额回购
	 * @return
	 */
	CompenResp redeem(CompenReq req);

	/**
	 * 缩额（摊薄）
	 */
	TFCShrinkResp loanShrink(TFCShrinkReq req);
}
