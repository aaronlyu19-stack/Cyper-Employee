package cn.sunline.cls.base.surface.five;

import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
 * <p>
 * CLS_LOAN_EVENT Surface 接口
 * </p>
 * @version 1.0 2019-07-10 修改内容:初版
 */ 
public interface EventSurface {

	/** 
	 * <p>
	 * 查询CLS_LOAN_EVENT列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryEventList(FetchRequest request) throws Exception;
	

}
