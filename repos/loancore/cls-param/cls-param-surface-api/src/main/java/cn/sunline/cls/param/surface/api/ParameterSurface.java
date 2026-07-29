package cn.sunline.cls.param.surface.api;

import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/** 
 * <p>
 * 参数服务，仅限于参数页面编辑参数使用
 * </p>
 * @version 1.0 2017年5月27日 linxiaocheng 修改内容:初版
 */ 
public interface ParameterSurface {
	
	
    /**
     * @param key : 参数唯一标识
     * @param clazz: 参数Class对象
     * @return 参数对象
     * @exception
     * @author zzq
     * @date 2020/4/26 4:30 下午
     * <p>
     *      通过参数 key、class 获取对应的参数对象
     * </p>
     */
	public <T> T getParameterObject(String key, Class<T> clazz);

	/**
	 * @param paramClazz : 参数Class 对象
     * @return  参数主键和参数的映射集合
	 * @exception
	 * @author zzq
	 * @date 2020/4/26 4:32 下午
	 * <p>
	 *     通过 class 获取参数对象列表  key: 主键  value: 参数对象
	 * </p>
	 */
	public <T extends Serializable> Map<String, T> retrieveParameterObject(Class<T> paramClazz);

	/**
	 * @param clazz  : 参数Class 对象
     * @return 符合该类型的所有参数
	 * @exception
	 * @author zzq
	 * @date 2020/4/26 4:33 下午
	 * <p>
	 *      根据类型获取参数
	 * </p>
	 */
	public <T> List<T> getParameterObject(Class<T> clazz) ;

	/**
	 * @return
	 * @exception
	 * @author zzq
	 * @date 2020/4/26 4:34 下午
	 * <p>
	 *     更新参数
	 * </p>
	 */
	public <T> String updateParameterObject(String key,String  paramName, T obj,Boolean... approval) throws ProcessException;

	/**
	 * @return
	 * @exception
	 * @author zzq
	 * @date 2020/4/26 4:35 下午
	 * <p>
	 *     根据类型、参数主键来删除参数
	 * </p>
	 */
	public <T> void deleteParameterObject(String key, Class<T> clazz) throws ProcessException;

	/**
	 * @return
	 * @exception
	 * @author zzq
	 * @date 2020/4/26 4:36 下午
	 * <p>
	 *     多条参数删除
	 * </p>
	 */
	public <T> void deleteParameterObjectList(List<String> key, Class<T> clazz) throws ProcessException;

	/**
	 * @return
	 * @exception
	 * @author zzq
	 * @date 2020/4/26 4:36 下午
	 * <p>
	 *     新增参数
	 * </p>
	 */
	public void addNewParameter(String key,String paramName , Object param) throws ProcessException;
	
 
	/**
	 * 由于unifiedParameterService.getFetchResponse查询数据是返回所有记录<br>
	 * 目前处理逻辑：从数据库获取某Class的所有List，在此处进行分页或表单条件查询【暂不支持排序】<br>
	 *
	 * @param request
	 * @param clazz
	 * @return
	 * @throws Exception
	 * @see [类、类#方法、类#成员]
	 */
	@SuppressWarnings({"rawtypes"})
	public FetchResponse getFetchResponse(FetchRequest request, Class<?> clazz);
	
	/**
	 * 区分分期产品和贷款参数定义列表
	 * 
	 * @param request
	 * @param clazz
	 * @param loanType
	 * @return
	 */
	@SuppressWarnings({"rawtypes"})
	public FetchResponse getLoanFetchResponse(FetchRequest request, Class<?> clazz, String loanType);


	/**
	 * @return
	 * @exception
	 * @author zzq
	 * @date 2020/6/28 4:07 下午
	 * <p>
	 *     判断name 是否在pcm_prm 表中存在
	 * </p>
	 */
    public Boolean existName(String name);

    /**
     * @return
     * @exception
     * @author zzq
     * @date 2020/7/15 10:05 上午
     * <p>
     *     根据产品查询子产品
     * </p>
     */
    Map<String, ProductSub> findProductSubMapByProductCd(String productCd);

}
