package cn.sunline.cls.own.surface;

import java.util.List;

import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.cls.own.infrastructure.model.bo.BClsLimit;

/** 
 * <p>
 * CLS_LIMIT Surface 接口
 * </p>
 * @version 1.0 2019-05-21 修改内容:初版
 */ 
public interface ClsLimitSurface {

	/** 
	 * <p>
	 * 查询CLS_LIMIT列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsLimitList(FetchRequest request) throws Exception;
	
	/** 
	 * <p>
	 * 查询所有CLS_LIMIT
	 * </p>
	 * @return
	 * @throws Exception
	 */
	List<BClsLimit> findAllClsLimit() throws Exception;

	/** 
	 * <p>
	 * 查询CLS_LIMIT详情
	 * </p>
	 * @return
	 * @throws Exception
	 */
	BClsLimit findClsLimitByLmtId(Long lmtId) throws Exception;

	/** 
	 * <p>
	 * 新增CLS_LIMIT
	 * </p>
	 * @param clsLimit
	 * @throws Exception
	 */
	void addClsLimit(BClsLimit clsLimit) throws Exception;

	/** 
	 * <p>
	 * 修改CLS_LIMIT
	 * </p>
	 * @param clsLimit
	 * @throws Exception
	 */
	void updClsLimit(BClsLimit clsLimit) throws Exception;

	/** 
	 * <p>
	 * 根据ids删除CLS_LIMITs
	 * </p>
	 * @throws Exception
	 */
	void delClsLimitByLmtIds(List<Long> lmtIds) throws Exception;

}
