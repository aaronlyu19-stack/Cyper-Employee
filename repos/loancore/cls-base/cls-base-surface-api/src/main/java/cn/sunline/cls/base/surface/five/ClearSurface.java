package cn.sunline.cls.base.surface.five;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
 * <p>
 * CLS_ORDER Surface 接口
 * </p>
 * @version 1.0 2019-07-09 修改内容:初版
 */ 
public interface ClearSurface {

	/** 
	 * <p>
	 * 查询CLS_ORDER列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClearList(FetchRequest request) throws Exception;
	

	void save(ClsOrder order);

}
