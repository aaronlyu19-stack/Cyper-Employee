package cn.sunline.cls.param.surface;


import java.util.List;
import java.util.Map;

import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.surface.api.protocol.item.ProductItem;
import cn.sunline.cls.param.surface.api.protocol.item.ProductSubItem;
import cn.sunline.cls.param.surface.api.protocol.item.UniquenProductSubItem;

public interface IProductSurface {
	/**
	 * 新增产品参数
	 * @param productItem
	 */
	String saveProductItem(ProductItem productItem);
	
	/**
	 * 新增子产品参数
	 * @param productsubItem
	 */
	String  saveProductSubItem(ProductSubItem productsubItem);
	/**
	 * 通过产品key查询产品
	 * @param productCd
	 * @return
	 */
	Product queryProductByProdectCd(String productCd);

	/**
	 * 修改产品参数信息
	 * @param productItem
	 */
	String updateProductItem(ProductItem productItem);
	/**
	 * 通过产品key查询产品信息  用于加载产品页面数据
	 * @param productCd
	 * @return
	 */
	String  getProductItemByProductCd(String productCd);
	/**
	 * 检查子产品编号是否在某产品下已存在 若存在返回false 不存在返回true;
	 * @param productCd
	 * @param productSubCd
	 * @return
	 */
	boolean checkProductSubCdIsExist(String productCd, String productSubCd);
	/**
	 * 通过产品key和子产品key查询子产品信息
	 * @param productCd
	 * @param productSubCd
	 * @return
	 */
	ProductSubItem getProductSubItemByProductCdAndSubCd(String productCd, String productSubCd);
	/**
	 * 修改子产品操作
	 * @param productsubItem
	 */
	String updateProductSubItem(ProductSubItem productsubItem);
	/**
	 * 根据产品代码获取下面的所有子产品
	 * @param productCd
	 * @return
	 */
	
	Map<String, ProductSub> getPruductSubsByProductCd(String productCd);
	
	/**
	 * 获取子产品试算结果
	 * @param productCd
	 * @param cycleInterval 
	 * @param selePro 
	 * @param productSubCd
	 * @param amount
	 * @param yearamount 
	 * @param tag 
	 */

	String getWithdrawData(String productCd, String selePro, String cycleInterval, Integer loanTerm, String amount, String tag, String yearamount);
	/**
	 * 启用产品
	 * @param productCd
	 */
	void productEnable(String productCd);
	/**
	 * 停用产品
	 * @param productCd
	 */
	void productStop(String productCd);
	/**
	 * 启用子产品
	 * @param productSubCd
	 */
	void productSubEnable(String productSubCd);
	/**
	 * 停用子产品
	 * @param productSubCd
	 */
	void productSubStop(String productSubCd);
	/**
	 * 通过产品key查询所有子产品，准备唯一性校验数据
	 * @param productCd
	 * @return
	 */
	List<UniquenProductSubItem> queryProductSubItemByProductCd(String productCd);
	/**
	 * 通过产品编号查询子产品中存在的还款方式
	 * @param productCd
	 * @return
	 */
	List<String> getPruductSubsRepayByProductCd(String productCd);
	
}
