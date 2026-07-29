package cn.sunline.cls.base.surface.five;

import java.util.List;

import cn.sunline.cls.infrastructure.model.bo.BClsFiveCategories;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
 * <p>
 * 五级分类配置表 Surface 接口
 * </p>
 * @version 1.0 2019-07-11 修改内容:初版
 */ 
public interface ClsFiveCategoriesSurface {

	/** 
	 * <p>
	 * 查询五级分类配置表列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsFiveCategoriesList(FetchRequest request) throws Exception;
	
	/** 
	 * <p>
	 * 查询所有五级分类配置表
	 * </p>
	 * @return
	 * @throws Exception
	 */
	List<BClsFiveCategories> findAllClsFiveCategories() throws Exception;

	/** 
	 * <p>
	 * 查询五级分类配置表详情
	 * </p>
	 * @return
	 * @throws Exception
	 */
	BClsFiveCategories findClsFiveCategoriesById(Long id) throws Exception;

	/** 
	 * <p>
	 * 新增五级分类配置表
	 * </p>
	 * @param clsFiveCategories
	 * @throws Exception
	 */
	void addClsFiveCategories(BClsFiveCategories clsFiveCategories) throws Exception;

	/** 
	 * <p>
	 * 修改五级分类配置表
	 * </p>
	 * @param clsFiveCategories
	 * @throws Exception
	 */
	void updClsFiveCategories(BClsFiveCategories clsFiveCategories) throws Exception;

	/** 
	 * <p>
	 * 根据ids删除五级分类配置表s
	 * </p>
	 * @throws Exception
	 */
	void delClsFiveCategoriesByIds(List<Long> ids) throws Exception;

	/**
	 * 根据产品查询五级分配配置表的其他产品编号，空值则查所有产品编号
	 * @param productCd
	 * @return
	 */
	List<String> queryClsFiveCategoriesProductCds(String productCd);

}
