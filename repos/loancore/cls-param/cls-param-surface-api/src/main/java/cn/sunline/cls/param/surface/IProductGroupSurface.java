package cn.sunline.cls.param.surface;


import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.surface.api.protocol.item.ProductGroupItem;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/**
 * 产品组参数接口
 * @author chenpengyu 13526652680
 * 2017年2月23日 下午3:10:51
 */
public interface IProductGroupSurface {
	

	/** 
	 * <p>产品组代码唯一性校验</p>
	 * <p>date：2017年7月21日下午9:20:16</p>
	 * @author Zcoup
	 * @param productGroupCd
	 * @return
	 */
	Boolean isProductGroupCdOccupied(String productGroupCd);


	/**
	 * 保存产品组信息
	 */
	String save(ProductGroupItem item);


	/**
	 * 加载产品组信息
	 */
	FetchResponse<?> findProductGroupPaging(FetchRequest request, Class<?> clazz) throws Exception;
	/**
	 * 根据ID获得产品组
	 */
	ProductGroup get(String productGroupCode);
	/**
	 * 修改产品组信息
	 */
	String edit(ProductGroupItem item);

	/**
	 * 根据产品组id获取产品列表
	 * @param productGroupCd
	 * @return
	 */
	FetchResponse<?> queryProductByGroupCd(FetchRequest request,String productGroupCd);
}
