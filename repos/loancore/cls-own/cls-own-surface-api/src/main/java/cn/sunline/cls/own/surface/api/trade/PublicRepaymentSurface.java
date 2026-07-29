package cn.sunline.cls.own.surface.api.trade;

import cn.sunline.cls.own.surface.api.trade.protocol.PublicRepaymentReq;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
 * <p>
 * CLS_BANK_FLOW : 对公银行流水表 Surface 接口
 * </p>
 * @version 1.0 2019-07-22 修改内容:初版
 */ 
public interface PublicRepaymentSurface {
	/** 
	 * <p>
	 * 查询CLS_BANK_FLOW : 对公银行流水表列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsBankFlowList(FetchRequest request) throws Exception;
	/** 
	 * <p>
	 * 查询承诺对公还款
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsRepayRegList(FetchRequest request) throws Exception;
	/** 
	 * <p>
	 * 查询还款计划列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsRepaySchList(FetchRequest request) throws Exception;
	String queryBillNo(String txnAmt, String xfrAcctNo, String xfrAcctName);
	void save(PublicRepaymentReq param);
}
