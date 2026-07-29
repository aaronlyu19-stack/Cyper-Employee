package cn.sunline.cls.own.surface.api.trade;

import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/**
 * <p>
 * TODO 完善类描述：贷款管理api
 * </p>
 *
 * @version 1.0 2017/4/17 yangwq 修改内容:初版
 */
public interface LoanManagerSurface {
	
	/** 
	 * <p>
	 * 放款管理列表数据
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsLoanManList(FetchRequest request) throws Exception;	
	FetchResponse<?> queryTrClsLoanManList(FetchRequest request) throws Exception;	
	/** 
	 * <p>
	 * 重提
	 * </p>
	 * @return
	 * @throws Exception
	 */
	void revisit(String[] loanRegIds) throws Exception;
	/** 
	 * <p>
	 * 撤销
	 * </p>
	 * @return
	 * @throws Exception
	 */
	void revoke(String[] loanRegId, String revokeReason, String revokeMemo);
}
