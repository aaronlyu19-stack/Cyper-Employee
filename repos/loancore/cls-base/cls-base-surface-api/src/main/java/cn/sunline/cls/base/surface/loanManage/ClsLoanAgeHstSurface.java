package cn.sunline.cls.base.surface.loanManage;

import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
 * <p>
 * CLS_LOAN_AGE_HST : 借据账龄历史表 Surface 接口
 * </p>
 * @version 1.0 2019-07-14 修改内容:初版
 */ 
public interface ClsLoanAgeHstSurface {

	/** 
	 * <p>
	 * 查询CLS_LOAN_AGE_HST : 借据账龄历史表列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsLoanAgeHstList(FetchRequest request) throws Exception;
	

}
