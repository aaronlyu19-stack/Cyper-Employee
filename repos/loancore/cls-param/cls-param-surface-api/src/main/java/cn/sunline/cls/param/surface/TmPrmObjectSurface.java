package cn.sunline.cls.param.surface;

import java.util.List;

import cn.sunline.cls.param.infrastructure.model.bo.BPcmPrmObject;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
 * <p>
 * 参数 Surface 接口
 * </p>
 * @version 1.0 2019-05-14 修改内容:初版
 */ 
public interface TmPrmObjectSurface {

	/** 
	 * <p>
	 * 查询参数列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryTmPrmObjectList(FetchRequest request) throws Exception;
	
	/** 
	 * <p>
	 * 查询所有参数
	 * </p>
	 * @return
	 * @throws Exception
	 */
	List<BPcmPrmObject> findAllTmPrmObject() throws Exception;

	/** 
	 * <p>
	 * 查询参数详情
	 * </p>
	 * @return
	 * @throws Exception
	 */
	BPcmPrmObject findTmPrmObjectById(Integer id) throws Exception;

	/** 
	 * <p>
	 * 新增参数
	 * </p>
	 * @param tmPrmObject
	 * @throws Exception
	 */
	void addTmPrmObject(BPcmPrmObject tmPrmObject) throws Exception;

	/** 
	 * <p>
	 * 修改参数
	 * </p>
	 * @param tmPrmObject
	 * @throws Exception
	 */
	void updTmPrmObject(BPcmPrmObject tmPrmObject) throws Exception;

	/** 
	 * <p>
	 * 根据ids删除参数s
	 * </p>
	 * @throws Exception
	 */
	void delTmPrmObjectByIds(List<Integer> ids) throws Exception;

}
