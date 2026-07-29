package cn.sunline.cls.param.surface;

import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.surface.api.protocol.item.ProductVO;

import java.util.List;

public interface IProductSurveySurface {
	/**
	 * 获取产品树结构
	 * @return
	 */
	List<ProductVO> getProducts();



	
	/**
	 * 查询产品组信息
	 * @param id
	 * @return
	 */
	ProductGroup loadGroupInfo(String id);
	
	/**
	 * 查询产品信息
	 * @param id
	 * @return
	 */
	Product loadProductInfo(String id);
	
	/**
	 * 查询子产品信息
	 * @param productSubCd
	 * @return
	 */
	ProductSub loadProductSubInfo(String productSubCd);
	
}
