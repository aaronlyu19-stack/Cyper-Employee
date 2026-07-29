package cn.sunline.cls.param.surface;

import java.util.List;
import java.util.Map;

import cn.sunline.cls.param.def.loan.fee.MulctTable;
import cn.sunline.cls.param.surface.api.protocol.item.MulctTableItem;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
 * <p>
 * 参数 Surface 接口
 * </p>
 * @version 1.0 2019-05-14 修改内容:初版
 */ 
public interface MulctTableSurface {

	
	
	/**
	 * 查询参数列表
	 * @param request
	 * @param clazz
	 * @return
	 * @throws Exception
	 */
	FetchResponse getFetchResponst(FetchRequest request,MulctTable mulctTable) throws Exception;
	
	/** 
	 * <p>
	 * 查询所有参数
	 * </p>
	 * @return
	 * @throws Exception
	 */
	List<MulctTable> findAllMulctTable() throws Exception;

	/** 
	 * <p>
	 * 查询参数详情
	 * </p>
	 * @return
	 * @throws Exception
	 */
	MulctTableItem findMulctTableById(String mulctTableCd) throws Exception;

	/** 
	 * <p>
	 * 新增参数
	 * </p>
	 * @param tmPrmObject
	 * @throws Exception
	 */
	void addMulctTable(MulctTableItem mulct) throws Exception;

	
	/** 
	 * <p>
	 * 修改参数
	 * </p>
	 * @param tmPrmObject
	 * @throws Exception
	 */
	void updMulctTable(MulctTableItem mulct) throws Exception;

	/** 
	 * <p>
	 * 根据ids删除参数s
	 * </p>
	 * @throws Exception
	 */
	void delMulctTableByIds(String [] mulctTableCds) throws Exception;

	
	/**
     * 查询所有的罚金数据，生成map集合
     * @return
     */
	Map<String, String> getSelectMulctData();
}
