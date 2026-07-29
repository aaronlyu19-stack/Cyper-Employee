package cn.sunline.cls.base.surface.loanManage;

import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/**
 * <p>
 * 五级分类审核表 Surface 接口
 * </p>
 * 
 * @version 1.0 2019-07-13 修改内容:初版
 */
public interface ClsFiveCheckSurface {

	/**
	 * <p>
	 * 查询五级分类审核表列表
	 * </p>
	 * 
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsFiveCheckList(FetchRequest request) throws Exception;
}
